package bettercombat.mod.client.handler;

import bettercombat.mod.capability.CapabilityOffhandCooldown;
import bettercombat.mod.client.gui.GuiCrosshairsBC;
import bettercombat.mod.combat.DefaultImplOffHandAttack;
import bettercombat.mod.combat.DefaultImplSecondHurtTimer;
import bettercombat.mod.handler.EventHandlers;
import bettercombat.mod.network.PacketMainhandAttack;
import bettercombat.mod.network.PacketOffhandAttack;
import bettercombat.mod.util.BetterCombatMod;
import bettercombat.mod.util.ConfigurationHandler;
import bettercombat.mod.util.Helpers;
import bettercombat.mod.util.InFHandler;
import com.mojang.blaze3d.platform.InputConstants;
import meldexun.reachfix.hook.client.EntityRendererHook;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * 1.12 EventHandlersClient. The 1.12 MouseEvent (a mouse button press with no GUI open) is InputEvent.MouseButton.Pre with action PRESS.
 * Left click on an entity: cancelled, RLCombat attack instead. Right click with a whitelisted off-hand weapon: off-hand swing/attack, the
 * vanilla right click still happens (1.12 did not cancel it).
 */
public class EventHandlersClient {
   public static final EventHandlersClient INSTANCE = new EventHandlersClient();
   private final GuiCrosshairsBC gc = new GuiCrosshairsBC();

   private EventHandlersClient() {
   }

   private static boolean isMouse(KeyMapping key, int button) {
      InputConstants.Key k = key.getKey();
      return k.getType() == InputConstants.Type.MOUSE && k.getValue() == button;
   }

   @SubscribeEvent(priority = EventPriority.NORMAL, receiveCanceled = true)
   public void onMouseEvent(InputEvent.MouseButton.Pre event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.screen != null || mc.player == null || event.getAction() != GLFW.GLFW_PRESS) {
         return;
      }
      if (isMouse(mc.options.keyAttack, event.getButton())) {
         onMouseLeftClick(event);
      }
      if (ConfigurationHandler.enableOffHandAttack && isMouse(mc.options.keyUse, event.getButton())) {
         onMouseRightClick();
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
   public void onRenderGameOverlay(RenderGuiLayerEvent.Pre event) {
      if (ConfigurationHandler.enableOffHandAttack && event.getName().equals(VanillaGuiLayers.CROSSHAIR)) {
         boolean cancelled = event.isCanceled();
         if (!cancelled) {
            if (this.gc.renderAttackIndicator(event.getGuiGraphics(), 0.5F)) {
               event.setCanceled(true);
            }
         }
      }
   }

   private static Entity hitEntity(HitResult mov) {
      return mov instanceof EntityHitResult ehr ? ehr.getEntity() : null;
   }

   public static void onMouseLeftClick(InputEvent.MouseButton.Pre event) {
      Minecraft mc = Minecraft.getInstance();
      Entity rvEntity = mc.getCameraEntity();
      Player player = mc.player;
      if (player == null || rvEntity == null || !player.getUseItem().isEmpty()) {
         return;
      }
      HitResult mov = EntityRendererHook.pointedObject(rvEntity, player, InteractionHand.MAIN_HAND, mc.level, mc.getTimer().getGameTimeDeltaPartialTick(true));
      Entity entityHit = hitEntity(mov);
      if (entityHit != null && entityHit != player) {
         event.setCanceled(true);
         if (ConfigurationHandler.requireFullEnergy && player.getAttackStrengthScale(0.5F) < 1.0F) {
            return;
         }
         player.swinging = true;
         player.swingingArm = InteractionHand.MAIN_HAND;
         if (BetterCombatMod.iceAndFireLoaded && InFHandler.isMultipart(entityHit)) {
            entityHit = InFHandler.getMultipartParent(entityHit);
         }
         player.attack(entityHit);
         Entity mount = player.getVehicle();
         Vec3 m = player.isPassenger() && mount != null ? mount.getDeltaMovement() : player.getDeltaMovement();
         PacketDistributor.sendToServer(new PacketMainhandAttack(entityHit.getId(), m.x, m.y, m.z));
      }
   }

   public static void onMouseRightClick() {
      Minecraft mc = Minecraft.getInstance();
      Entity rvEntity = mc.getCameraEntity();
      Player player = mc.player;
      if (player == null || rvEntity == null || player.isSpectator()) {
         return;
      }
      if (!player.getUseItem().isEmpty()) {
         return;
      }
      CapabilityOffhandCooldown coh = EventHandlers.offhand(player);
      if (ConfigurationHandler.requireFullEnergy && coh.getOffhandCooldown() > 0) {
         return;
      }
      ItemStack stackOffHand = player.getOffhandItem();
      if (stackOffHand.isEmpty() || !ConfigurationHandler.isItemAttackUsable(stackOffHand.getItem())) {
         return;
      }
      Helpers.clearOldModifiers(player, player.getMainHandItem());
      Helpers.addNewModifiers(player, player.getOffhandItem());
      HitResult mov = EntityRendererHook.pointedObject(rvEntity, player, InteractionHand.OFF_HAND, mc.level, mc.getTimer().getGameTimeDeltaPartialTick(true));
      int cooldown = Helpers.getOffhandCooldown(player);
      Helpers.clearOldModifiers(player, player.getOffhandItem());
      Helpers.addNewModifiers(player, player.getMainHandItem());
      Entity entityHit = hitEntity(mov);
      if (mov == null || mov.getType() == HitResult.Type.MISS || shouldAttack(entityHit, player) || mov.getType() == HitResult.Type.BLOCK) {
         DefaultImplOffHandAttack.swingOffHand(player);
      }
      if (entityHit != null) {
         if (BetterCombatMod.iceAndFireLoaded && InFHandler.isMultipart(entityHit)) {
            entityHit = InFHandler.getMultipartParent(entityHit);
         }
         DefaultImplSecondHurtTimer sht = EventHandlers.secondHurtTimer(entityHit instanceof PartEntity<?> part ? part.getParent() : entityHit);
         if (sht.getHurtTimerBCM() <= 0 && shouldAttack(entityHit, player)) {
            Entity mount = player.getVehicle();
            Vec3 m = player.isPassenger() && mount != null ? mount.getDeltaMovement() : player.getDeltaMovement();
            PacketDistributor.sendToServer(new PacketOffhandAttack(entityHit.getId(), m.x, m.y, m.z));
         }
      } else if (mov == null || mov.getType() != HitResult.Type.BLOCK) {
         coh.setOffhandCooldown(cooldown);
         coh.setOffhandBeginningCooldown(cooldown);
         coh.sync();
      }
   }

   private static boolean shouldAttack(Entity entHit, Player player) {
      if (entHit == null) {
         return false;
      }
      // 1.12: EntityPlayerMP never matches on the client, so other players fall through to the blacklist check (quirk kept)
      if (entHit instanceof ServerPlayer sp) {
         return sp.getServer() != null && sp.getServer().isPvpAllowed();
      }
      return ConfigurationHandler.isEntityAttackable(entHit) && (!(entHit instanceof OwnableEntity own) || own.getOwner() != player);
   }
}
