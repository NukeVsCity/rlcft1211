package c4.champions.common.entity;

import c4.champions.common.init.ChampionsRegistry;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** 1.12 EntityCinderSpark: 1 fire/magic damage ("cinderSpark") and 8 s of fire */
public class EntityCinderSpark extends AbstractEntitySpark {
   public EntityCinderSpark(EntityType<? extends EntityCinderSpark> type, Level worldIn) {
      super(type, worldIn);
   }

   public EntityCinderSpark(Level worldIn, LivingEntity ownerIn, Entity targetIn, Direction.Axis directionIn) {
      super(ChampionsRegistry.CINDER_SPARK.get(), worldIn, ownerIn, targetIn, directionIn);
   }

   @Override
   protected ParticleOptions getParticleType() {
      return ParticleTypes.FLAME;
   }

   @Override
   protected void bulletHit(HitResult result) {
      if (!(result instanceof EntityHitResult ehr)) {
         ((ServerLevel)this.level()).sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(), 2, 0.2, 0.2, 0.2, 0.0);
         this.playSound(SoundEvents.SHULKER_BULLET_HIT, 1.0F, 1.0F);
      } else if (ehr.getEntity() instanceof LivingEntity hit) {
         hit.hurt(new DamageSource(this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ChampionsRegistry.CINDER_SPARK_DAMAGE),
            this, this.getOwner()), 1.0F);
         hit.igniteForSeconds(8);
      }
      this.discard();
   }
}
