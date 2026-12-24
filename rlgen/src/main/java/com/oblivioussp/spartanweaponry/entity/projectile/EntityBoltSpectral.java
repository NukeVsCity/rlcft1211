package com.oblivioussp.spartanweaponry.entity.projectile;

import com.oblivioussp.spartanweaponry.init.EntityRegistrySW;
import com.oblivioussp.spartanweaponry.init.ItemRegistrySW;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 1.12 EntityBoltSpectral: glowing for 200 ticks (entity "spartanweaponry:bolt_specral", the 1.12 typo). */
public class EntityBoltSpectral extends EntityBolt {
   protected int durationTicks = 200;

   public EntityBoltSpectral(EntityType<? extends EntityBoltSpectral> type, Level worldIn) {
      super(type, worldIn);
   }

   public EntityBoltSpectral(Level worldIn, LivingEntity shooter) {
      super(EntityRegistrySW.BOLT_SPECTRAL.get(), worldIn, shooter);
   }

   @Override
   public BoltType getBoltType() {
      return BoltType.SPECTRAL;
   }

   @Override
   protected ItemStack getArrowStack() {
      return new ItemStack(ItemRegistrySW.boltSpectral.get());
   }

   @Override
   public void tick() {
      super.tick();
      if (this.level().isClientSide && !this.inGround) {
         this.level().addParticle(ParticleTypes.INSTANT_EFFECT, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
      }
   }

   @Override
   protected void arrowHit(LivingEntity living) {
      super.arrowHit(living);
      living.addEffect(new MobEffectInstance(MobEffects.GLOWING, this.durationTicks));
   }
}
