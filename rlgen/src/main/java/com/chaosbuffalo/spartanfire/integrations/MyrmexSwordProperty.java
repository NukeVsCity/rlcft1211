package com.chaosbuffalo.spartanfire.integrations;

import com.github.alexthe666.iceandfire.entity.EntityDeathWorm;
import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponPropertyWithCallback;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** 1.12 MyrmexSwordProperty: +4 damage against everything that is not an arthropod, and against death worms. */
public class MyrmexSwordProperty extends WeaponPropertyWithCallback {
   public MyrmexSwordProperty(String propType, String propModId) {
      super(propType, propModId);
   }

   @Override
   public float modifyDamageDealt(ToolMaterialEx material, float baseDamage, float initialDamage, DamageSource source, LivingEntity attacker, LivingEntity victim) {
      if (!victim.getType().is(EntityTypeTags.ARTHROPOD)) {
         return baseDamage + 4.0F;
      }
      return victim instanceof EntityDeathWorm ? baseDamage + 4.0F : baseDamage;
   }
}
