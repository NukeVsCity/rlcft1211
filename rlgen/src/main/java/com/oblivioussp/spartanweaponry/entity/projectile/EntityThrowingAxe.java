package com.oblivioussp.spartanweaponry.entity.projectile;

import com.oblivioussp.spartanweaponry.init.EntityRegistrySW;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** 1.12 EntityThrowingAxe (only its renderer differs) */
public class EntityThrowingAxe extends EntityThrownWeapon {
   public EntityThrowingAxe(EntityType<? extends EntityThrowingAxe> type, Level world) {
      super(type, world);
   }

   public EntityThrowingAxe(Level world, LivingEntity shooter) {
      super(EntityRegistrySW.THROWING_AXE.get(), world, shooter);
   }
}
