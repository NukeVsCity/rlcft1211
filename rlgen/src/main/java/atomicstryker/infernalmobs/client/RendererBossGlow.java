package atomicstryker.infernalmobs.client;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * 1.12 RendererBossGlow: at most every 10 ms one SPELL_MOB particle on every visible rare mob. 1.12 passed random speeds that the mob
 * spell factory used as the colour (red and blue in -1..1, green in -1..0, so GL clamped them to dark red/blue/purple); the same
 * clamped colours are used here. In single player the map also holds the integrated server's entities, so like 1.12 those get a
 * particle too.
 */
public class RendererBossGlow {
   private static long lastRender = 0L;

   @SubscribeEvent
   public void onRenderWorldLast(RenderLevelStageEvent event) {
      if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_WEATHER) {
         return;
      }
      if (System.currentTimeMillis() > lastRender + 10L) {
         lastRender = System.currentTimeMillis();
         this.renderBossGlow(event.getFrustum());
      }
   }

   private void renderBossGlow(Frustum f) {
      Minecraft mc = Minecraft.getInstance();
      Entity viewEnt = mc.getCameraEntity();
      if (viewEnt == null || mc.level == null) {
         return;
      }
      Vec3 curPos = viewEnt.position();
      Map<LivingEntity, ?> mobsmap = InfernalMobsCore.proxy.getRareMobs();
      mobsmap.keySet().stream()
         .filter(ent -> ent.shouldRenderAtSqrDistance(curPos.distanceToSqr(ent.position()))
            && (ent.noCulling || f.isVisible(ent.getBoundingBox()))
            && ent.isAlive())
         .forEach(ent -> {
            var rand = mc.level.random;
            double x = ent.getX() + (rand.nextDouble() - 0.5) * (double)ent.getBbWidth();
            double y = ent.getY() + rand.nextDouble() * (double)ent.getBbHeight() - 0.25;
            double z = ent.getZ() + (rand.nextDouble() - 0.5) * (double)ent.getBbWidth();
            double r = (rand.nextDouble() - 0.5) * 2.0;
            double g = -rand.nextDouble();
            double b = (rand.nextDouble() - 0.5) * 2.0;
            mc.level.addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, (float)Mth.clamp(r, 0.0, 1.0), (float)Mth.clamp(g, 0.0, 1.0),
               (float)Mth.clamp(b, 0.0, 1.0)), x, y, z, r, g, b);
         });
   }
}
