package com.oblivioussp.spartanweaponry.api.weaponproperty;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** 1.12 WeaponPropertySweepDamage (level 1: vanilla sweep, 2: 50%, 3: 100% of the direct damage) */
public class WeaponPropertySweepDamage extends WeaponPropertyWithMagnitude {
   public WeaponPropertySweepDamage(String propType, String propModId, int propLevel, float propMagnitude) {
      super(propType, propModId, propLevel, propMagnitude);
   }

   @Override
   protected void addTooltipDescription(ItemStack stack, List<Component> tooltip) {
      if (this.level == 1) {
         add(tooltip, net.minecraft.ChatFormatting.ITALIC + "  " + com.oblivioussp.spartanweaponry.util.StringHelper.translateFormattedString(this.type + ".desc.normal", "tooltip", this.modId, this.magnitude));
      } else {
         super.addTooltipDescription(stack, tooltip);
      }
   }
}
