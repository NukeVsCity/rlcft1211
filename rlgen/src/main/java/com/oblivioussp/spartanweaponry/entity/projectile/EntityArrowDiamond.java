package com.oblivioussp.spartanweaponry.entity.projectile;

import com.oblivioussp.spartanweaponry.init.EntityRegistrySW;
import com.oblivioussp.spartanweaponry.init.ItemRegistrySW;
import com.oblivioussp.spartanweaponry.item.ItemArrowSW;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** 1.12 EntityArrowDiamond */
public class EntityArrowDiamond extends EntityArrowBase {
   public EntityArrowDiamond(EntityType<? extends EntityArrowDiamond> type, Level worldIn) {
      super(type, worldIn);
   }

   public EntityArrowDiamond(Level worldIn, LivingEntity shooter) {
      super(EntityRegistrySW.ARROW_DIAMOND.get(), worldIn, shooter, ConfigHandler.baseDamageArrowDiamond);
   }

   @Override
   public ArrowType getArrowType() {
      return ArrowType.DIAMOND;
   }

   @Override
   protected ItemArrowSW getNormalArrowItem() {
      return ItemRegistrySW.arrowDiamond.get();
   }

   @Override
   protected ItemArrowSW getTippedArrowItem() {
      return ItemRegistrySW.arrowTippedDiamond.get();
   }
}
