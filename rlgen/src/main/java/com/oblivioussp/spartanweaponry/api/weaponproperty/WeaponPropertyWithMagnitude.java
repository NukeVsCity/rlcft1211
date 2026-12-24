package com.oblivioussp.spartanweaponry.api.weaponproperty;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** 1.12 WeaponPropertyWithMagnitude */
public class WeaponPropertyWithMagnitude extends WeaponProperty {
   public WeaponPropertyWithMagnitude(String propType, String propModId, float propMagnitude) {
      super(propType, propModId, propMagnitude);
   }

   public WeaponPropertyWithMagnitude(String propType, String propModId, int propLevel, float propMagnitude) {
      super(propType, propModId, propLevel, propMagnitude);
   }

   @Override
   protected void addTooltipDescription(ItemStack stack, List<Component> tooltip) {
      add(tooltip, net.minecraft.ChatFormatting.ITALIC + "  " + com.oblivioussp.spartanweaponry.util.StringHelper.translateFormattedString(this.type + ".desc", "tooltip", this.modId, this.magnitude));
   }
}
