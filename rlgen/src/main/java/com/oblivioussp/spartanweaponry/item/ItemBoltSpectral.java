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

/** 1.12 ItemBoltSpectral */
public class ItemBoltSpectral extends ItemBolt {
   public ItemBoltSpectral(String unlocName, float baseDamage, float rangeMultiplier, float armPrcFactor) {
      super(unlocName, baseDamage, rangeMultiplier, armPrcFactor);
   }

   @Override
   public EntityBolt createBolt(Level worldIn, ItemStack stack, LivingEntity shooter) {
      EntityBoltSpectral bolt = new EntityBoltSpectral(worldIn, shooter);
      bolt.setDamage(this.baseDamage);
      return bolt;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flagIn) {
      super.appendHoverText(stack, ctx, tooltip, flagIn);
      tooltip.add(Component.literal(ChatFormatting.BLUE + StringHelper.translateString("projectile.impact.glowing", "tooltip", "spartanweaponry")));
   }
}
