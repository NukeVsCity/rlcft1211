package com.oblivioussp.spartanweaponry.entity.projectile;

import com.oblivioussp.spartanweaponry.init.EntityRegistrySW;
import com.oblivioussp.spartanweaponry.init.ItemRegistrySW;
import com.oblivioussp.spartanweaponry.item.ItemArrowSW;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** 1.12 EntityArrowWood */
public class EntityArrowWood extends EntityArrowBase {
   public EntityArrowWood(EntityType<? extends EntityArrowWood> type, Level worldIn) {
      super(type, worldIn);
   }

   public EntityArrowWood(Level worldIn, LivingEntity shooter) {
      super(EntityRegistrySW.ARROW_WOOD.get(), worldIn, shooter, ConfigHandler.baseDamageArrowWood);
   }

   @Override
   public ArrowType getArrowType() {
      return ArrowType.WOOD;
   }

   @Override
   protected ItemArrowSW getNormalArrowItem() {
      return ItemRegistrySW.arrowWood.get();
   }

   @Override
   protected ItemArrowSW getTippedArrowItem() {
      return ItemRegistrySW.arrowTippedWood.get();
   }
}
