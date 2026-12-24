package com.oblivioussp.spartanshields.item;

import com.oblivioussp.spartanshields.util.StringHelper;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BannerPattern;

/**
 * 1.12 ItemShieldBasic: durability from the config, enchantability of the 1.12 tool material, repaired with the tool material's repair
 * stack (1.12 ToolMaterial.getRepairItemStack: oak planks, cobblestone, iron ingot, gold ingot, diamond).
 */
public class ItemShieldBasic extends ItemShieldBase {
   protected final int enchantability;
   protected final Item repairItem;

   public ItemShieldBasic(String unlocName, int maxDamage, int enchantability, Item repairItem) {
      this(unlocName, maxDamage, enchantability, repairItem, null);
   }

   public ItemShieldBasic(String unlocName, int maxDamage, int enchantability, Item repairItem, net.minecraft.world.item.component.ItemAttributeModifiers attributes) {
      super(unlocName, attributes == null ? new Item.Properties().durability(maxDamage).component(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY)
         : new Item.Properties().durability(maxDamage).component(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY).attributes(attributes));
      this.enchantability = enchantability;
      this.repairItem = repairItem;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flagIn) {
      tooltip.add(Component.literal(StringHelper.translateFormattedString("protection", "tooltip", stack.getMaxDamage())));
      BannerPatternLayers layers = stack.get(DataComponents.BANNER_PATTERNS);
      DyeColor base = stack.get(DataComponents.BASE_COLOR);
      if (layers != null && base != null) {
         tooltip.add(Component.empty());
         tooltip.add(Component.literal(StringHelper.translateString("hasPatterns", "tooltip")));
         tooltip.add(Component.translatable("color.minecraft." + base.getName()));
         for (BannerPatternLayers.Layer l : layers.layers()) {
            tooltip.add(l.description().withStyle(net.minecraft.ChatFormatting.GRAY));
         }
      }
      this.addEffectsTooltip(stack, tooltip);
      tooltip.add(Component.empty());
      this.addShieldBashTooltip(stack, tooltip);
   }

   @Override
   public int getEnchantmentValue() {
      return this.enchantability;
   }

   @Override
   public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
      return this.repairItem != null && repair.is(this.repairItem);
   }
}
