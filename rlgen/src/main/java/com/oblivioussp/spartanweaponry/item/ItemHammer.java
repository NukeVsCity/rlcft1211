package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.WeaponProperties;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;

/** 1.12 ItemHammer */
public class ItemHammer extends ItemWeaponBase {
   public ItemHammer(String unlocName, ToolMaterialEx material) {
      super(unlocName, material, ConfigHandler.damageBaseHammer, ConfigHandler.damageMultiplierHammer, ConfigHandler.speedHammer,
         WeaponProperties.KNOCKBACK,
         WeaponProperties.NAUSEA);
      this.displayName = "hammer_custom";
   }

   public ItemHammer(String unlocName, String externalModId, ToolMaterialEx material) {
      this(unlocName, material);
      this.modId = externalModId;
   }
}
