package c4.champions.client;

import c4.champions.Champions;
import c4.champions.client.renderer.AbstractRenderSpark;
import c4.champions.common.init.ChampionsRegistry;
import c4.champions.proxy.IProxy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;

/** 1.12 ClientProxy: spark renderers, EventHandlerClient, the rank particles */
public class ClientProxy implements IProxy {
   public static IProxy create(IEventBus modBus) {
      modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
         e.registerEntityRenderer(ChampionsRegistry.ARCTIC_SPARK.get(),
            ctx -> new AbstractRenderSpark<>(ctx, ResourceLocation.fromNamespaceAndPath(Champions.MODID, "textures/entity/arcticspark.png")));
         e.registerEntityRenderer(ChampionsRegistry.CINDER_SPARK.get(),
            ctx -> new AbstractRenderSpark<>(ctx, ResourceLocation.fromNamespaceAndPath(Champions.MODID, "textures/entity/cinderspark.png")));
         e.registerEntityRenderer(ChampionsRegistry.ENTITY_JAIL.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
      });
      NeoForge.EVENT_BUS.register(new EventHandlerClient());
      return new ClientProxy();
   }

   /**
    * 1.12 ParticleRank: a spell particle with the instant-effect sprite (texture index 144) in the rank colour times 0.35..0.85, added
    * straight to the effect renderer (no particle setting or distance check).
    */
   @Override
   public void generateRankParticle(LivingEntity living, int color) {
      Minecraft mc = Minecraft.getInstance();
      Particle p = mc.particleEngine.createParticle(ParticleTypes.INSTANT_EFFECT,
         living.getX() + (living.getRandom().nextDouble() - 0.5) * (double)living.getBbWidth(),
         living.getY() + living.getRandom().nextDouble() * (double)living.getBbHeight(),
         living.getZ() + (living.getRandom().nextDouble() - 0.5) * (double)living.getBbWidth(), 0.0, 0.0, 0.0);
      if (p != null) {
         float f = living.level().random.nextFloat() * 0.5F + 0.35F;
         float r = (float)(color >> 16 & 0xFF) / 255.0F;
         float g = (float)(color >> 8 & 0xFF) / 255.0F;
         float b = (float)(color & 0xFF) / 255.0F;
         p.setColor(r * f, g * f, b * f);
      }
   }
}
