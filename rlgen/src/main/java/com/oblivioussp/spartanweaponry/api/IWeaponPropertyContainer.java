package com.oblivioussp.spartanweaponry.api;

import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponProperty;
import java.util.List;

/** 1.12 IWeaponPropertyContainer (also what RLCombat and Spartan Fire look for). */
public interface IWeaponPropertyContainer {
   boolean hasWeaponProperty(WeaponProperty prop);

   WeaponProperty getFirstWeaponPropertyWithType(String type);

   List<WeaponProperty> getAllWeaponPropertiesWithType(String type);

   List<WeaponProperty> getAllWeaponProperties();

   ToolMaterialEx getMaterialEx();

   float getDirectAttackDamage();
}
