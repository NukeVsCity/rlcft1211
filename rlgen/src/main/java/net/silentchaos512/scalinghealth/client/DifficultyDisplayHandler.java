package net.silentchaos512.scalinghealth.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.silentchaos512.scalinghealth.ScalingHealth;
import net.silentchaos512.scalinghealth.config.Config;
import net.silentchaos512.scalinghealth.lib.EnumAreaDifficultyMode;
import net.silentchaos512.scalinghealth.utils.SHPlayerDataHandler;

/**
 * 1.12 DifficultyDisplayHandler: the difficulty meter (hud.png 190,0 frame, area bar 193,19, player bar 193,17). RLCraft has
 * "Render Difficulty Meter" off, so it is never drawn with RLCraft's config (the N key only restarts its display timer).
 */
public class DifficultyDisplayHandler implements LayeredDraw.Layer {
   public static final DifficultyDisplayHandler INSTANCE = new DifficultyDisplayHandler();
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ScalingHealth.MOD_ID_LOWER, "textures/gui/hud.png");
   private int lastDifficultyDisplayed = -100;
   private int lastAreaDifficultyDisplayed = -100;
   private int lastUpdateTime = Integer.MIN_VALUE;

   public void showBar() {
      this.lastUpdateTime = Integer.MIN_VALUE;
      this.lastDifficultyDisplayed = -100;
   }

   @Override
   public void render(GuiGraphics gui, DeltaTracker delta) {
      if (Config.Difficulty.maxValue <= 0.0F || !Config.Client.Difficulty.renderMeter) {
         return;
      }
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      int width = gui.guiWidth();
      int height = gui.guiHeight();
      SHPlayerDataHandler.PlayerData data = player != null ? SHPlayerDataHandler.get(player) : null;
      if (data == null) {
         return;
      }
      int difficulty = (int)data.getDifficulty();
      int areaDifficultyUnclamped = (int)Config.Difficulty.AREA_DIFFICULTY_MODE.getAreaDifficulty(player.level(), player.blockPosition());
      int areaDifficulty = Mth.clamp(areaDifficultyUnclamped, 0, (int)Config.Difficulty.maxValue);
      if (Config.Difficulty.AREA_DIFFICULTY_MODE == EnumAreaDifficultyMode.SERVER_WIDE) {
         difficulty = areaDifficulty;
      }
      int timeSinceLastUpdate = ScalingHealthClient.ticksInGame - this.lastUpdateTime;
      if (difficulty != this.lastDifficultyDisplayed) {
         this.lastDifficultyDisplayed = difficulty;
         this.lastUpdateTime = ScalingHealthClient.ticksInGame;
      }
      if (areaDifficulty < this.lastAreaDifficultyDisplayed - 10 || areaDifficulty > this.lastAreaDifficultyDisplayed + 10 && timeSinceLastUpdate > 1200) {
         this.lastAreaDifficultyDisplayed = areaDifficulty;
         this.lastUpdateTime = ScalingHealthClient.ticksInGame;
      }
      int currentTime = ScalingHealthClient.ticksInGame;
      if (Config.Client.Difficulty.renderMeterAlways || currentTime - this.lastUpdateTime < Config.Client.Difficulty.meterDisplayTime) {
         RenderSystem.enableBlend();
         int posX = Config.Client.Difficulty.meterPosX;
         if (posX < 0) {
            posX = posX + width - 64;
         }
         int posY = Config.Client.Difficulty.meterPosY;
         if (posY < 0) {
            posY = posY + height - 12;
         }
         gui.blit(TEXTURE, posX, posY, 190, 0, 66, 14);
         int barLength = (int)((float)(60 * areaDifficulty) / Config.Difficulty.maxValue);
         gui.blit(TEXTURE, posX + 3, posY + 5, 193, 19, barLength, 6);
         barLength = (int)((float)(60 * difficulty) / Config.Difficulty.maxValue);
         gui.blit(TEXTURE, posX + 3, posY + 3, 193, 17, barLength, 2);
         gui.pose().pushPose();
         float textScale = 0.6F;
         gui.pose().scale(textScale, textScale, 1.0F);
         gui.drawString(mc.font, Component.translatable("misc.scalinghealth.difficultyMeterText"), (int)((float)posX / textScale + 4.0F),
            (int)((float)posY / textScale - 9.0F), 0xFFFFFF, true);
         String str = String.format("%d", areaDifficultyUnclamped);
         int strWidth = mc.font.width(str);
         gui.drawString(mc.font, str, (int)((float)posX / textScale + 104.0F - (float)strWidth), (int)((float)posY / textScale - 9.0F), 0xAAAAAA, true);
         gui.pose().popPose();
         RenderSystem.disableBlend();
      }
   }
}
