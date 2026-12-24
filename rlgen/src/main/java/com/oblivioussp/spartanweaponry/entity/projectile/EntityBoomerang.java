package com.oblivioussp.spartanweaponry.entity.projectile;

import com.oblivioussp.spartanweaponry.init.EntityRegistrySW;
import com.oblivioussp.spartanweaponry.init.SoundRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 1.12 EntityBoomerang: no gravity until it is back at the thrower (or in water), turns around at maxDistance or on hitting something,
 * steers back (directly within 5 blocks, else accelerating 0.1/tick), bounces off blocks (reflect * -0.75), dropped after 200 ticks.
 */
public class EntityBoomerang extends EntityThrownWeapon {
   public static final double MAX_DISTANCE_LIMIT = 5.0;
   protected Vec3 returnPos = null;
   protected boolean isReturningB = false;
   protected double maxDistance = 5.0;
   protected int ticksUntilSound = 0;

   public EntityBoomerang(EntityType<? extends EntityBoomerang> type, Level world) {
      super(type, world);
      this.setNoGravity(true);
   }

   public EntityBoomerang(Level world, LivingEntity shooter) {
      super(EntityRegistrySW.BOOMERANG_THROWN.get(), world, shooter);
      this.setNoGravity(true);
      this.maxDistance = 5.0;
      this.returnPos = new Vec3(shooter.getX(), shooter.getY() + (double)shooter.getEyeHeight() * 0.9 - 0.1, shooter.getZ());
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      if (this.returnPos != null) {
         CompoundTag returnPosTag = new CompoundTag();
         returnPosTag.putDouble("x", this.returnPos.x);
         returnPosTag.putDouble("y", this.returnPos.y);
         returnPosTag.putDouble("z", this.returnPos.z);
         compound.put("returnPos", returnPosTag);
         compound.putDouble("maxDistance", this.maxDistance);
      }
      compound.putBoolean("isReturning", this.isReturningB);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("returnPos")) {
         CompoundTag t = compound.getCompound("returnPos");
         this.returnPos = t.isEmpty() ? null : new Vec3(t.getDouble("x"), t.getDouble("y"), t.getDouble("z"));
         this.maxDistance = compound.getDouble("maxDistance");
      } else {
         this.returnPos = null;
      }
      this.isReturningB = compound.getBoolean("isReturning");
   }

   public void setMaxDistance(double distance) {
      this.maxDistance = distance;
   }

   @Override
   public void tick() {
      super.tick();
      this.loadMotion();
      if (!this.inGround) {
         Entity shooter = this.getOwner();
         if (shooter != null) {
            this.returnPos = new Vec3(shooter.getX(), shooter.getY() + (double)shooter.getEyeHeight() * 0.9 - 0.1, shooter.getZ());
         }
         double distance = -1.0;
         if (this.returnPos != null) {
            distance = this.returnPos.distanceTo(this.position());
         }
         if (this.isNoGravity()) {
            if (distance < 1.0 && this.isReturningB || this.isInWater() || this.returnPos == null) {
               this.setNoGravity(false);
            }
            if (distance > this.maxDistance && !this.isReturningB) {
               this.isReturningB = true;
            }
            if (this.isReturningB && this.returnPos != null) {
               Vec3 distanceVec = this.position().subtract(this.returnPos);
               double length = distanceVec.length();
               if (length < 5.0) {
                  this.motionX = -distanceVec.x / length;
                  this.motionY = -distanceVec.y / length;
                  this.motionZ = -distanceVec.z / length;
               } else {
                  this.motionX = this.motionX - 0.1 * (distanceVec.x / length);
                  this.motionY = this.motionY - 0.1 * (distanceVec.y / length);
                  this.motionZ = this.motionZ - 0.1 * (distanceVec.z / length);
               }
            }
            this.ticksUntilSound--;
            if (this.ticksUntilSound <= 0) {
               this.ticksUntilSound = 5;
               if (!this.level().isClientSide) {
                  this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundRegistry.BOOMERANG_FLIGHT.get(), SoundSource.NEUTRAL, 2.0F, 0.5F);
               }
            }
         }
         if (!this.level().isClientSide && this.tickCount > 200) {
            if (this.pickup == Pickup.ALLOWED) {
               this.dropAsItem();
            }
            this.discard();
         }
         if (this.level().isClientSide && !this.inGround) {
            this.level().addParticle(ParticleTypes.ENCHANTED_HIT, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
         }
      }
      this.storeMotion();
   }

   @Override
   protected void arrowHit(LivingEntity entity) {
      this.isReturningB = true;
   }

   @Override
   protected void onHit(HitResult rayTrace) {
      if (rayTrace instanceof BlockHitResult bhr && this.isNoGravity()) {
         BlockPos blockPos = bhr.getBlockPos();
         BlockState blockState = this.level().getBlockState(blockPos);
         var n = bhr.getDirection().getNormal();
         Vec3 faceNormalVec = new Vec3(n.getX(), n.getY(), n.getZ());
         Vec3 motionVec = new Vec3(this.motionX, this.motionY, this.motionZ);
         Vec3 reflectVec = faceNormalVec.scale(2.0 * motionVec.dot(faceNormalVec)).subtract(motionVec);
         Vec3 bounceVec = reflectVec.scale(-0.75);
         this.motionX = bounceVec.x;
         this.motionY = bounceVec.y;
         this.motionZ = bounceVec.z;
         this.playSound(SoundEvents.PLAYER_ATTACK_NODAMAGE, 1.0F, 2.2F / this.random.nextFloat() * 0.2F + 0.9F);
         if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, blockState), this.getX(), this.getY(), this.getZ(), 5, 0.1, 0.1, 0.1, 0.05);
         }
         if (!blockState.isAir()) {
            blockState.entityInside(this.level(), blockPos, this);
         }
      } else {
         super.onHit(rayTrace);
      }
   }

   @Override
   protected boolean canBeCaughtInMidair(Entity shooter, Entity entityHit) {
      return shooter == entityHit;
   }

   @Override
   public boolean isInGround() {
      return this.inGround;
   }
}
