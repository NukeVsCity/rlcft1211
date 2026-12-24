package com.chaosbuffalo.spartanfire.integrations;

import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponPropertyWithCallback;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** 1.12 MyrmexPoisonSwordProperty: poison III for 10 s on hit. */
public class MyrmexPoisonSwordProperty extends WeaponPropertyWithCallback {
   public MyrmexPoisonSwordProperty(String propType, String propModId) {
      super(propType, propModId);
   }

   @Override
   public void onHitEntity(ToolMaterialEx material, ItemStack stack, LivingEntity target, LivingEntity attacker, Entity projectile) {
      target.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 2));
   }
}
