package com.oblivioussp.spartanweaponry.entity.projectile;

import com.oblivioussp.spartanweaponry.init.EntityRegistrySW;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;
import com.oblivioussp.spartanweaponry.util.ExplosionHelper;
import java.util.Optional;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 1.12 EntityDynamite (an EntityThrowable): bounces (ground: x/z * 0.7, y * -0.5), gravity 0.05, drag 0.99 / water 0.6, explodes
 * with strength 2 (explosionStrengthArrowExplosive, as 1.12 ExplosionHelper used) after fuseTicksDynamite (60). Impacts do nothing.
 */
public class EntityDynamite extends Projectile implements net.minecraft.world.entity.projectile.ItemSupplier {
   protected int timer;
   protected boolean stuckToSomething = false;
   protected int fuseTicks;
   protected int ignoreTime = 0;
   protected Entity ignoreEntity;

   public EntityDynamite(EntityType<? extends EntityDynamite> type, Level worldIn) {
      super(type, worldIn);
      this.fuseTicks = ConfigHandler.fuseTicksDynamite;
   }

   public EntityDynamite(Level worldIn, LivingEntity throwerIn) {
      this(EntityRegistrySW.DYNAMITE.get(), worldIn);
      this.setPos(throwerIn.getX(), throwerIn.getY() + (double)throwerIn.getEyeHeight() - 0.1F, throwerIn.getZ());
      this.setOwner(throwerIn);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
   }

   /** 1.12 EntityThrowable.shoot(entity, ...) */
   public void shoot(Entity shooter, float pitch, float yaw, float p, float velocity, float inaccuracy) {
      float f = -Mth.sin(yaw * (float)(Math.PI / 180.0)) * Mth.cos(pitch * (float)(Math.PI / 180.0));
      float f1 = -Mth.sin((pitch + p) * (float)(Math.PI / 180.0));
      float f2 = Mth.cos(yaw * (float)(Math.PI / 180.0)) * Mth.cos(pitch * (float)(Math.PI / 180.0));
      this.shoot(f, f1, f2, velocity, inaccuracy);
      Vec3 sm = shooter.getDeltaMovement();
      Vec3 m = this.getDeltaMovement();
      this.setDeltaMovement(m.x + sm.x, shooter.onGround() ? m.y : m.y + sm.y, m.z + sm.z);
   }

   @Override
   public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
      float f = Mth.sqrt((float)(x * x + y * y + z * z));
      x = x / f + this.random.nextGaussian() * 0.0075F * (double)inaccuracy;
      y = y / f + this.random.nextGaussian() * 0.0075F * (double)inaccuracy;
      z = z / f + this.random.nextGaussian() * 0.0075F * (double)inaccuracy;
      x *= velocity;
      y *= velocity;
      z *= velocity;
      this.setDeltaMovement(x, y, z);
      float f1 = Mth.sqrt((float)(x * x + z * z));
      this.setYRot((float)(Mth.atan2(x, z) * (180.0 / Math.PI)));
      this.setXRot((float)(Mth.atan2(y, f1) * (180.0 / Math.PI)));
      this.yRotO = this.getYRot();
      this.xRotO = this.getXRot();
   }

   @Override
   public void tick() {
      this.baseTick();
      Vec3 motion = this.getDeltaMovement();
      double motionX = motion.x;
      double motionY = motion.y;
      double motionZ = motion.z;
      Vec3 currentPos = this.position();
      Vec3 nextPos = currentPos.add(motionX, motionY, motionZ);
      HitResult rayTrace = this.level().clip(new ClipContext(currentPos, nextPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
      if (rayTrace.getType() != HitResult.Type.MISS) {
         nextPos = rayTrace.getLocation();
      } else {
         rayTrace = null;
      }
      Entity hitEntity = null;
      double distanceToEntity = 0.0;
      boolean ignoreChosenEntity = false;
      for (Entity entityToCheck : this.level().getEntities(this, this.getBoundingBox().expandTowards(motionX, motionY, motionZ).inflate(1.0),
         e -> EntitySelector.NO_SPECTATORS.test(e) && e.isAlive() && e.isPickable())) {
         if (entityToCheck == this.ignoreEntity) {
            ignoreChosenEntity = true;
         } else if (this.getOwner() != null && this.tickCount < 2 && this.ignoreEntity == null) {
            this.ignoreEntity = entityToCheck;
            ignoreChosenEntity = true;
         } else {
            ignoreChosenEntity = false;
            AABB aabb = entityToCheck.getBoundingBox().inflate(0.3);
            Optional<Vec3> interceptResult = aabb.clip(currentPos, nextPos);
            if (interceptResult.isPresent()) {
               double sqDist = currentPos.distanceToSqr(interceptResult.get());
               if (sqDist < distanceToEntity || distanceToEntity == 0.0) {
                  hitEntity = entityToCheck;
                  distanceToEntity = sqDist;
               }
            }
         }
      }
      if (this.ignoreEntity != null) {
         if (ignoreChosenEntity) {
            this.ignoreTime = 2;
         } else if (this.ignoreTime-- <= 0) {
            this.ignoreEntity = null;
         }
      }
      if (hitEntity != null) {
         rayTrace = new EntityHitResult(hitEntity);
      }
      if (rayTrace != null) {
         net.neoforged.neoforge.event.EventHooks.onProjectileImpact(this, rayTrace);
      }
      this.move(MoverType.SELF, new Vec3(motionX, motionY, motionZ));
      Vec3 after = this.getDeltaMovement();
      motionX = after.x;
      motionY = after.y;
      motionZ = after.z;
      if (this.stuckToSomething) {
         motionX = 0.0;
         motionY = 0.0;
         motionZ = 0.0;
      } else if (this.onGround()) {
         motionX *= 0.7;
         motionZ *= 0.7;
         motionY *= -0.5;
      }
      if (!this.isNoGravity() && !this.stuckToSomething) {
         motionY -= 0.05;
      }
      this.timer++;
      if (this.timer >= this.fuseTicks) {
         ExplosionHelper.explode(this, this.getOwner(), this.blockPosition());
      } else {
         double friction = 0.99;
         if (this.isInWater()) {
            for (int i = 0; i < 4; i++) {
               this.level().addParticle(ParticleTypes.BUBBLE, this.getX() - motionX * 0.25, this.getY() - motionY * 0.25, this.getZ() - motionZ * 0.25, motionX, motionY, motionZ);
            }
            friction = 0.6;
         }
         motionX *= friction;
         motionY *= friction;
         motionZ *= friction;
         this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.25, this.getZ(), 0.0, 0.0, 0.0);
      }
      this.setDeltaMovement(motionX, motionY, motionZ);
      this.setPos(this.getX(), this.getY(), this.getZ());
      this.checkInsideBlocks();
   }

   /** rendered like 1.12 RenderSnowball with the dynamite item */
   @Override
   public net.minecraft.world.item.ItemStack getItem() {
      return new net.minecraft.world.item.ItemStack(com.oblivioussp.spartanweaponry.init.ItemRegistrySW.dynamite.get());
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("timer", this.timer);
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.timer = tag.getInt("timer");
   }
}
