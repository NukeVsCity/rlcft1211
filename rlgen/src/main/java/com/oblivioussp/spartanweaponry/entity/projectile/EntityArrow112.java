package com.oblivioussp.spartanweaponry.entity.projectile;

import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 1.12 EntityArrow, for Spartan's own projectiles (arrows, bolts, thrown weapons): the 1.12 onUpdate (gravity 0.05, drag 0.99 / water
 * 0.6, hit = ceil(speed * damage) + crit bonus, sticking in blocks with the 1.12 "block changed" check, 1200 ticks life), onHit,
 * findEntityOnPath (box grown by 0.3, shooter ignored for 5 ticks) and onCollideWithPlayer. A 1.21 AbstractArrow only so that bows
 * (ArrowItem.createArrow), buttons, dispensers and other mods see an arrow; none of AbstractArrow's own tick logic runs.
 */
public abstract class EntityArrow112 extends AbstractArrow {
   protected int xTile = -1;
   protected int yTile = -1;
   protected int zTile = -1;
   @Nullable
   protected BlockState inTile;
   protected int timeInGround;
   protected int ticksInGround;
   protected int ticksInAir;
   protected double damage = 2.0;
   protected int knockbackStrength;
   protected boolean noClip;
   protected double motionX;
   protected double motionY;
   protected double motionZ;

   protected EntityArrow112(EntityType<? extends EntityArrow112> type, Level world) {
      super(type, world);
   }

   protected EntityArrow112(EntityType<? extends EntityArrow112> type, Level world, double x, double y, double z) {
      this(type, world);
      this.setPos(x, y, z);
   }

   protected EntityArrow112(EntityType<? extends EntityArrow112> type, Level world, LivingEntity shooter) {
      this(type, world, shooter.getX(), shooter.getY() + (double)shooter.getEyeHeight() - 0.1F, shooter.getZ());
      this.setOwner(shooter);
      this.pickup = shooter instanceof Player ? Pickup.ALLOWED : Pickup.DISALLOWED;
   }

   /** the pickup stack (1.12 getArrowStack) */
   protected abstract ItemStack getArrowStack();

   @Override
   protected ItemStack getPickupItem() {
      return this.getArrowStack();
   }

   @Override
   protected ItemStack getDefaultPickupItem() {
      return new ItemStack(Items.ARROW);
   }

   @Nullable
   public Entity shootingEntity() {
      return this.getOwner();
   }

   protected void loadMotion() {
      Vec3 m = this.getDeltaMovement();
      this.motionX = m.x;
      this.motionY = m.y;
      this.motionZ = m.z;
   }

   protected void storeMotion() {
      this.setDeltaMovement(this.motionX, this.motionY, this.motionZ);
   }

   /** 1.12 shoot(Entity shooter, pitch, yaw, p, velocity, inaccuracy): adds the shooter's motion (not motionY on ground) */
   public void shoot(Entity shooter, float pitch, float yaw, float p, float velocity, float inaccuracy) {
      float f = -Mth.sin(yaw * (float)(Math.PI / 180.0)) * Mth.cos(pitch * (float)(Math.PI / 180.0));
      float f1 = -Mth.sin(pitch * (float)(Math.PI / 180.0));
      float f2 = Mth.cos(yaw * (float)(Math.PI / 180.0)) * Mth.cos(pitch * (float)(Math.PI / 180.0));
      this.shoot(f, f1, f2, velocity, inaccuracy);
      Vec3 sm = shooter.getDeltaMovement();
      Vec3 m = this.getDeltaMovement();
      this.setDeltaMovement(m.x + sm.x, shooter.onGround() ? m.y : m.y + sm.y, m.z + sm.z);
   }

   @Override
   public void shootFromRotation(Entity shooter, float pitch, float yaw, float p, float velocity, float inaccuracy) {
      this.shoot(shooter, pitch, yaw, p, velocity, inaccuracy);
   }

   /** 1.12 shoot(x, y, z, velocity, inaccuracy): gaussian spread 0.0075 * inaccuracy */
   @Override
   public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
      float f = Mth.sqrt((float)(x * x + y * y + z * z));
      x /= f;
      y /= f;
      z /= f;
      x += this.random.nextGaussian() * 0.0075F * (double)inaccuracy;
      y += this.random.nextGaussian() * 0.0075F * (double)inaccuracy;
      z += this.random.nextGaussian() * 0.0075F * (double)inaccuracy;
      x *= velocity;
      y *= velocity;
      z *= velocity;
      this.setDeltaMovement(x, y, z);
      float f1 = Mth.sqrt((float)(x * x + z * z));
      this.setYRot((float)(Mth.atan2(x, z) * 180.0F / (float)Math.PI));
      this.setXRot((float)(Mth.atan2(y, f1) * 180.0F / (float)Math.PI));
      this.yRotO = this.getYRot();
      this.xRotO = this.getXRot();
      this.ticksInGround = 0;
   }

   @Override
   public void lerpMotion(double x, double y, double z) {
      this.setDeltaMovement(x, y, z);
      if (this.xRotO == 0.0F && this.yRotO == 0.0F) {
         float f = Mth.sqrt((float)(x * x + z * z));
         this.setXRot((float)(Mth.atan2(y, f) * 180.0F / (float)Math.PI));
         this.setYRot((float)(Mth.atan2(x, z) * 180.0F / (float)Math.PI));
         this.xRotO = this.getXRot();
         this.yRotO = this.getYRot();
         this.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
         this.ticksInGround = 0;
      }
   }

   /** the stuck-in block's collision box contains the position */
   protected boolean insideStuckBlock(BlockPos pos, BlockState state) {
      if (state.isAir()) {
         return false;
      }
      VoxelShape shape = state.getCollisionShape(this.level(), pos);
      if (shape.isEmpty()) {
         return false;
      }
      Vec3 p = this.position();
      for (AABB aabb : shape.toAabbs()) {
         if (aabb.move(pos).contains(p)) {
            return true;
         }
      }
      return false;
   }

   @Override
   public void tick() {
      this.baseTick();
      this.loadMotion();
      if (this.xRotO == 0.0F && this.yRotO == 0.0F) {
         float f = Mth.sqrt((float)(this.motionX * this.motionX + this.motionZ * this.motionZ));
         this.setYRot((float)(Mth.atan2(this.motionX, this.motionZ) * 180.0F / (float)Math.PI));
         this.setXRot((float)(Mth.atan2(this.motionY, f) * 180.0F / (float)Math.PI));
         this.yRotO = this.getYRot();
         this.xRotO = this.getXRot();
      }
      BlockPos blockpos = new BlockPos(this.xTile, this.yTile, this.zTile);
      BlockState iblockstate = this.level().getBlockState(blockpos);
      if (this.insideStuckBlock(blockpos, iblockstate)) {
         this.inGround = true;
      }
      if (this.shakeTime > 0) {
         this.shakeTime--;
      }
      if (this.inGround) {
         if (iblockstate != this.inTile && this.level().noCollision(this, this.getBoundingBox().inflate(0.05))) {
            this.inGround = false;
            this.motionX *= this.random.nextFloat() * 0.2F;
            this.motionY *= this.random.nextFloat() * 0.2F;
            this.motionZ *= this.random.nextFloat() * 0.2F;
            this.ticksInGround = 0;
            this.ticksInAir = 0;
         } else {
            this.ticksInGround++;
            if (this.ticksInGround >= 1200) {
               this.discard();
            }
         }
         this.timeInGround++;
      } else {
         this.timeInGround = 0;
         this.ticksInAir++;
         Vec3 vec3d1 = this.position();
         Vec3 vec3d = new Vec3(this.getX() + this.motionX, this.getY() + this.motionY, this.getZ() + this.motionZ);
         HitResult raytraceresult = this.level().clip(new ClipContext(vec3d1, vec3d, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
         if (raytraceresult.getType() != HitResult.Type.MISS) {
            vec3d = raytraceresult.getLocation();
         } else {
            raytraceresult = null;
         }
         Entity entity = this.findEntityOnPath(vec3d1, vec3d);
         if (entity != null) {
            raytraceresult = new EntityHitResult(entity);
         }
         if (raytraceresult instanceof EntityHitResult ehr && ehr.getEntity() instanceof Player entityplayer) {
            if (this.getOwner() instanceof Player owner && !owner.canHarmPlayer(entityplayer)) {
               raytraceresult = null;
            }
         }
         if (raytraceresult != null && !net.neoforged.neoforge.event.EventHooks.onProjectileImpact(this, raytraceresult)) {
            this.onHit(raytraceresult);
         }
         if (this.isCritArrow()) {
            for (int k = 0; k < 4; k++) {
               this.level().addParticle(ParticleTypes.CRIT, this.getX() + this.motionX * (double)k / 4.0, this.getY() + this.motionY * (double)k / 4.0,
                  this.getZ() + this.motionZ * (double)k / 4.0, -this.motionX, -this.motionY + 0.2, -this.motionZ);
            }
         }
         this.moveAndRotate();
         float f1 = 0.99F;
         if (this.isInWater()) {
            for (int i = 0; i < 4; i++) {
               this.level().addParticle(ParticleTypes.BUBBLE, this.getX() - this.motionX * 0.25, this.getY() - this.motionY * 0.25, this.getZ() - this.motionZ * 0.25,
                  this.motionX, this.motionY, this.motionZ);
            }
            f1 = this.getWaterDrag();
         }
         if (this.isInWaterRainOrBubble()) {
            this.clearFire();
         }
         this.motionX *= f1;
         this.motionY *= f1;
         this.motionZ *= f1;
         if (!this.isNoGravity()) {
            this.motionY -= 0.05F;
         }
         this.setPos(this.getX(), this.getY(), this.getZ());
         this.checkInsideBlocks();
      }
      this.storeMotion();
   }

   protected float getWaterDrag() {
      return 0.6F;
   }

   /** position += motion, rotation follows the motion smoothed by 0.2 */
   protected void moveAndRotate() {
      this.setPosRaw(this.getX() + this.motionX, this.getY() + this.motionY, this.getZ() + this.motionZ);
      float f4 = Mth.sqrt((float)(this.motionX * this.motionX + this.motionZ * this.motionZ));
      if (this.noClip && this.reverseYawWhenNoClip()) {
         this.setYRot((float)(Mth.atan2(-this.motionX, -this.motionZ) * (180.0 / Math.PI)));
      } else {
         this.setYRot((float)(Mth.atan2(this.motionX, this.motionZ) * 180.0F / (float)Math.PI));
      }
      this.setXRot((float)(Mth.atan2(this.motionY, f4) * 180.0F / (float)Math.PI));
      while (this.getXRot() - this.xRotO < -180.0F) {
         this.xRotO -= 360.0F;
      }
      while (this.getXRot() - this.xRotO >= 180.0F) {
         this.xRotO += 360.0F;
      }
      while (this.getYRot() - this.yRotO < -180.0F) {
         this.yRotO -= 360.0F;
      }
      while (this.getYRot() - this.yRotO >= 180.0F) {
         this.yRotO += 360.0F;
      }
      this.setXRot(this.xRotO + (this.getXRot() - this.xRotO) * 0.2F);
      this.setYRot(this.yRotO + (this.getYRot() - this.yRotO) * 0.2F);
   }

   protected boolean reverseYawWhenNoClip() {
      return false;
   }

   /** 1.12 EntityArrow.onHit */
   protected void onHit(HitResult result) {
      if (result instanceof EntityHitResult ehr) {
         Entity entity = ehr.getEntity();
         float f = Mth.sqrt((float)(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ));
         int i = Mth.ceil((double)f * this.damage);
         if (this.isCritArrow()) {
            i += this.random.nextInt(i / 2 + 2);
         }
         DamageSource damagesource = this.arrowDamageSource();
         if (this.isOnFire() && entity.getType() != EntityType.ENDERMAN) {
            entity.igniteForSeconds(5.0F);
         }
         if (entity.hurt(damagesource, (float)i)) {
            if (entity instanceof LivingEntity living) {
               this.onLivingHit(living);
            }
            this.playSound(SoundEvents.ARROW_HIT, 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
            if (entity.getType() != EntityType.ENDERMAN) {
               this.discard();
            }
         } else {
            this.bounceOff();
         }
      } else if (result instanceof BlockHitResult bhr) {
         this.stickInBlock(bhr);
      }
   }

   protected DamageSource arrowDamageSource() {
      Entity owner = this.getOwner();
      return this.damageSources().arrow(this, owner == null ? this : owner);
   }

   /** arrow count, knockback, thorns/arthropod, arrowHit, the "arrow hit player" game event */
   protected void onLivingHit(LivingEntity living) {
      if (!this.level().isClientSide) {
         living.setArrowCount(living.getArrowCount() + 1);
      }
      if (this.knockbackStrength > 0) {
         float f1 = Mth.sqrt((float)(this.motionX * this.motionX + this.motionZ * this.motionZ));
         if (f1 > 0.0F) {
            living.push(this.motionX * (double)this.knockbackStrength * 0.6F / (double)f1, 0.1, this.motionZ * (double)this.knockbackStrength * 0.6F / (double)f1);
         }
      }
      Entity owner = this.getOwner();
      if (owner instanceof LivingEntity && this.level() instanceof ServerLevel sl) {
         EnchantmentHelper.doPostAttackEffects(sl, living, this.arrowDamageSource());
      }
      this.arrowHit(living);
      if (owner != null && living != owner && living instanceof Player && owner instanceof ServerPlayer sp) {
         sp.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.ARROW_HIT_PLAYER, 0.0F));
      }
   }

   protected void bounceOff() {
      this.motionX *= -0.1F;
      this.motionY *= -0.1F;
      this.motionZ *= -0.1F;
      this.setYRot(this.getYRot() + 180.0F);
      this.yRotO += 180.0F;
      this.ticksInAir = 0;
      if (!this.level().isClientSide && this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ < 0.001F) {
         if (this.pickup == Pickup.ALLOWED) {
            this.spawnAtLocation(this.getArrowStack(), 0.1F);
         }
         this.discard();
      }
   }

   protected void stickInBlock(BlockHitResult result) {
      BlockPos blockpos = result.getBlockPos();
      this.xTile = blockpos.getX();
      this.yTile = blockpos.getY();
      this.zTile = blockpos.getZ();
      BlockState state = this.level().getBlockState(blockpos);
      this.inTile = state;
      this.motionX = (float)(result.getLocation().x - this.getX());
      this.motionY = (float)(result.getLocation().y - this.getY());
      this.motionZ = (float)(result.getLocation().z - this.getZ());
      float f = Mth.sqrt((float)(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ));
      this.setPosRaw(this.getX() - this.motionX / (double)f * 0.05F, this.getY() - this.motionY / (double)f * 0.05F, this.getZ() - this.motionZ / (double)f * 0.05F);
      this.playSound(SoundEvents.ARROW_HIT, 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
      this.inGround = true;
      this.shakeTime = 7;
      this.setCritArrow(false);
      if (!state.isAir()) {
         state.entityInside(this.level(), blockpos, this);
         state.onProjectileHit(this.level(), state, result, this);
      }
   }

   @Override
   public void move(MoverType type, Vec3 pos) {
      super.move(type, pos);
      if (this.inGround) {
         this.xTile = Mth.floor(this.getX());
         this.yTile = Mth.floor(this.getY());
         this.zTile = Mth.floor(this.getZ());
      }
   }

   protected void arrowHit(LivingEntity living) {
   }

   /** 1.12 findEntityOnPath */
   @Nullable
   protected Entity findEntityOnPath(Vec3 start, Vec3 end) {
      Entity entity = null;
      List<Entity> list = this.level().getEntities(this, this.getBoundingBox().expandTowards(this.motionX, this.motionY, this.motionZ).inflate(1.0),
         e -> EntitySelector.NO_SPECTATORS.test(e) && e.isAlive() && e.isPickable());
      double d0 = 0.0;
      for (Entity entity1 : list) {
         if (entity1 != this.getOwner() || this.ticksInAir >= 5) {
            AABB axisalignedbb = entity1.getBoundingBox().inflate(0.3F);
            Optional<Vec3> hit = axisalignedbb.clip(start, end);
            if (hit.isPresent()) {
               double d1 = start.distanceToSqr(hit.get());
               if (d1 < d0 || d0 == 0.0) {
                  entity = entity1;
                  d0 = d1;
               }
            }
         }
      }
      return entity;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putInt("xTile", this.xTile);
      compound.putInt("yTile", this.yTile);
      compound.putInt("zTile", this.zTile);
      compound.putShort("life", (short)this.ticksInGround);
      if (this.inTile != null) {
         compound.put("inTile112", NbtUtils.writeBlockState(this.inTile));
      }
      compound.putDouble("damage", this.damage);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.xTile = compound.getInt("xTile");
      this.yTile = compound.getInt("yTile");
      this.zTile = compound.getInt("zTile");
      this.ticksInGround = compound.getShort("life");
      if (compound.contains("inTile112", 10)) {
         this.inTile = NbtUtils.readBlockState(this.level().holderLookup(Registries.BLOCK), compound.getCompound("inTile112"));
      }
      if (compound.contains("damage", 99)) {
         this.damage = compound.getDouble("damage");
      }
   }

   /** 1.12 onCollideWithPlayer (plus Spartan's EntityArrowMixin: into a collecting quiver first) */
   @Override
   public void playerTouch(Player player) {
      if (!this.level().isClientSide && this.inGround && this.shakeTime <= 0) {
         if (com.oblivioussp.spartanweaponry.util.QuiverHelper.collectArrow(this, player, this.getArrowStack())) {
            return;
         }
         boolean flag = this.pickup == Pickup.ALLOWED || this.pickup == Pickup.CREATIVE_ONLY && player.getAbilities().instabuild;
         if (this.pickup == Pickup.ALLOWED && !player.getInventory().add(this.getArrowStack())) {
            flag = false;
         }
         if (flag) {
            player.take(this, 1);
            this.discard();
         }
      }
   }

   public void setDamage(double d) {
      this.damage = d;
      this.setBaseDamage(d);
   }

   public double getDamage() {
      return this.damage;
   }

   public void setKnockbackStrength(int k) {
      this.knockbackStrength = k;
   }

   public boolean isInGround() {
      return this.inGround;
   }

   public int getTimeInGround() {
      return this.timeInGround;
   }

   @Override
   public boolean isAttackable() {
      return false;
   }
}
