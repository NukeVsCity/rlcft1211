package com.elenai.elenaidodge.client;

import com.elenai.elenaidodge.ElenaiDodge;
import com.elenai.elenaidodge.ModConfig;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;

/**
 * 1.12 DodgeGui (drawn after the whole HUD). RLCraft uses the legacy HUD: a bar over the experience bar (icons.png 0,16, 5 px high, up to
 * 162 px) at 75% alpha that is full right after a dodge and shrinks while the dodge recharges. The non-legacy feather (27 px, at the
 * crosshair) is kept for completeness.
 */
public class DodgeGui implements LayeredDraw.Layer {
   public static final ResourceLocation DODGE_ICONS = ResourceLocation.fromNamespaceAndPath(ElenaiDodge.MODID, "textures/gui/icons.png");
   public static float alpha = 1.0F;

   @Override
   public void render(GuiGraphics g, DeltaTracker delta) {
      Minecraft mc = Minecraft.getInstance();
      if (!ModConfig.client.hud.hud || mc.player == null || mc.player.isCreative() || mc.player.isSpectator() || mc.isPaused() || mc.options.hideGui) {
         return;
      }
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR,
         GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
      int sw = g.guiWidth();
      int sh = g.guiHeight();
      int i = !mc.options.getCameraType().isFirstPerson() ? sh - 64 + 3 : sh / 2 - 7 + 16;
      int j = sw / 2 - 8 - 5;
      if (alpha > 0.0F && ClientStorage.dodges > 0) {
         if (ModConfig.client.hud.legacyHud) {
            int scaledHeight = sh - 32 + 3;
            int scaledWidth = sw / 2 - 91;
            // enableAlpha(0.75F): colour alpha 0.75, blendFunc(SRC_ALPHA, ONE_MINUS_SRC_ALPHA)
            RenderSystem.defaultBlendFunc();
            g.setColor(1.0F, 1.0F, 1.0F, 0.75F);
            g.blit(DODGE_ICONS, scaledWidth, scaledHeight, 0, 16, (int)Math.ceil(ClientStorage.dodgesDouble * 6.0), 5);
            g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
         } else {
            g.blit(DODGE_ICONS, j, i, 16, 0, 27, 16);
            g.blit(DODGE_ICONS, j, i, 43, 0, ClientStorage.dodges, 16);
         }
      }
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableBlend();
   }
}
