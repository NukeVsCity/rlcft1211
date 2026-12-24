package com.oblivioussp.spartanweaponry.entity.projectile;

import com.oblivioussp.spartanweaponry.init.EntityRegistrySW;
import com.oblivioussp.spartanweaponry.init.ItemRegistrySW;
import com.oblivioussp.spartanweaponry.item.ItemBoltTipped;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 1.12 EntityBoltTipped (entity "spartanweaponry:bolt"): the standard bolt, with an optional potion (instant effects applied at once). */
public class EntityBoltTipped extends EntityBolt {
   protected static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(EntityBoltTipped.class, EntityDataSerializers.INT);
   final PotionHolder potion = new PotionHolder();

   public EntityBoltTipped(EntityType<? extends EntityBoltTipped> type, Level worldIn) {
      super(type, worldIn);
   }

   public EntityBoltTipped(Level worldIn, LivingEntity shooter) {
      this(EntityRegistrySW.BOLT.get(), worldIn, shooter);
   }

   protected EntityBoltTipped(EntityType<? extends EntityBoltTipped> type, Level worldIn, LivingEntity shooter) {
      super(type, worldIn, shooter);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(COLOR, 0);
   }

   public void setPotionEffect(ItemStack stack) {
      if (stack.getItem() instanceof ItemBoltTipped) {
         this.potion.set(stack);
         this.entityData.set(COLOR, this.potion.color());
      } else if (stack.getItem() == ItemRegistrySW.bolt.get()) {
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
         this.entityData.set(COLOR, 0);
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

   @Override
   protected void arrowHit(LivingEntity living) {
      super.arrowHit(living);
      this.potion.contents.potion().ifPresent(p -> {
         for (MobEffectInstance e : p.value().getEffects()) {
            if (e.getEffect().value().isInstantenous()) {
               e.getEffect().value().applyInstantenousEffect(this, this.getOwner(), living, e.getAmplifier(), 1.0);
            } else {
               living.addEffect(new MobEffectInstance(e.getEffect(), e.getDuration() / 8, e.getAmplifier(), e.isAmbient(), e.isVisible()));
            }
         }
      });
      for (MobEffectInstance e : this.potion.contents.customEffects()) {
         living.addEffect(new MobEffectInstance(e));
      }
   }

   @Override
   protected ItemStack getArrowStack() {
      if (this.potion.isEmpty()) {
         return new ItemStack(ItemRegistrySW.bolt.get());
      }
      ItemStack itemstack = new ItemStack(ItemRegistrySW.boltTipped.get());
      this.potion.applyTo(itemstack);
      return itemstack;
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
}
