package com.oblivioussp.spartanweaponry.entity.projectile;

import com.oblivioussp.spartanweaponry.init.EntityRegistrySW;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** 1.12 EntityThrowingKnife (only its renderer differs) */
public class EntityThrowingKnife extends EntityThrownWeapon {
   public EntityThrowingKnife(EntityType<? extends EntityThrowingKnife> type, Level world) {
      super(type, world);
   }

   public EntityThrowingKnife(Level world, LivingEntity shooter) {
      super(EntityRegistrySW.THROWING_KNIFE.get(), world, shooter);
   }
}
