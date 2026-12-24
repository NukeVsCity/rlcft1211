package net.silentchaos512.scalinghealth.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;
import net.neoforged.neoforge.common.NeoForge;
import net.silentchaos512.scalinghealth.ScalingHealth;
import net.silentchaos512.scalinghealth.client.particle.ParticleSH;
import net.silentchaos512.scalinghealth.client.render.RenderBlightFire;
import net.silentchaos512.scalinghealth.config.Config;
import net.silentchaos512.scalinghealth.init.ModEntities;
import net.silentchaos512.scalinghealth.init.ModItems;
import org.lwjgl.glfw.GLFW;

/** 1.12 ScalingHealthClientProxy + KeyTrackerSH + SilentLib ClientTicks: renderers, particles, keys, the difficulty meter. */
@EventBusSubscriber(modid = ScalingHealth.MOD_ID_LOWER, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ScalingHealthClient {
   /** SilentLib ClientTicks.ticksInGame (not counted while a pausing screen is open) */
   public static int ticksInGame = 0;
   private static final KeyMapping keyShowDifficultyBar = new KeyMapping("Difficulty Meter - Show", KeyConflictContext.IN_GAME, KeyModifier.NONE,
      InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, "Scaling Health");
   private static final KeyMapping keyShowDifficultyBarAlways = new KeyMapping("Difficulty Meter - Show Always", KeyConflictContext.IN_GAME,
      KeyModifier.SHIFT, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, "Scaling Health");

   private ScalingHealthClient() {
   }

   @SubscribeEvent
   public static void setup(FMLClientSetupEvent event) {
      ScalingHealth.particleSettings = () -> Minecraft.getInstance().options.particles().get().getId();
      NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
         Minecraft mc = Minecraft.getInstance();
         if (mc.screen == null || !mc.screen.isPauseScreen()) {
            ticksInGame++;
         }
      });
      NeoForge.EVENT_BUS.addListener((InputEvent.Key e) -> {
         if (keyShowDifficultyBarAlways.consumeClick()) {
            Config.Client.Difficulty.renderMeterAlways = !Config.Client.Difficulty.renderMeterAlways;
         } else if (keyShowDifficultyBar.consumeClick()) {
            DifficultyDisplayHandler.INSTANCE.showBar();
         }
      });
      event.enqueueWork(() -> {
         ResourceLocation meta = ResourceLocation.fromNamespaceAndPath(ScalingHealth.MOD_ID_LOWER, "meta");
         ItemProperties.register(ModItems.healingItem.get(), meta, (stack, level, entity, seed) -> (float)ScalingHealth.getMetadata(stack));
         ItemProperties.register(ModItems.difficultyChanger.get(), meta, (stack, level, entity, seed) -> (float)ScalingHealth.getMetadata(stack));
      });
   }

   @SubscribeEvent
   public static void keys(RegisterKeyMappingsEvent event) {
      event.register(keyShowDifficultyBar);
      event.register(keyShowDifficultyBarAlways);
   }

   @SubscribeEvent
   public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
      event.registerEntityRenderer(ModEntities.BLIGHT_FIRE.get(), RenderBlightFire::new);
   }

   @SubscribeEvent
   public static void particles(RegisterParticleProvidersEvent event) {
      event.registerSpriteSet(ScalingHealth.PARTICLE.get(), ParticleSH.Provider::new);
   }

   /** RenderGameOverlayEvent.Post(TEXT) */
   @SubscribeEvent
   public static void guiLayers(RegisterGuiLayersEvent event) {
      event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(ScalingHealth.MOD_ID_LOWER, "difficulty_meter"), DifficultyDisplayHandler.INSTANCE);
   }
}
