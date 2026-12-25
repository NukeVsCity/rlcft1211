package c4.champions.proxy;

import net.minecraft.world.entity.LivingEntity;

/** 1.12 IProxy (only generateRankParticle does anything) */
public interface IProxy {
   void generateRankParticle(LivingEntity living, int color);
}
