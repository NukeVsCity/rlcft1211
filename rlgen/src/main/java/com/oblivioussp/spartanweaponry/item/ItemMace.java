package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.WeaponProperties;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;

/** 1.12 ItemMace */
public class ItemMace extends ItemWeaponBase {
   public ItemMace(String unlocName, ToolMaterialEx material) {
      super(unlocName, material, ConfigHandler.damageBaseMace, ConfigHandler.damageMultiplierMace, ConfigHandler.speedMace,
         WeaponProperties.EXTRA_DAMAGE_50P_UNDEAD);
      this.displayName = "mace_custom";
   }

   public ItemMace(String unlocName, String externalModId, ToolMaterialEx material) {
      this(unlocName, material);
      this.modId = externalModId;
   }
}
