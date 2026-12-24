package com.oblivioussp.spartanshields.item;

import com.oblivioussp.spartanshields.util.ConfigHandler;
import com.oblivioussp.spartanshields.util.StringHelper;
import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** 1.12 ItemShieldExtraMaterial: a modded metal shield, repaired with (and crafted from) the ore dictionary ingot; uncraftable tooltip when no item has it. */
public class ItemShieldExtraMaterial extends ItemShieldBasic {
   protected final String matOreDict;
   protected Boolean canBeCrafted = null;

   public ItemShieldExtraMaterial(String unlocName, int maxDamage, int enchantability, String materialOreDictName) {
      super(unlocName, maxDamage, enchantability, null);
      this.matOreDict = materialOreDictName;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flagIn) {
      if (this.canBeCrafted == null && ctx.level() != null) {
         this.canBeCrafted = net.minecraft.core.registries.BuiltInRegistries.ITEM.getTag(ToolMaterialEx.oreTag(this.matOreDict)).map(s -> s.size() > 0).orElse(false);
      }
      if (!ConfigHandler.forceDisableUncraftableTooltips && Boolean.FALSE.equals(this.canBeCrafted)) {
         tooltip.add(Component.literal(ChatFormatting.RED + StringHelper.translateFormattedString("cantCraftMissingMaterial", "tooltip",
            StringHelper.translateString(this.matOreDict, "item"))));
      }
      super.appendHoverText(stack, ctx, tooltip, flagIn);
   }

   @Override
   public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
      return repair.is(ToolMaterialEx.oreTag(this.matOreDict));
   }
}
