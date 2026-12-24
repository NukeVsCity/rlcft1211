package c4.champions.client;

import c4.champions.common.capability.CapabilityChampionship;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.config.ConfigHandler;
import c4.champions.common.init.ChampionsRegistry;
import c4.champions.common.util.ChampionHelper;
import net.minecraft.client.player.Input;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** 1.12 EventHandlerClient: Jailed clears the movement input; the champion bar replaces the boss bars while one is under the crosshair */
public class EventHandlerClient {
   @SubscribeEvent
   public void onMovementInput(MovementInputUpdateEvent evt) {
      if (evt.getEntity().hasEffect(ChampionsRegistry.JAILED)) {
         Input input = evt.getInput();
         input.shiftKeyDown = false;
         input.jumping = false;
         input.forwardImpulse = 0.0F;
         input.leftImpulse = 0.0F;
      }
   }

   @SubscribeEvent
   public void renderChampionHealth(RenderGuiLayerEvent.Pre evt) {
      if (evt.getName().equals(VanillaGuiLayers.BOSS_OVERLAY)) {
         HitResult mouseOver = ClientUtil.getMouseOver(evt.getPartialTick().getGameTimeDeltaPartialTick(true), (float)ConfigHandler.client.healthVisibility);
         if (mouseOver instanceof EntityHitResult ehr) {
            Entity entity = ehr.getEntity();
            if (ChampionHelper.isValidChampion(entity)) {
               Mob living = (Mob)entity;
               IChampionship chp = CapabilityChampionship.getChampionship(living);
               if (chp != null && ChampionHelper.isElite(chp.getRank()) && !ConfigHandler.hideEffects) {
                  ClientUtil.renderChampionHealth(evt.getGuiGraphics(), living, chp);
                  evt.setCanceled(true);
               }
            }
         }
      }
   }
}
