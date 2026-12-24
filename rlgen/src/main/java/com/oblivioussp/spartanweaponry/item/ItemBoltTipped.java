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
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;

/** 1.12 ItemBoltTipped */
public class ItemBoltTipped extends ItemBolt {
   public ItemBoltTipped(String unlocName, float baseDamage, float rangeMultiplier, float armPrcFactor) {
      super(unlocName, baseDamage, rangeMultiplier, armPrcFactor);
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flagIn) {
      super.appendHoverText(stack, ctx, tooltip, flagIn);
      PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
      if (contents != null) {
         contents.addPotionTooltip(tooltip::add, 0.125F, ctx.tickRate());
      }
   }

   @Override
   public Component getName(ItemStack stack) {
      return ItemArrowTipped.tippedName(stack, "bolt");
   }
}
