package com.oblivioussp.spartanweaponry.entity.projectile;

import com.oblivioussp.spartanweaponry.init.EntityRegistrySW;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** 1.12 EntityThrownJavelin (only its renderer differs) */
public class EntityThrownJavelin extends EntityThrownWeapon {
   public EntityThrownJavelin(EntityType<? extends EntityThrownJavelin> type, Level world) {
      super(type, world);
   }

   public EntityThrownJavelin(Level world, LivingEntity shooter) {
      super(EntityRegistrySW.JAVELIN_THROWN.get(), world, shooter);
   }
}
