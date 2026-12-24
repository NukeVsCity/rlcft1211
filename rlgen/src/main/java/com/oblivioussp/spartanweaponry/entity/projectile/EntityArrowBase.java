package com.oblivioussp.spartanweaponry.entity.projectile;

import com.oblivioussp.spartanweaponry.item.ItemArrowSW;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 1.12 EntityArrowBase: Spartan arrows (base damage per type, range multiplier on the shot velocity, optional potion like tipped arrows). */
public abstract class EntityArrowBase extends EntityArrow112 {
   protected static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(EntityArrowBase.class, EntityDataSerializers.INT);
   final PotionHolder potion = new PotionHolder();

   protected EntityArrowBase(EntityType<? extends EntityArrowBase> type, Level worldIn) {
      super(type, worldIn);
   }

   protected EntityArrowBase(EntityType<? extends EntityArrowBase> type, Level worldIn, LivingEntity shooter, float arrowDamage) {
      super(type, worldIn, shooter);
      this.setDamage(arrowDamage);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(COLOR, 0);
   }

   @Override
   public void shoot(Entity shooter, float pitch, float yaw, float p, float velocity, float inaccuracy) {
      super.shoot(shooter, pitch, yaw, p, (float)((double)velocity * this.getRangeMultiplier()), inaccuracy);
   }

   public void setPotionEffect(ItemStack stack) {
      if (stack.getItem() == this.getTippedArrowItem()) {
         this.potion.set(stack);
         this.entityData.set(COLOR, this.potion.color());
      } else if (stack.getItem() == this.getNormalArrowItem()) {
         this.potion.clear();
         this.entityData.set(COLOR, 0);
      }
   }

   public void addEffect(MobEffectInstance effect) {
      this.potion.add(effect);
      this.entityData.set(COLOR, this.potion.color());
   }

   @Override
   public void tick() {
      super.tick();
      if (this.level().isClientSide) {
         if (this.inGround) {
            if (this.timeInGround % 5 == 0) {
               PotionHolder.particles(this, this.getColor(), 1);
            }
         } else {
            PotionHolder.particles(this, this.getColor(), 2);
         }
      } else if (this.inGround && this.timeInGround != 0 && !this.potion.contents.customEffects().isEmpty() && this.timeInGround >= 600) {
         this.level().broadcastEntityEvent(this, (byte)0);
         this.potion.clear();
         this.entityData.set(COLOR, -1);
      }
   }

   public int getColor() {
      return this.entityData.get(COLOR);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      this.potion.save(compound);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.potion.load(compound);
      if (!this.potion.isEmpty()) {
         this.entityData.set(COLOR, this.potion.color());
      }
   }

   /** potion effects: duration / 8 (at least 1), custom effects in full */
   @Override
   protected void arrowHit(LivingEntity living) {
      super.arrowHit(living);
      this.potion.contents.potion().ifPresent(p -> {
         for (MobEffectInstance e : p.value().getEffects()) {
            living.addEffect(new MobEffectInstance(e.getEffect(), Math.max(e.getDuration() / 8, 1), e.getAmplifier(), e.isAmbient(), e.isVisible()));
         }
      });
      for (MobEffectInstance e : this.potion.contents.customEffects()) {
         living.addEffect(new MobEffectInstance(e));
      }
   }

   @Override
   protected ItemStack getArrowStack() {
      ItemStack itemstack = new ItemStack(this.getArrowItem());
      this.potion.applyTo(itemstack);
      return itemstack;
   }

   public abstract ArrowType getArrowType();

   protected abstract ItemArrowSW getNormalArrowItem();

   protected abstract ItemArrowSW getTippedArrowItem();

   protected ItemArrowSW getArrowItem() {
      return this.potion.isEmpty() ? this.getNormalArrowItem() : this.getTippedArrowItem();
   }

   protected double getRangeMultiplier() {
      return this.getArrowItem().getRangeMultiplier();
   }

   @Override
   public void handleEntityEvent(byte id) {
      if (id == 0) {
         int i = this.getColor();
         if (i > 0) {
            PotionHolder.particles(this, i, 20);
         }
      } else {
         super.handleEntityEvent(id);
      }
   }

   public enum ArrowType {
      WOOD,
      IRON,
      DIAMOND,
      EXPLOSIVE,
      DEFAULT
   }
}
