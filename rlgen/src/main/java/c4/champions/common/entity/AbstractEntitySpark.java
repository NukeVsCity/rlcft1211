package c4.champions.common.entity;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** 1.12 AbstractEntitySpark: a shulker-bullet-like homing spark (Arctic/Cinder affixes) */
public abstract class AbstractEntitySpark extends Entity {
   private LivingEntity owner;
   private Entity target;
   private Direction direction;
   private int steps;
   private double targetDeltaX;
   private double targetDeltaY;
   private double targetDeltaZ;
   private UUID ownerUniqueId;
   private BlockPos ownerBlockPos;
   private UUID targetUniqueId;
   private BlockPos targetBlockPos;

   public AbstractEntitySpark(EntityType<? extends AbstractEntitySpark> type, Level worldIn) {
      super(type, worldIn);
      this.noPhysics = true;
   }

   public AbstractEntitySpark(EntityType<? extends AbstractEntitySpark> type, Level worldIn, LivingEntity ownerIn, Entity targetIn, Direction.Axis directionIn) {
      this(type, worldIn);
      this.owner = ownerIn;
      BlockPos blockpos = ownerIn.blockPosition();
      this.moveTo(blockpos.getX() + 0.5, blockpos.getY() + 0.5, blockpos.getZ() + 0.5, this.getYRot(), this.getXRot());
      this.target = targetIn;
      this.direction = Direction.UP;
      this.selectNextMoveDirection(directionIn);
   }

   @Nonnull
   @Override
   public SoundSource getSoundSource() {
      return SoundSource.HOSTILE;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
   }

   @Override
   protected void addAdditionalSaveData(@Nonnull CompoundTag compound) {
      if (this.owner != null) {
         BlockPos blockpos = this.owner.blockPosition();
         CompoundTag tag = new CompoundTag();
         tag.putUUID("UUID", this.owner.getUUID());
         tag.putInt("X", blockpos.getX());
         tag.putInt("Y", blockpos.getY());
         tag.putInt("Z", blockpos.getZ());
         compound.put("Owner", tag);
      }
      if (this.target != null) {
         BlockPos blockpos1 = this.target.blockPosition();
         CompoundTag tag = new CompoundTag();
         tag.putUUID("UUID", this.target.getUUID());
         tag.putInt("X", blockpos1.getX());
         tag.putInt("Y", blockpos1.getY());
         tag.putInt("Z", blockpos1.getZ());
         compound.put("Target", tag);
      }
      if (this.direction != null) {
         compound.putInt("Dir", this.direction.get3DDataValue());
      }
      compound.putInt("Steps", this.steps);
      compound.putDouble("TXD", this.targetDeltaX);
      compound.putDouble("TYD", this.targetDeltaY);
      compound.putDouble("TZD", this.targetDeltaZ);
   }

   @Override
   protected void readAdditionalSaveData(@Nonnull CompoundTag compound) {
      this.steps = compound.getInt("Steps");
      this.targetDeltaX = compound.getDouble("TXD");
      this.targetDeltaY = compound.getDouble("TYD");
      this.targetDeltaZ = compound.getDouble("TZD");
      if (compound.contains("Dir", 99)) {
         this.direction = Direction.from3DDataValue(compound.getInt("Dir"));
      }
      if (compound.contains("Owner", 10)) {
         CompoundTag t = compound.getCompound("Owner");
         this.ownerUniqueId = t.hasUUID("UUID") ? t.getUUID("UUID") : null;
         this.ownerBlockPos = new BlockPos(t.getInt("X"), t.getInt("Y"), t.getInt("Z"));
      }
      if (compound.contains("Target", 10)) {
         CompoundTag t = compound.getCompound("Target");
         this.targetUniqueId = t.hasUUID("UUID") ? t.getUUID("UUID") : null;
         this.targetBlockPos = new BlockPos(t.getInt("X"), t.getInt("Y"), t.getInt("Z"));
      }
   }

   private void setDirection(@Nullable Direction directionIn) {
      this.direction = directionIn;
   }

   private void selectNextMoveDirection(@Nullable Direction.Axis direction) {
      double d0 = 0.5;
      BlockPos blockpos;
      if (this.target == null) {
         blockpos = this.blockPosition().below();
      } else {
         d0 = (double)this.target.getBbHeight() * 0.5;
         blockpos = BlockPos.containing(this.target.getX(), this.target.getY() + d0, this.target.getZ());
      }
      double d1 = blockpos.getX() + 0.5;
      double d2 = blockpos.getY() + d0;
      double d3 = blockpos.getZ() + 0.5;
      Direction enumfacing = null;
      if (!blockpos.closerToCenterThan(this.position(), 2.0)) {
         BlockPos blockpos1 = this.blockPosition();
         List<Direction> list = Lists.newArrayList();
         if (direction != Direction.Axis.X) {
            if (blockpos1.getX() < blockpos.getX() && this.level().isEmptyBlock(blockpos1.east())) {
               list.add(Direction.EAST);
            } else if (blockpos1.getX() > blockpos.getX() && this.level().isEmptyBlock(blockpos1.west())) {
               list.add(Direction.WEST);
            }
         }
         if (direction != Direction.Axis.Y) {
            if (blockpos1.getY() < blockpos.getY() && this.level().isEmptyBlock(blockpos1.above())) {
               list.add(Direction.UP);
            } else if (blockpos1.getY() > blockpos.getY() && this.level().isEmptyBlock(blockpos1.below())) {
               list.add(Direction.DOWN);
            }
         }
         if (direction != Direction.Axis.Z) {
            if (blockpos1.getZ() < blockpos.getZ() && this.level().isEmptyBlock(blockpos1.south())) {
               list.add(Direction.SOUTH);
            } else if (blockpos1.getZ() > blockpos.getZ() && this.level().isEmptyBlock(blockpos1.north())) {
               list.add(Direction.NORTH);
            }
         }
         enumfacing = Direction.getRandom(this.random);
         if (list.isEmpty()) {
            for (int i = 5; !this.level().isEmptyBlock(blockpos1.relative(enumfacing)) && i > 0; i--) {
               enumfacing = Direction.getRandom(this.random);
            }
         } else {
            enumfacing = list.get(this.random.nextInt(list.size()));
         }
         d1 = this.getX() + enumfacing.getStepX();
         d2 = this.getY() + enumfacing.getStepY();
         d3 = this.getZ() + enumfacing.getStepZ();
      }
      this.setDirection(enumfacing);
      double d6 = d1 - this.getX();
      double d7 = d2 - this.getY();
      double d4 = d3 - this.getZ();
      double d5 = Math.sqrt(d6 * d6 + d7 * d7 + d4 * d4);
      if (d5 == 0.0) {
         this.targetDeltaX = 0.0;
         this.targetDeltaY = 0.0;
         this.targetDeltaZ = 0.0;
      } else {
         this.targetDeltaX = d6 / d5 * 0.15;
         this.targetDeltaY = d7 / d5 * 0.15;
         this.targetDeltaZ = d4 / d5 * 0.15;
      }
      this.hasImpulse = true;
      this.steps = 10 + this.random.nextInt(5) * 10;
   }

   @Override
   public void tick() {
      if (!this.level().isClientSide && this.level().getDifficulty() == Difficulty.PEACEFUL) {
         this.discard();
         return;
      }
      super.tick();
      Vec3 m = this.getDeltaMovement();
      if (!this.level().isClientSide) {
         if (this.target == null && this.targetUniqueId != null) {
            for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, new AABB(this.targetBlockPos).inflate(2))) {
               if (e.getUUID().equals(this.targetUniqueId)) {
                  this.target = e;
                  break;
               }
            }
            this.targetUniqueId = null;
         }
         if (this.owner == null && this.ownerUniqueId != null) {
            for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, new AABB(this.ownerBlockPos).inflate(2))) {
               if (e.getUUID().equals(this.ownerUniqueId)) {
                  this.owner = e;
                  break;
               }
            }
            this.ownerUniqueId = null;
         }
         if (this.target == null || !this.target.isAlive() || this.target instanceof Player p && p.isSpectator()) {
            if (!this.isNoGravity()) {
               m = m.add(0.0, -0.04, 0.0);
            }
         } else {
            this.targetDeltaX = Mth.clamp(this.targetDeltaX * 1.025, -1.0, 1.0);
            this.targetDeltaY = Mth.clamp(this.targetDeltaY * 1.025, -1.0, 1.0);
            this.targetDeltaZ = Mth.clamp(this.targetDeltaZ * 1.025, -1.0, 1.0);
            m = new Vec3(m.x + (this.targetDeltaX - m.x) * 0.2, m.y + (this.targetDeltaY - m.y) * 0.2, m.z + (this.targetDeltaZ - m.z) * 0.2);
         }
         this.setDeltaMovement(m);
         // 1.12 ProjectileHelper.forwardsRaycast(this, true, false, owner)
         HitResult raytraceresult = ProjectileUtil.getHitResultOnMoveVector(this,
            e -> e.isPickable() && e != this.owner && !e.noPhysics);
         // 1.12 also posted ProjectileImpactEvent for any entity; 1.21 only has it for Projectile
         if (raytraceresult.getType() != HitResult.Type.MISS) {
            this.bulletHit(raytraceresult);
         }
      }
      this.setPos(this.getX() + m.x, this.getY() + m.y, this.getZ() + m.z);
      ProjectileUtil.rotateTowardsMovement(this, 0.5F);
      if (this.level().isClientSide) {
         this.level().addParticle(this.getParticleType(), this.getX() - m.x, this.getY() - m.y + 0.15, this.getZ() - m.z, 0.0, 0.0, 0.0);
      } else if (this.target != null && this.target.isAlive()) {
         if (this.steps > 0) {
            this.steps--;
            if (this.steps == 0) {
               this.selectNextMoveDirection(this.direction == null ? null : this.direction.getAxis());
            }
         }
         if (this.direction != null) {
            BlockPos blockpos = this.blockPosition();
            Direction.Axis axis = this.direction.getAxis();
            if (this.level().getBlockState(blockpos.relative(this.direction)).isRedstoneConductor(this.level(), blockpos.relative(this.direction))) {
               this.selectNextMoveDirection(axis);
            } else {
               BlockPos blockpos1 = this.target.blockPosition();
               if (axis == Direction.Axis.X && blockpos.getX() == blockpos1.getX() || axis == Direction.Axis.Z && blockpos.getZ() == blockpos1.getZ()
                  || axis == Direction.Axis.Y && blockpos.getY() == blockpos1.getY()) {
                  this.selectNextMoveDirection(axis);
               }
            }
         }
      }
   }

   @Nullable
   protected LivingEntity getOwner() {
      return this.owner;
   }

   @Override
   public boolean isOnFire() {
      return false;
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double distance) {
      return distance < 16384.0;
   }

   @Override
   public float getLightLevelDependentMagicValue() {
      return 1.0F;
   }

   protected abstract ParticleOptions getParticleType();

   protected abstract void bulletHit(HitResult result);

   @Override
   public boolean isPickable() {
      return true;
   }

   @Override
   public boolean hurt(@Nonnull DamageSource source, float amount) {
      if (!this.level().isClientSide) {
         this.playSound(SoundEvents.SHULKER_BULLET_HURT, 1.0F, 1.0F);
         ((ServerLevel)this.level()).sendParticles(ParticleTypes.CRIT, this.getX(), this.getY(), this.getZ(), 15, 0.2, 0.2, 0.2, 0.0);
         this.discard();
      }
      return true;
   }
}
