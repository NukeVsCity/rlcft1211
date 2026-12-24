package com.oblivioussp.spartanweaponry.entity.projectile;

import com.oblivioussp.spartanweaponry.init.ItemRegistrySW;
import com.oblivioussp.spartanweaponry.item.ItemBolt;
import com.oblivioussp.spartanweaponry.util.DamageSourcesSW;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * 1.12 EntityBolt: crossbow bolt, armour piercing "arrow" damage (factor of the bolt item), no crit bonus, range multiplier on every
 * shoot (shoot(Entity, ...) applies it twice, as in 1.12).
 */
public abstract class EntityBolt extends EntityArrow112 {
   protected EntityBolt(EntityType<? extends EntityBolt> type, Level worldIn) {
      super(type, worldIn);
   }

   protected EntityBolt(EntityType<? extends EntityBolt> type, Level worldIn, LivingEntity shooter) {
      super(type, worldIn, shooter);
   }

   public BoltType getBoltType() {
      return BoltType.STANDARD;
   }

   @Override
   public void shoot(Entity shooter, float pitch, float yaw, float p, float velocity, float inaccuracy) {
      super.shoot(shooter, pitch, yaw, p, velocity * this.getRangeMultiplier(), inaccuracy);
   }

   @Override
   public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
      super.shoot(x, y, z, velocity * this.getRangeMultiplier(), inaccuracy);
   }

   @Override
   protected DamageSource arrowDamageSource() {
      Entity owner = this.getOwner();
      return DamageSourcesSW.indirectArmorPiercing(this, owner == null ? this : owner, this.getArmorPiercingFactor());
   }

   @Override
   protected void onHit(HitResult result) {
      if (result instanceof EntityHitResult ehr) {
         Entity entity = ehr.getEntity();
         float f = Mth.sqrt((float)(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ));
         int i = Mth.ceil((double)f * this.getDamage());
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
      } else {
         super.onHit(result);
      }
   }

   @Override
   protected ItemStack getArrowStack() {
      return new ItemStack(ItemRegistrySW.bolt.get());
   }

   protected ItemBolt getBoltItem() {
      return ItemRegistrySW.bolt.get();
   }

   public float getRangeMultiplier() {
      return this.getBoltItem().getRangeMultiplier();
   }

   public float getArmorPiercingFactor() {
      return this.getBoltItem().getArmorPiercingFactor();
   }

   public enum BoltType {
      STANDARD,
      DIAMOND,
      SPECTRAL
   }
}
