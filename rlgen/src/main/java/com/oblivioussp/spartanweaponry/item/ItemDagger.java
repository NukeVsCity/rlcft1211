package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.WeaponProperties;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;

/** 1.12 ItemDagger */
public class ItemDagger extends ItemWeaponBase {
   public ItemDagger(String unlocName, ToolMaterialEx material) {
      super(unlocName, material, ConfigHandler.damageBaseDagger, ConfigHandler.damageMultiplierDagger, ConfigHandler.speedDagger,
         WeaponProperties.THROWABLE,
         WeaponProperties.EXTRA_DAMAGE_BACKSTAB);
      this.displayName = "dagger_custom";
   }

   public ItemDagger(String unlocName, String externalModId, ToolMaterialEx material) {
      this(unlocName, material);
      this.modId = externalModId;
   }
}
