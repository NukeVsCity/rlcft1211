package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.entity.projectile.*;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;
import com.oblivioussp.spartanweaponry.util.StringHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** 1.12 ItemBoltDiamondTipped */
public class ItemBoltDiamondTipped extends ItemBoltTipped {
   public ItemBoltDiamondTipped(String unlocName) {
      super(unlocName, ConfigHandler.boltDiamondBaseDamage, ConfigHandler.boltDiamondRangeMultiplier, ConfigHandler.boltDiamondArmorPiercingFactor);
   }

   @Override
   public EntityBolt createBolt(Level worldIn, ItemStack stack, LivingEntity shooter) {
      EntityBoltTipped bolt = new EntityBoltDiamond(worldIn, shooter);
      bolt.setDamage(this.baseDamage);
      bolt.setPotionEffect(stack);
      return bolt;
   }

   @Override
   public Component getName(ItemStack stack) {
      return ItemArrowTipped.tippedName(stack, "bolt_diamond");
   }
}
