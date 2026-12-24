package com.oblivioussp.spartanweaponry.entity.projectile;

import com.oblivioussp.spartanweaponry.api.IWeaponPropertyContainer;
import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.weaponproperty.IPropertyCallback;
import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponProperty;
import com.oblivioussp.spartanweaponry.init.EnchantmentRegistrySW;
import com.oblivioussp.spartanweaponry.init.EntityRegistrySW;
import com.oblivioussp.spartanweaponry.init.SoundRegistry;
import com.oblivioussp.spartanweaponry.item.ItemThrowingWeapon;
import com.oblivioussp.spartanweaponry.util.DamageSourcesSW;
import com.oblivioussp.spartanweaponry.util.EnchHelper;
import com.oblivioussp.spartanweaponry.util.NBTHelper;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 1.12 EntityThrownWeapon ("spartanweaponry:dagger_thrown"; knives, axes, javelins and boomerangs extend it): carries the weapon stack
 * (one ammo, not the original), weapon property callbacks on hit, 1 durability per hit, bounces back off the target, sticks in blocks
 * (losing its enchantments), Return enchantment flies it back to the thrower, catching it merges it into the stack with the same UUID.
 */
public class EntityThrownWeapon extends EntityArrow112 {
   public static final String NBT_WEAPON = "weapon";
   public static final String NBT_LIFE = "life";
   protected static final EntityDataAccessor<ItemStack> DATA_WEAPON = SynchedEntityData.defineId(EntityThrownWeapon.class, EntityDataSerializers.ITEM_STACK);
   protected static final EntityDataAccessor<Byte> DATA_RETURN = SynchedEntityData.defineId(EntityThrownWeapon.class, EntityDataSerializers.BYTE);
   protected boolean isReturning = false;
   protected boolean playedReturnSound = false;

   public EntityThrownWeapon(EntityType<? extends EntityThrownWeapon> type, Level world) {
      super(type, world);
   }

   public EntityThrownWeapon(Level world, LivingEntity shooter) {
      this(EntityRegistrySW.DAGGER_THROWN.get(), world, shooter);
   }

   protected EntityThrownWeapon(EntityType<? extends EntityThrownWeapon> type, Level world, LivingEntity shooter) {
      super(type, world, shooter);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_WEAPON, ItemStack.EMPTY);
      builder.define(DATA_RETURN, (byte)0);
   }

   public void setWeapon(ItemStack weaponStack) {
      ItemStack stack = weaponStack.copy();
      if (NBTHelper.hasTag(stack) && stack.getItem() instanceof ItemThrowingWeapon tw) {
         int maxAmmo = tw.getMaxAmmoBase();
         NBTHelper.edit(stack, t -> {
            t.putInt(ItemThrowingWeapon.NBT_AMMO_USED, maxAmmo - 1);
            t.putBoolean(ItemThrowingWeapon.NBT_ORIGINAL, false);
         });
      }
      this.entityData.set(DATA_WEAPON, stack, true);
      this.entityData.set(DATA_RETURN, (byte)EnchHelper.level(stack, EnchantmentRegistrySW.THROWING_RETURN), true);
   }

   @Override
   protected ItemStack getArrowStack() {
      return this.entityData.get(DATA_WEAPON);
   }

   public ItemStack getWeaponStack() {
      return this.getArrowStack();
   }

   public boolean isReturning() {
      return this.isReturning;
   }

   public boolean isValidThrowingWeapon() {
      return !this.getWeaponStack().isEmpty();
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putShort(NBT_LIFE, (short)this.ticksInGround);
      if (!this.getWeaponStack().isEmpty()) {
         compound.put(NBT_WEAPON, this.getWeaponStack().save(this.registryAccess()));
      }
      compound.putByte("returnLevel", this.entityData.get(DATA_RETURN));
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.ticksInGround = compound.getShort(NBT_LIFE);
      if (compound.contains(NBT_WEAPON, 10)) {
         this.entityData.set(DATA_WEAPON, ItemStack.parse(this.registryAccess(), compound.getCompound(NBT_WEAPON)).orElse(ItemStack.EMPTY));
      }
      this.entityData.set(DATA_RETURN, compound.getByte("returnLevel"));
   }

   @Override
   protected void onHit(HitResult raytraceResultIn) {
      if (raytraceResultIn instanceof EntityHitResult ehr) {
         Entity entity = ehr.getEntity();
         ItemStack weapon = this.getWeaponStack();
         float i = (float)this.getDamage();
         float damage = i;
         if (this.noClip) {
            return;
         }
         Entity shooter = this.getOwner();
         DamageSource damagesource;
         if (shooter == null) {
            damagesource = DamageSourcesSW.causeThrownWeaponMobDamage(this, this);
         } else if (shooter instanceof Player p) {
            damagesource = DamageSourcesSW.causeThrownWeaponPlayerDamage(this, p);
         } else {
            damagesource = DamageSourcesSW.causeThrownWeaponMobDamage(this, shooter);
         }
         if (weapon.getItem() instanceof IWeaponPropertyContainer container && entity instanceof LivingEntity victim && shooter instanceof LivingEntity attacker
            && !entity.is(shooter)) {
            float damageDirect = container.getDirectAttackDamage();
            ToolMaterialEx materialEx = container.getMaterialEx();
            for (WeaponProperty prop : container.getAllWeaponProperties()) {
               IPropertyCallback callback = prop.getCallback();
               if (callback != null) {
                  damage = callback.modifyDamageDealt(materialEx, damage, damageDirect + 1.0F, damagesource, attacker, victim);
                  callback.onHitEntity(materialEx, weapon, victim, attacker, this);
               }
            }
            for (WeaponProperty prop : materialEx.getAllWeaponProperties()) {
               IPropertyCallback callback = prop.getCallback();
               if (callback != null) {
                  damage = callback.modifyDamageDealt(materialEx, damage, damageDirect + 1.0F, damagesource, attacker, victim);
                  callback.onHitEntity(materialEx, weapon, victim, attacker, this);
               }
            }
         }
         if (this.isOnFire() && entity.getType() != EntityType.ENDERMAN) {
            entity.igniteForSeconds(5.0F);
         }
         if (entity.hurt(damagesource, damage)) {
            if (this.level() instanceof ServerLevel sl) {
               if (damage > i) {
                  sl.sendParticles(ParticleTypes.ENCHANTED_HIT, entity.getX(), entity.getY() + entity.getBbHeight() / 2.0F, entity.getZ(), 16, 0.2, 0.2, 0.2, 0.0);
               } else if (damage < i) {
                  sl.sendParticles(ParticleTypes.SMOKE, entity.getX(), entity.getY() + entity.getBbHeight() / 2.0F, entity.getZ(), 16, 0.2, 0.2, 0.2, 0.0);
               }
            }
            if (weapon.getMaxStackSize() == 1 && ItemThrowingWeapon.attemptDamageItem(weapon, 1, this.level(), null)) {
               this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ITEM_BREAK, this.getSoundSource(), 0.8F,
                  0.8F + this.level().random.nextFloat() * 0.4F);
               for (int j = 0; j < 5; j++) {
                  Vec3 vec3d = new Vec3(((double)this.random.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0);
                  vec3d = vec3d.xRot(-this.getXRot() * (float)(Math.PI / 180.0));
                  vec3d = vec3d.yRot(-this.getYRot() * (float)(Math.PI / 180.0));
                  double d0 = (double)(-this.random.nextFloat()) * 0.6 - 0.3;
                  Vec3 vec3d1 = new Vec3(((double)this.random.nextFloat() - 0.5) * 0.3, d0, 0.6);
                  vec3d1 = vec3d1.xRot(-this.getXRot() * (float)(Math.PI / 180.0));
                  vec3d1 = vec3d1.yRot(-this.getYRot() * (float)(Math.PI / 180.0));
                  vec3d1 = vec3d1.add(this.getX(), this.getY() + (double)this.getEyeHeight(), this.getZ());
                  ItemParticleOption opt = new ItemParticleOption(ParticleTypes.ITEM, weapon);
                  if (this.level() instanceof ServerLevel sl) {
                     sl.sendParticles(opt, vec3d1.x, vec3d1.y, vec3d1.z, 0, vec3d.x, vec3d.y + 0.05, vec3d.z, 0.0);
                  } else {
                     this.level().addParticle(opt, vec3d1.x, vec3d1.y, vec3d1.z, vec3d.x, vec3d.y + 0.05, vec3d.z);
                  }
               }
               this.discard();
            }
            if (entity instanceof LivingEntity living) {
               if (this.knockbackStrength > 0) {
                  float f1 = Mth.sqrt((float)(this.motionX * this.motionX + this.motionZ * this.motionZ));
                  if (f1 > 0.0F) {
                     living.push(this.motionX * (double)this.knockbackStrength * 0.6F / (double)f1, 0.1, this.motionZ * (double)this.knockbackStrength * 0.6F / (double)f1);
                  }
               }
               if (shooter instanceof LivingEntity && this.level() instanceof ServerLevel sl) {
                  EnchantmentHelper.doPostAttackEffects(sl, living, damagesource);
               }
               this.arrowHit(living);
               if (shooter != null && living != shooter && living instanceof Player && shooter instanceof ServerPlayer sp) {
                  sp.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.ARROW_HIT_PLAYER, 0.0F));
               }
            }
            this.playSound(SoundRegistry.THROWING_WEAPON_HIT.get(), 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
            if (entity.getType() != EntityType.ENDERMAN) {
               this.motionX *= -0.1;
               this.motionY *= -0.1;
               this.motionZ *= -0.1;
               this.setYRot(this.getYRot() + 180.0F);
               this.yRotO += 180.0F;
            }
         } else {
            this.motionX *= -0.1F;
            this.motionY *= -0.1F;
            this.motionZ *= -0.1F;
            this.setYRot(this.getYRot() + 180.0F);
            this.yRotO += 180.0F;
            this.ticksInAir = 0;
            if (!this.level().isClientSide && this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ < 0.001F) {
               if (this.entityData.get(DATA_RETURN) > 0 && !this.noClip) {
                  this.noClip = true;
               }
               if (this.pickup == Pickup.ALLOWED) {
                  this.dropAsItem();
               }
               this.discard();
            }
         }
      } else if (!this.noClip && raytraceResultIn instanceof BlockHitResult bhr) {
         if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, this.level().getBlockState(bhr.getBlockPos())), this.getX(), this.getY(), this.getZ(), 5,
               0.1, 0.1, 0.1, 0.05);
         }
         this.removeEnchantments(this.getArrowStack());
         super.onHit(raytraceResultIn);
      }
   }

   protected void removeEnchantments(ItemStack stack) {
      if (stack.isEnchanted() && NBTHelper.hasKey(stack, ItemThrowingWeapon.NBT_AMMO_USED)) {
         stack.set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
         if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.WITCH, this.getX(), this.getY(), this.getZ(), 10, 0.1, 0.1, 0.1, 0.2);
         }
      }
   }

   protected void dropAsItem() {
      ItemStack stack = this.getArrowStack();
      this.removeEnchantments(stack);
      this.spawnAtLocation(stack, 0.1F);
   }

   @Override
   public void playerTouch(Player entityIn) {
      if (this.inGround) {
         this.attemptCatch(entityIn);
      }
   }

   protected boolean attemptCatch(Player player) {
      if (!this.level().isClientSide && this.shakeTime <= 0) {
         boolean flag = this.pickup == Pickup.ALLOWED || this.pickup == Pickup.CREATIVE_ONLY && player.getAbilities().instabuild;
         if (this.pickup == Pickup.ALLOWED) {
            boolean pickUpAsNewItem = true;
            ItemStack weapon = this.getWeaponStack();
            UUID weaponId = NBTHelper.getUUID(weapon, ItemThrowingWeapon.NBT_UUID);
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
               ItemStack slotStack = player.getInventory().getItem(i);
               if (ItemStack.isSameItem(slotStack, weapon) && weaponId != null && weaponId.equals(NBTHelper.getUUID(slotStack, ItemThrowingWeapon.NBT_UUID))
                  && weapon.getItem() instanceof ItemThrowingWeapon) {
                  int maxAmmo = ((ItemThrowingWeapon)slotStack.getItem()).getMaxAmmo(slotStack);
                  int currentAmmo = maxAmmo - ItemThrowingWeapon.ammoUsed(slotStack);
                  if (currentAmmo < maxAmmo) {
                     int itemDamage = slotStack.getDamageValue() + weapon.getDamageValue();
                     if (itemDamage > slotStack.getMaxDamage()) {
                        player.onEquippedItemBroken(weapon.getItem(), net.minecraft.world.entity.EquipmentSlot.MAINHAND);
                        itemDamage -= slotStack.getMaxDamage() + 1;
                     } else {
                        currentAmmo++;
                        NBTHelper.setInt(slotStack, ItemThrowingWeapon.NBT_AMMO_USED, maxAmmo - currentAmmo);
                     }
                     slotStack.setDamageValue(itemDamage);
                     pickUpAsNewItem = false;
                     flag = true;
                     break;
                  }
               }
            }
            if (pickUpAsNewItem) {
               ItemStack pickUpStack = this.getArrowStack().copy();
               this.removeEnchantments(pickUpStack);
               flag = player.getInventory().add(pickUpStack);
            }
         }
         if (flag) {
            player.take(this, 1);
            this.discard();
         }
         return flag;
      }
      return false;
   }

   protected boolean canBeCaughtInMidair(Entity shooter, Entity entityHit) {
      return shooter == entityHit && this.noClip;
   }

   public int getTicksInAir() {
      return this.ticksInAir;
   }

   @Override
   protected boolean reverseYawWhenNoClip() {
      return true;
   }

   /** 1.12 EntityThrownWeapon.onUpdate (replaces EntityArrow.onUpdate) */
   @Override
   public void tick() {
      this.loadMotion();
      if (this.inGround) {
         this.ticksInGround++;
      }
      Entity shooter = this.getOwner();
      if (this.timeInGround > 4 || this.isReturning && shooter != null) {
         int returnLevel = this.entityData.get(DATA_RETURN);
         if (returnLevel > 0 && shooter != null && shooter.isAlive() && (!(shooter instanceof ServerPlayer) || !((Player)shooter).isSpectator())) {
            if (!this.isReturning) {
               this.noClip = true;
               this.inGround = false;
               this.isReturning = true;
               this.setNoGravity(true);
            }
            Vec3 distance = shooter.getEyePosition(1.0F).subtract(this.position());
            this.setPosRaw(this.getX(), this.getY() + distance.y * 0.015 * (double)returnLevel, this.getZ());
            if (this.level().isClientSide) {
               this.yo = this.getY();
            }
            double velocity = 1.0 + 0.25 * (double)(returnLevel - 1);
            Vec3 motionVec = distance.normalize().scale(velocity);
            this.motionX = motionVec.x;
            this.motionY = motionVec.y;
            this.motionZ = motionVec.z;
            if (!this.playedReturnSound) {
               this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundRegistry.THROWING_WEAPON_RETURN.get(), SoundSource.NEUTRAL, 10.0F, 0.1F);
               this.playedReturnSound = true;
            }
         } else if (returnLevel > 0 && (shooter == null || !shooter.isAlive())) {
            this.noClip = false;
            this.isReturning = false;
            this.setNoGravity(false);
            this.entityData.set(DATA_RETURN, (byte)0);
         }
      }
      if (this.ticksInGround >= 1200) {
         if (this.pickup == Pickup.ALLOWED) {
            this.dropAsItem();
         }
         this.discard();
      }
      if (!this.inGround) {
         this.ticksInAir++;
      } else if (this.ticksInAir != 0) {
         this.ticksInAir = 0;
      }
      this.storeMotion();
      this.baseTick();
      this.loadMotion();
      if (this.xRotO == 0.0F && this.yRotO == 0.0F) {
         float f = Mth.sqrt((float)(this.motionX * this.motionX + this.motionZ * this.motionZ));
         this.setYRot((float)(Mth.atan2(this.motionX, this.motionZ) * (180.0 / Math.PI)));
         this.setXRot((float)(Mth.atan2(this.motionY, f) * (180.0 / Math.PI)));
         this.yRotO = this.getYRot();
         this.xRotO = this.getXRot();
      }
      BlockPos blockpos = new BlockPos(this.xTile, this.yTile, this.zTile);
      BlockState iblockstate = this.level().getBlockState(blockpos);
      if (!this.noClip && this.insideStuckBlock(blockpos, iblockstate)) {
         this.inGround = true;
      }
      if (this.shakeTime > 0) {
         this.shakeTime--;
      }
      if (this.inGround && !this.noClip) {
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
               if (this.pickup == Pickup.ALLOWED) {
                  this.dropAsItem();
               }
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
         boolean caught = false;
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
            if (shooter instanceof Player owner) {
               if (this.canBeCaughtInMidair(owner, entityplayer)) {
                  caught = this.attemptCatch(entityplayer);
               }
               if (!owner.canHarmPlayer(entityplayer)) {
                  raytraceresult = null;
               }
            }
         }
         if (raytraceresult != null && !caught && !net.neoforged.neoforge.event.EventHooks.onProjectileImpact(this, raytraceresult)) {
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
            f1 = EnchHelper.level(this.getWeaponStack(), EnchantmentRegistrySW.THROWING_HYDRODYNAMIC) > 0 ? 0.99F : 0.6F;
         }
         if (this.isInWaterRainOrBubble()) {
            this.clearFire();
         }
         if (!this.noClip) {
            this.motionX *= f1;
            this.motionY *= f1;
            this.motionZ *= f1;
            if (!this.isNoGravity()) {
               this.motionY -= 0.05F;
            }
         }
         this.setPos(this.getX(), this.getY(), this.getZ());
         this.checkInsideBlocks();
      }
      this.storeMotion();
   }

   public Entity getThrower() {
      return this.getOwner();
   }

   @Override
   public void kill() {
      if (this.pickup == Pickup.ALLOWED) {
         this.dropAsItem();
      }
      super.kill();
   }
}
