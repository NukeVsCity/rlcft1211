package c4.champions.common.entity;

import c4.champions.common.init.ChampionsRegistry;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** 1.12 EntityArcticSpark: slowness III and mining fatigue III for 5 s */
public class EntityArcticSpark extends AbstractEntitySpark {
   public EntityArcticSpark(EntityType<? extends EntityArcticSpark> type, Level worldIn) {
      super(type, worldIn);
   }

   public EntityArcticSpark(Level worldIn, LivingEntity ownerIn, Entity targetIn, Direction.Axis directionIn) {
      super(ChampionsRegistry.ARCTIC_SPARK.get(), worldIn, ownerIn, targetIn, directionIn);
   }

   @Override
   protected ParticleOptions getParticleType() {
      return ParticleTypes.ITEM_SNOWBALL;
   }

   @Override
   protected void bulletHit(HitResult result) {
      if (!(result instanceof EntityHitResult ehr)) {
         ((ServerLevel)this.level()).sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(), 2, 0.2, 0.2, 0.2, 0.0);
         this.playSound(SoundEvents.SHULKER_BULLET_HIT, 1.0F, 1.0F);
      } else if (ehr.getEntity() instanceof LivingEntity hit) {
         hit.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
         hit.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 100, 2));
      }
      this.discard();
   }
}
