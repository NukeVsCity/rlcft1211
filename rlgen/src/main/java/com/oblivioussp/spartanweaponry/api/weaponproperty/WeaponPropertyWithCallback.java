package com.oblivioussp.spartanweaponry.api.weaponproperty;

/** 1.12 WeaponPropertyWithCallback */
public class WeaponPropertyWithCallback extends WeaponProperty implements IPropertyCallback {
   public WeaponPropertyWithCallback(String propType, String propModId, int propLevel, float propMagnitude) {
      super(propType, propModId, propLevel, propMagnitude);
   }

   public WeaponPropertyWithCallback(String propType, String propModId, int propLevel) {
      super(propType, propModId, propLevel);
   }

   public WeaponPropertyWithCallback(String propType, String propModId, float propMagnitude) {
      super(propType, propModId, propMagnitude);
   }

   public WeaponPropertyWithCallback(String propType, String propModId) {
      super(propType, propModId);
   }

   @Override
   public IPropertyCallback getCallback() {
      return this;
   }
}
