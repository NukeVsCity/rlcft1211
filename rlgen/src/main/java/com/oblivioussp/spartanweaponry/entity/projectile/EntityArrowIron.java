package com.oblivioussp.spartanweaponry.entity.projectile;

import com.oblivioussp.spartanweaponry.init.EntityRegistrySW;
import com.oblivioussp.spartanweaponry.init.ItemRegistrySW;
import com.oblivioussp.spartanweaponry.item.ItemArrowSW;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** 1.12 EntityArrowIron */
public class EntityArrowIron extends EntityArrowBase {
   public EntityArrowIron(EntityType<? extends EntityArrowIron> type, Level worldIn) {
      super(type, worldIn);
   }

   public EntityArrowIron(Level worldIn, LivingEntity shooter) {
      super(EntityRegistrySW.ARROW_IRON.get(), worldIn, shooter, ConfigHandler.baseDamageArrowIron);
   }

   @Override
   public ArrowType getArrowType() {
      return ArrowType.IRON;
   }

   @Override
   protected ItemArrowSW getNormalArrowItem() {
      return ItemRegistrySW.arrowIron.get();
   }

   @Override
   protected ItemArrowSW getTippedArrowItem() {
      return ItemRegistrySW.arrowTippedIron.get();
   }
}
