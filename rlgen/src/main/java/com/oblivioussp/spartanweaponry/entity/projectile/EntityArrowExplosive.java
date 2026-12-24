package com.oblivioussp.spartanweaponry.entity.projectile;

import com.oblivioussp.spartanweaponry.init.EntityRegistrySW;
import com.oblivioussp.spartanweaponry.init.ItemRegistrySW;
import com.oblivioussp.spartanweaponry.item.ItemArrowSW;
import com.oblivioussp.spartanweaponry.util.ExplosionHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** 1.12 EntityArrowExplosive: damage 0.1, explodes (strength 2) on the hit entity (hurt resistance reset) or in front of the hit block face. */
public class EntityArrowExplosive extends EntityArrowBase {
   public EntityArrowExplosive(EntityType<? extends EntityArrowExplosive> type, Level worldIn) {
      super(type, worldIn);
   }

   public EntityArrowExplosive(Level worldIn, LivingEntity shooter) {
      super(EntityRegistrySW.ARROW_EXPLOSIVE.get(), worldIn, shooter, 0.1F);
   }

   @Override
   public ArrowType getArrowType() {
      return ArrowType.EXPLOSIVE;
   }

   @Override
   protected ItemArrowSW getNormalArrowItem() {
      return ItemRegistrySW.arrowExplosive.get();
   }

   @Override
   protected ItemArrowSW getTippedArrowItem() {
      return ItemRegistrySW.arrowExplosive.get();
   }

   @Override
   protected void onHit(HitResult raytrace) {
      BlockPos pos = BlockPos.containing(raytrace.getLocation());
      super.onHit(raytrace);
      if (raytrace instanceof EntityHitResult ehr) {
         Entity entityHit = ehr.getEntity();
         BlockPos entityPosition = entityHit.getType() == EntityType.ENDERMAN ? pos : entityHit.blockPosition();
         entityHit.invulnerableTime = 0;
         ExplosionHelper.explode(this, this.getOwner(), entityPosition);
      } else if (raytrace instanceof BlockHitResult bhr) {
         ExplosionHelper.explode(this, this.getOwner(), pos.relative(bhr.getDirection()));
      }
   }

   @Override
   public void tick() {
      super.tick();
      if (this.level().isClientSide && !this.inGround) {
         this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
      }
   }
}
