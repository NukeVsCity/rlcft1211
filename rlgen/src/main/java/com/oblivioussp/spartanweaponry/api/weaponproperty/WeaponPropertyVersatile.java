package com.oblivioussp.spartanweaponry.api.weaponproperty;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** 1.12 WeaponPropertyVersatile (battleaxe: also an axe). */
public class WeaponPropertyVersatile extends WeaponProperty {
   public WeaponPropertyVersatile(String propType, String propModId) {
      super(propType, propModId);
   }

   @Override
   protected void addTooltipDescription(ItemStack stack, List<Component> tooltip) {
      // getToolClasses = [axe]
      String types = com.oblivioussp.spartanweaponry.util.StringHelper.translateString("versatile.axe", "tooltip", this.modId);
      add(tooltip, net.minecraft.ChatFormatting.ITALIC + "   " + com.oblivioussp.spartanweaponry.util.StringHelper.translateFormattedString(this.type + ".desc", "tooltip", this.modId, types));
   }
}
