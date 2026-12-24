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

/** 1.12 ItemArrowTippedDiamond */
public class ItemArrowTippedDiamond extends ItemArrowTipped {
   public ItemArrowTippedDiamond(String unlocName, String baseName) {
      super(unlocName, baseName, ConfigHandler.baseDamageArrowDiamond, ConfigHandler.rangeMultiplierArrowDiamond);
   }

   @Override
   public AbstractArrow createArrow(Level worldIn, ItemStack stack, LivingEntity shooter, ItemStack weapon) {
      EntityArrowDiamond entity = new EntityArrowDiamond(worldIn, shooter);
      entity.setPotionEffect(stack);
      return entity;
   }
}
