package com.oblivioussp.spartanweaponry.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.oblivioussp.spartanweaponry.ModSpartanWeaponry;
import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.init.EnchantmentRegistrySW;
import com.oblivioussp.spartanweaponry.init.EntityRegistrySW;
import com.oblivioussp.spartanweaponry.init.ItemRegistrySW;
import com.oblivioussp.spartanweaponry.item.IHudLoadState;
import com.oblivioussp.spartanweaponry.item.ItemCrossbow;
import com.oblivioussp.spartanweaponry.item.ItemLongbow;
import com.oblivioussp.spartanweaponry.item.ItemQuiverBase;
import com.oblivioussp.spartanweaponry.item.ItemThrowingWeapon;
import com.oblivioussp.spartanweaponry.network.NetworkHandler;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;
import com.oblivioussp.spartanweaponry.util.EnchHelper;
import com.oblivioussp.spartanweaponry.util.NBTHelper;
import com.oblivioussp.spartanweaponry.util.QuiverHelper;
import com.oblivioussp.spartanweaponry.util.StringHelper;
import java.text.DecimalFormat;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 1.12 ClientProxy, ModelRenderRegistry colour handlers, KeyBinds and EventHandlerClient: renderers, modded material tints (layer 1 primary,
 * layer 2 secondary), tipped projectile tints, bow/crossbow/throwing/quiver model predicates, the quiver key, crossbow and throwing
 * weapon crosshairs, the crossbow load bar on the hotbar slot, the quiver ammo HUD, thrown damage tooltip. FOV zoom is off in RLCraft.
 */
public class ClientProxy extends ModSpartanWeaponry.CommonProxy {
   public static final KeyMapping KEY_ACCESS_QUIVER = new KeyMapping("key.spartanweaponry.access_quiver", InputConstants.KEY_I, "key.spartanweaponry:category.title");
   protected static final ResourceLocation CROSSHAIR_TEXTURES = ResourceLocation.fromNamespaceAndPath("spartanweaponry", "textures/gui/crosshairs.png");
   protected static final ResourceLocation WIDGETS = ResourceLocation.withDefaultNamespace("textures/gui/sprites/hud/hotbar_offhand_left.png");
   private static final DecimalFormat DECIMALFORMAT = new DecimalFormat("#.##");

   @Override
   public boolean isShiftKeyDown() {
      return Screen.hasShiftDown();
   }

   public static void init(IEventBus modBus) {
      modBus.addListener(ClientProxy::registerRenderers);
      modBus.addListener(ClientProxy::registerColors);
      modBus.addListener(ClientProxy::registerKeys);
      modBus.addListener(ClientProxy::registerScreens);
      modBus.addListener(ClientProxy::clientSetup);
      NeoForge.EVENT_BUS.addListener(ClientProxy::onClientTick);
      NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, ClientProxy::onRenderCrosshair);
      NeoForge.EVENT_BUS.addListener(ClientProxy::onRenderHotbar);
      NeoForge.EVENT_BUS.addListener(ClientProxy::onSpecificHandRender);
      NeoForge.EVENT_BUS.addListener(ClientProxy::onTooltip);
   }

   private static void registerRenderers(EntityRenderersEvent.RegisterRenderers ev) {
      ev.registerEntityRenderer(EntityRegistrySW.BOLT.get(), RenderBolt::new);
      ev.registerEntityRenderer(EntityRegistrySW.BOLT_SPECTRAL.get(), RenderBolt::new);
      ev.registerEntityRenderer(EntityRegistrySW.BOLT_DIAMOND.get(), RenderBolt::new);
      ev.registerEntityRenderer(EntityRegistrySW.DAGGER_THROWN.get(), c -> new RenderThrownWeapon<>(c, RenderThrownWeapon.Kind.DEFAULT));
      ev.registerEntityRenderer(EntityRegistrySW.THROWING_KNIFE.get(), c -> new RenderThrownWeapon<>(c, RenderThrownWeapon.Kind.KNIFE));
      ev.registerEntityRenderer(EntityRegistrySW.THROWING_AXE.get(), c -> new RenderThrownWeapon<>(c, RenderThrownWeapon.Kind.AXE));
      ev.registerEntityRenderer(EntityRegistrySW.JAVELIN_THROWN.get(), c -> new RenderThrownWeapon<>(c, RenderThrownWeapon.Kind.JAVELIN));
      ev.registerEntityRenderer(EntityRegistrySW.BOOMERANG_THROWN.get(), c -> new RenderThrownWeapon<>(c, RenderThrownWeapon.Kind.BOOMERANG));
      ev.registerEntityRenderer(EntityRegistrySW.ARROW_WOOD.get(), RenderArrowSW::new);
      ev.registerEntityRenderer(EntityRegistrySW.ARROW_IRON.get(), RenderArrowSW::new);
      ev.registerEntityRenderer(EntityRegistrySW.ARROW_DIAMOND.get(), RenderArrowSW::new);
      ev.registerEntityRenderer(EntityRegistrySW.ARROW_EXPLOSIVE.get(), RenderArrowSW::new);
      ev.registerEntityRenderer(EntityRegistrySW.DYNAMITE.get(), ThrownItemRenderer::new);
   }

   private static void registerColors(RegisterColorHandlersEvent.Item ev) {
      for (Map.Entry<net.neoforged.neoforge.registries.DeferredItem<? extends Item>, ToolMaterialEx> e : ItemRegistrySW.MODDED.entrySet()) {
         int c1 = e.getValue().getPrimaryColour();
         int c2 = e.getValue().getSecondaryColour();
         ev.register((stack, tintIndex) -> tintIndex == 1 ? FastColor.ARGB32.opaque(c1) : tintIndex == 2 ? FastColor.ARGB32.opaque(c2) : -1, e.getKey().get());
      }
      // registerTippedProjectileColourHandler: layer 1 = potion colour
      ev.register((stack, tintIndex) -> {
         if (tintIndex != 1) {
            return -1;
         }
         PotionContents c = stack.get(DataComponents.POTION_CONTENTS);
         return c == null ? -1 : FastColor.ARGB32.opaque(c.getColor());
      }, ItemRegistrySW.boltTipped.get(), ItemRegistrySW.arrowTippedWood.get(), ItemRegistrySW.arrowTippedIron.get(), ItemRegistrySW.arrowTippedDiamond.get(),
         ItemRegistrySW.boltTippedDiamond.get());
   }

   private static void registerKeys(RegisterKeyMappingsEvent ev) {
      ev.register(KEY_ACCESS_QUIVER);
   }

   private static void registerScreens(RegisterMenuScreensEvent ev) {
      ev.register(ItemRegistrySW.QUIVER_MENU.get(), GuiQuiver::new);
   }

   private static void clientSetup(FMLClientSetupEvent ev) {
      ev.enqueueWork(() -> {
         ResourceLocation pull = ResourceLocation.withDefaultNamespace("pull");
         ResourceLocation pulling = ResourceLocation.withDefaultNamespace("pulling");
         ResourceLocation empty = ResourceLocation.withDefaultNamespace("empty");
         ResourceLocation arrow = ResourceLocation.withDefaultNamespace("arrow");
         for (var d : ItemRegistrySW.BY_NAME.values()) {
            Item item = d.get();
            if (item instanceof ItemLongbow bow) {
               ItemProperties.register(item, pull, (stack, level, entity, seed) -> entity == null || entity.getUseItem().isEmpty() ? 0.0F
                  : Mth.clamp((float)(stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / (float)bow.getDrawTicks(), 0.0F, 1.0F));
               ItemProperties.register(item, pulling, (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
            } else if (item instanceof ItemCrossbow cb) {
               ItemProperties.register(item, pull, (stack, level, entity, seed) -> {
                  if (entity == null) {
                     return 0.0F;
                  }
                  if (NBTHelper.getBoolean(stack, ItemCrossbow.NBT_IS_LOADED)) {
                     return 1.0F;
                  }
                  ItemStack use = entity.getUseItem();
                  return use.is(stack.getItem()) ? cb.getLoadProgress(stack, entity) : 0.0F;
               });
               ItemProperties.register(item, pulling, (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
            } else if (item instanceof ItemThrowingWeapon tw) {
               ItemProperties.register(item, empty, (stack, level, entity, seed) -> tw.isEmpty(stack) ? 1.0F : 0.0F);
            } else if (item instanceof ItemQuiverBase q) {
               ItemProperties.register(item, arrow, (stack, level, entity, seed) -> (float)q.getArrowCount(stack));
            }
         }
      });
   }

   private static void onClientTick(ClientTickEvent.Post ev) {
      Minecraft mc = Minecraft.getInstance();
      while (KEY_ACCESS_QUIVER.consumeClick()) {
         if (mc.player != null && !mc.isPaused() && mc.screen == null) {
            PacketDistributor.sendToServer(new NetworkHandler.PacketKeyHandle());
         }
      }
   }

   /** RenderSpecificHandEvent: drawing a longbow or loading a crossbow hides the other hand */
   private static void onSpecificHandRender(RenderHandEvent ev) {
      Player player = Minecraft.getInstance().player;
      if (player != null && player.isUsingItem() && player.getUsedItemHand() != ev.getHand()) {
         Item active = player.getUseItem().getItem();
         if (active instanceof ItemLongbow || active instanceof ItemCrossbow) {
            ev.setCanceled(true);
         }
      }
   }

   private static void onTooltip(ItemTooltipEvent ev) {
      ItemStack stack = ev.getItemStack();
      if (stack.getItem() instanceof ItemThrowingWeapon weapon) {
         int j = EnchHelper.level(stack, EnchantmentRegistrySW.THROWING_DAMAGE);
         float throwDamage = (weapon.getDirectAttackDamage() + 1.0F) * weapon.getThrownDamageMultiplier() + (float)j * 0.5F;
         ev.getToolTip().add(net.minecraft.network.chat.Component.empty());
         ev.getToolTip().add(net.minecraft.network.chat.Component.literal(StringHelper.translateString("modifiers.thrown", "tooltip")));
         ev.getToolTip().add(net.minecraft.network.chat.Component.literal(" " + StringHelper.translateFormattedString("attribute.damage", "tooltip", "spartanweaponry",
            DECIMALFORMAT.format(throwDamage))));
      }
   }

   private static void onRenderCrosshair(RenderGuiLayerEvent.Pre ev) {
      if (!ev.getName().equals(VanillaGuiLayers.CROSSHAIR)) {
         return;
      }
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player == null || player.isSpectator()) {
         return;
      }
      GuiGraphics g = ev.getGuiGraphics();
      int x = g.guiWidth() / 2;
      int y = g.guiHeight() / 2;
      ItemStack mainStack = player.getMainHandItem().isEmpty() ? player.getOffhandItem() : player.getMainHandItem();
      ItemStack activeStack = player.getUseItem();
      ItemStack equipStack = player.isUsingItem() && activeStack.getItem() instanceof ItemCrossbow ? activeStack : ItemStack.EMPTY;
      if (!equipStack.isEmpty()) {
         renderCrossbowCrosshair(ev, g, mc, player, equipStack, x, y);
         return;
      }
      equipStack = player.isUsingItem() && activeStack.getItem() instanceof ItemThrowingWeapon ? activeStack
         : mainStack.getItem() instanceof ItemThrowingWeapon ? mainStack : ItemStack.EMPTY;
      if (!equipStack.isEmpty()) {
         renderThrowingWeaponCrosshair(ev, g, mc, player, equipStack, x, y);
         return;
      }
      equipStack = mainStack.getItem() instanceof ItemCrossbow ? mainStack : ItemStack.EMPTY;
      if (!equipStack.isEmpty()) {
         renderCrossbowCrosshair(ev, g, mc, player, equipStack, x, y);
      }
   }

   private static boolean debugShown(Minecraft mc) {
      return mc.getDebugOverlay().showDebugScreen() && !mc.options.hideGui && !mc.player.isReducedDebugInfo() && !mc.options.reducedDebugInfo().get();
   }

   private static void blendInvert() {
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR,
         com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR, com.mojang.blaze3d.platform.GlStateManager.SourceFactor.ONE,
         com.mojang.blaze3d.platform.GlStateManager.DestFactor.ZERO);
   }

   private static void blendReset() {
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableBlend();
   }

   private static void renderCrossbowCrosshair(RenderGuiLayerEvent.Pre ev, GuiGraphics g, Minecraft mc, Player player, ItemStack equipStack, int x, int y) {
      if ((!ConfigHandler.disableNewCrosshairCrossbow || ConfigHandler.forceCompatibilityCrosshairs) && mc.options.getCameraType().isFirstPerson()) {
         ItemStack crossbow = player.getUseItem();
         int offset = (int)(80 / mc.getWindow().getGuiScale());
         if (player.isUsingItem() && NBTHelper.getBoolean(equipStack, ItemCrossbow.NBT_IS_LOADED)) {
            int currentTicks = equipStack.getUseDuration(player) - player.getUseItemRemainingTicks();
            if (!(crossbow.getItem() instanceof ItemCrossbow crossbowItem)) {
               return;
            }
            int aimTicks = crossbowItem.getAimTicks(crossbow);
            float pt = ev.getPartialTick().getGameTimeDeltaPartialTick(true);
            float percentage = aimTicks == 0 ? 1.0F : Mth.clamp(((float)currentTicks + pt) / (float)aimTicks, 0.0F, 1.0F);
            offset = (int)((float)offset * (1.0F - percentage));
         }
         if (debugShown(mc)) {
            return;
         }
         blendInvert();
         if (!ModSpartanWeaponry.isRLCombatLoaded && !ConfigHandler.forceCompatibilityCrosshairs) {
            g.blit(CROSSHAIR_TEXTURES, x - 1, y - 1, 4, 4, 3, 3);
            g.blit(CROSSHAIR_TEXTURES, x, y - 5 - offset, 5, 0, 1, 4);
            g.blit(CROSSHAIR_TEXTURES, x, y + 2 + offset, 5, 7, 1, 4);
            g.blit(CROSSHAIR_TEXTURES, x - 5 - offset, y, 0, 5, 4, 1);
            g.blit(CROSSHAIR_TEXTURES, x + 2 + offset, y, 7, 5, 4, 1);
            ev.setCanceled(true);
         } else {
            offset = (int)Math.sqrt((double)(offset * offset) / 2.0);
            g.blit(CROSSHAIR_TEXTURES, x - 5 - offset, y - 5 - offset, 11, 12, 4, 4);
            g.blit(CROSSHAIR_TEXTURES, x + 2 + offset, y - 5 - offset, 18, 12, 4, 4);
            g.blit(CROSSHAIR_TEXTURES, x - 5 - offset, y + 2 + offset, 11, 19, 4, 4);
            g.blit(CROSSHAIR_TEXTURES, x + 2 + offset, y + 2 + offset, 18, 19, 4, 4);
         }
         blendReset();
      }
   }

   private static void renderThrowingWeaponCrosshair(RenderGuiLayerEvent.Pre ev, GuiGraphics g, Minecraft mc, Player player, ItemStack equipStack, int x, int y) {
      if ((!ConfigHandler.disableNewCrosshairThrowingWeapon || ConfigHandler.forceCompatibilityCrosshairs) && mc.options.getCameraType().isFirstPerson()) {
         ItemThrowingWeapon throwingWeapon = (ItemThrowingWeapon)equipStack.getItem();
         int offset = ModSpartanWeaponry.isRLCombatLoaded ? 24 : 10;
         if (player.isUsingItem()) {
            int currentTicks = equipStack.getUseDuration(player) - player.getUseItemRemainingTicks();
            float pt = ev.getPartialTick().getGameTimeDeltaPartialTick(true);
            float percentage = Mth.clamp(((float)currentTicks + pt) / (float)throwingWeapon.getMaxChargeTicks(equipStack), 0.0F, 1.0F);
            offset = (int)((float)offset * (1.0F - percentage));
         }
         if (debugShown(mc)) {
            return;
         }
         blendInvert();
         if (!ModSpartanWeaponry.isRLCombatLoaded && !ConfigHandler.forceCompatibilityCrosshairs) {
            g.blit(CROSSHAIR_TEXTURES, x - 4, y - 4, 12, 1, 9, 5);
            g.blit(CROSSHAIR_TEXTURES, x - 4, y - 7 - offset, 12, 1, 9, 5);
            ev.setCanceled(true);
         } else {
            offset = (int)Math.sqrt((double)(offset * offset) / 2.0);
            g.blit(CROSSHAIR_TEXTURES, x - 5 - offset, y - 5 - offset, 11, 12, 4, 4);
            g.blit(CROSSHAIR_TEXTURES, x + 2 + offset, y - 5 - offset, 18, 12, 4, 4);
            g.blit(CROSSHAIR_TEXTURES, x - 5 - offset, y + 2 + offset, 11, 19, 4, 4);
            g.blit(CROSSHAIR_TEXTURES, x + 2 + offset, y + 2 + offset, 18, 19, 4, 4);
         }
         blendReset();
         if (NBTHelper.hasKey(equipStack, ItemThrowingWeapon.NBT_AMMO_USED)) {
            int maxAmmo = throwingWeapon.getMaxAmmo(equipStack);
            int ammo = maxAmmo - ItemThrowingWeapon.ammoUsed(equipStack);
            String text = String.format("%d/%d", ammo, maxAmmo);
            g.drawString(mc.font, text, x - mc.font.width(text) / 2, y + 20, -1, true);
         }
      }
   }

   /** RenderGameOverlayEvent.Post(HOTBAR): HudLoadState and HudQuiverAmmo */
   private static void onRenderHotbar(RenderGuiLayerEvent.Post ev) {
      if (!ev.getName().equals(VanillaGuiLayers.HOTBAR)) {
         return;
      }
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player == null || mc.options.hideGui) {
         return;
      }
      GuiGraphics g = ev.getGuiGraphics();
      int width = g.guiWidth();
      int height = g.guiHeight();
      ItemStack loadStack = ItemStack.EMPTY;
      IHudLoadState loadItem = null;
      boolean isOffhand = false;
      if (player.getMainHandItem().getItem() instanceof IHudLoadState l) {
         loadStack = player.getMainHandItem();
         loadItem = l;
      } else if (player.getOffhandItem().getItem() instanceof IHudLoadState l) {
         loadStack = player.getOffhandItem();
         loadItem = l;
         isOffhand = true;
      }
      if (loadItem != null && (!loadStack.isEmpty() && player.getUseItem().is(loadStack.getItem()) || loadItem.isLoaded(loadStack))) {
         boolean isLoaded = loadItem.isLoaded(loadStack);
         float loadProgress = loadItem.getLoadProgress(loadStack, player);
         int highlightedSlot = isOffhand ? -1 : player.getInventory().selected;
         int posX = isOffhand ? width / 2 - 117 : width / 2 - 88 + highlightedSlot * 20;
         int posY = height - 19;
         int colour = isLoaded ? 1614856256 : 1627365376;
         if (!isLoaded) {
            posY = height - 3 - Mth.clamp(Mth.floor(16.0F * loadProgress), 0, 16);
         }
         g.fill(posX, posY, posX + 16, height - 3, colour);
      }
      ItemStack quiverStack = ItemStack.EMPTY;
      for (QuiverHelper.IQuiverInfo info : QuiverHelper.info) {
         if (info.isWeapon(player.getMainHandItem())) {
            quiverStack = QuiverHelper.findFirstOfType(player, info);
            break;
         }
      }
      if (quiverStack.isEmpty()) {
         quiverStack = QuiverHelper.findFirst(player);
      }
      if (!quiverStack.isEmpty() && !player.isSpectator()) {
         renderQuiverHud(g, mc, quiverStack, width, height);
      }
   }

   /** 1.12 HudQuiverAmmo (22x22, bottom_center alignment, RLCraft offset -138, 65) */
   private static void renderQuiverHud(GuiGraphics g, Minecraft mc, ItemStack quiver, int width, int height) {
      int totalAmmo = 0;
      for (ItemStack item : quiver.getOrDefault(DataComponents.CONTAINER, net.minecraft.world.item.component.ItemContainerContents.EMPTY).nonEmptyItems()) {
         totalAmmo += item.getCount();
      }
      String ammoStr = String.format("%d", totalAmmo);
      int w = 22;
      int h = 22;
      int offsetX = width / 2 - w / 2 + ConfigHandler.quiverHudOffsetX;
      int offsetY = height - h - 65 + ConfigHandler.quiverHudOffsetY;
      RenderSystem.enableBlend();
      // widgets.png (24, 23, 22, 22) = the selected hotbar slot frame
      g.blitSprite(ResourceLocation.withDefaultNamespace("hud/hotbar_selection"), offsetX - 1, offsetY - 1, 24, 23);
      g.renderItem(quiver, offsetX + 3, offsetY + 3);
      g.pose().pushPose();
      g.pose().translate(0.0F, 0.0F, 200.0F);
      g.drawString(mc.font, ammoStr, offsetX + 20 - mc.font.width(ammoStr), offsetY + 13, totalAmmo == 0 ? 16736352 : 16760832, true);
      if (!KEY_ACCESS_QUIVER.isUnbound()) {
         String inventoryKey = "[" + KEY_ACCESS_QUIVER.getTranslatedKeyMessage().getString().toUpperCase() + "]";
         int keyWidth = mc.font.width(inventoryKey);
         int keyTextXOffset = 11 - (int)((float)keyWidth / 2.0F);
         int keyTextYOffset = -8;
         g.drawString(mc.font, inventoryKey, offsetX + keyTextXOffset, offsetY + keyTextYOffset, 16777215, true);
      }
      g.pose().popPose();
      RenderSystem.disableBlend();
   }
}
