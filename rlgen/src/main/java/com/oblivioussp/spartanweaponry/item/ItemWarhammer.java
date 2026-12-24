package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.WeaponProperties;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;

/** 1.12 ItemWarhammer */
public class ItemWarhammer extends ItemWeaponBase {
   public ItemWarhammer(String unlocName, ToolMaterialEx material) {
      super(unlocName, material, ConfigHandler.damageBaseWarhammer, ConfigHandler.damageMultiplierWarhammer, ConfigHandler.speedWarhammer,
         WeaponProperties.TWO_HANDED_1,
         WeaponProperties.ARMOUR_PIERCING_50);
      this.displayName = "warhammer_custom";
   }

   public ItemWarhammer(String unlocName, String externalModId, ToolMaterialEx material) {
      this(unlocName, material);
      this.modId = externalModId;
   }
}
