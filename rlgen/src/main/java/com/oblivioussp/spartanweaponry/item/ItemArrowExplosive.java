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

/** 1.12 ItemArrowExplosive (damage 0.1) */
public class ItemArrowExplosive extends ItemArrowSW {
   public ItemArrowExplosive(String unlocName) {
      super(unlocName, 0.1F, ConfigHandler.rangeMultiplierArrowExplosive);
   }

   @Override
   public AbstractArrow createArrow(Level worldIn, ItemStack stack, LivingEntity shooter, ItemStack weapon) {
      return new EntityArrowExplosive(worldIn, shooter);
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flagIn) {
      super.appendHoverText(stack, ctx, tooltip, flagIn);
      tooltip.add(Component.literal(ChatFormatting.BLUE + StringHelper.translateString("projectile.impact.explosion", "tooltip", "spartanweaponry")));
   }
}
