package com.oblivioussp.spartanshields.item;

import com.oblivioussp.spartanshields.util.StringHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

/** 1.12 ItemShieldBase (an ItemShield): translation key item.spartanshields:<name>.name, Knockback allowed at the enchanting table. */
public abstract class ItemShieldBase extends ShieldItem {
   protected final String regName;

   public ItemShieldBase(String unlocName, Item.Properties props) {
      super(props);
      this.regName = unlocName;
   }

   @Override
   public String getDescriptionId() {
      return "item.spartanshields:" + this.regName + ".name";
   }

   @Override
   public String getDescriptionId(ItemStack stack) {
      return this.getDescriptionId();
   }

   @Override
   public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
      return false;
   }

   @Override
   public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
      return enchantment.is(Enchantments.KNOCKBACK) || super.supportsEnchantment(stack, enchantment);
   }

   @Override
   public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
      return enchantment.is(Enchantments.KNOCKBACK) || super.isPrimaryItemFor(stack, enchantment);
   }

   public void addEffectsTooltip(ItemStack stack, List<Component> tooltip) {
   }

   public void addShieldBashTooltip(ItemStack stack, List<Component> tooltip) {
      tooltip.add(Component.literal(ChatFormatting.BLUE + StringHelper.translateFormattedString("shieldBash", "tooltip",
         com.oblivioussp.spartanshields.ModSpartanShields.proxy.attackKeyName())));
   }
}
