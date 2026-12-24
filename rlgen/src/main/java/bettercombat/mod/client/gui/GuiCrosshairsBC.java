package bettercombat.mod.client.gui;

import bettercombat.mod.capability.CapabilityOffhandCooldown;
import bettercombat.mod.handler.EventHandlers;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * 1.12 GuiCrosshairsBC.renderAttackIndicator: with a sword/tool/hoe in the off hand the main-hand bar moves 15 px right and the off-hand
 * cooldown bar is drawn 15 px left. Uses the 1.21 crosshair sprites (same pixels as the 1.12 icons.png regions 0,0 / 36,94 / 52,94).
 */
public class GuiCrosshairsBC {
   private static final ResourceLocation CROSSHAIR = ResourceLocation.withDefaultNamespace("hud/crosshair");
   private static final ResourceLocation BG = ResourceLocation.withDefaultNamespace("hud/crosshair_attack_indicator_background");
   private static final ResourceLocation PROGRESS = ResourceLocation.withDefaultNamespace("hud/crosshair_attack_indicator_progress");

   /** @return false if nothing was drawn because the vanilla debug crosshair should be used */
   public boolean renderAttackIndicator(GuiGraphics g, float partTicks) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player == null || !mc.options.getCameraType().isFirstPerson()) {
         return true;
      }
      if (mc.player.isSpectator() && mc.crosshairPickEntity == null) {
         HitResult rtRes = mc.hitResult;
         if (!(rtRes instanceof BlockHitResult bhr) || rtRes.getType() != HitResult.Type.BLOCK
            || !(mc.level.getBlockEntity(bhr.getBlockPos()) instanceof Container)) {
            return true;
         }
      }
      if (mc.getDebugOverlay().showDebugScreen() && !mc.options.hideGui && !mc.player.isReducedDebugInfo() && !mc.options.reducedDebugInfo().get()) {
         return false;
      }
      int sw = g.guiWidth();
      int sh = g.guiHeight();
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR,
         GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
      g.blitSprite(CROSSHAIR, (sw - 15) / 2, (sh - 15) / 2, 15, 15);
      if (mc.options.attackIndicator().get() == AttackIndicatorStatus.CROSSHAIR) {
         float cooledStr = mc.player.getAttackStrengthScale(0.0F);
         Item heldItemOH = mc.player.getOffhandItem().getItem();
         int i = sh / 2 - 7 + 16;
         int j = sw / 2 - 7;
         if (heldItemOH instanceof DiggerItem || heldItemOH instanceof SwordItem) {
            CapabilityOffhandCooldown capability = EventHandlers.offhand(mc.player);
            float ohCooldown = 0.0F;
            int ohCooldownBeginning = capability.getOffhandBeginningCooldown();
            if (ohCooldownBeginning > 0) {
               ohCooldown = (float)capability.getOffhandCooldown() / (float)ohCooldownBeginning;
            }
            ohCooldown = Math.abs(1.0F - ohCooldown);
            if (cooledStr < 1.0F) {
               bar(g, j + 15, i, (int)(cooledStr * 17.0F));
            }
            if (ohCooldown < 1.0F) {
               bar(g, j - 15, i, (int)(ohCooldown * 17.0F));
            }
         } else if (cooledStr < 1.0F) {
            bar(g, j, i, (int)(cooledStr * 17.0F));
         }
      }
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableBlend();
      return true;
   }

   private static void bar(GuiGraphics g, int x, int y, int k) {
      g.blitSprite(BG, x, y, 16, 4);
      // 1.12 drew k (up to 17) pixels of the 16 px progress strip
      g.blitSprite(PROGRESS, 16, 4, 0, 0, x, y, Math.min(k, 16), 4);
   }
}
