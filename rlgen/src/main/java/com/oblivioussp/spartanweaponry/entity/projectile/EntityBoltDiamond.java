package com.oblivioussp.spartanweaponry.entity.projectile;

import com.oblivioussp.spartanweaponry.init.EntityRegistrySW;
import com.oblivioussp.spartanweaponry.init.ItemRegistrySW;
import com.oblivioussp.spartanweaponry.item.ItemBolt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 1.12 EntityBoltDiamond */
public class EntityBoltDiamond extends EntityBoltTipped {
   public EntityBoltDiamond(EntityType<? extends EntityBoltDiamond> type, Level worldIn) {
      super(type, worldIn);
   }

   public EntityBoltDiamond(Level worldIn, LivingEntity shooter) {
      super(EntityRegistrySW.BOLT_DIAMOND.get(), worldIn, shooter);
   }

   @Override
   protected ItemStack getArrowStack() {
      if (this.potion.isEmpty()) {
         return new ItemStack(ItemRegistrySW.boltDiamond.get());
      }
      ItemStack itemstack = new ItemStack(ItemRegistrySW.boltTippedDiamond.get());
      this.potion.applyTo(itemstack);
      return itemstack;
   }

   @Override
   public BoltType getBoltType() {
      return BoltType.DIAMOND;
   }

   @Override
   protected ItemBolt getBoltItem() {
      return ItemRegistrySW.boltDiamond.get();
   }
}
