package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.WeaponProperties;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;

/** 1.12 ItemSpear */
public class ItemSpear extends ItemWeaponBase {
   public ItemSpear(String unlocName, ToolMaterialEx material) {
      super(unlocName, material, ConfigHandler.damageBaseSpear, ConfigHandler.damageMultiplierSpear, ConfigHandler.speedSpear,
         WeaponProperties.REACH_1);
      this.displayName = "spear_custom";
   }

   public ItemSpear(String unlocName, String externalModId, ToolMaterialEx material) {
      this(unlocName, material);
      this.modId = externalModId;
   }
}
