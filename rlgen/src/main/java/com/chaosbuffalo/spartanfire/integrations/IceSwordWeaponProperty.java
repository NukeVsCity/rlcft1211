package com.chaosbuffalo.spartanfire.integrations;

import com.github.alexthe666.iceandfire.entity.EntityFireDragon;
import com.github.alexthe666.iceandfire.entity.FrozenEntityProperties;
import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponPropertyWithCallback;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** 1.12 IceSwordWeaponProperty: +13.5 drown damage to fire dragons, frozen for 200 ticks, slowness III and mining fatigue III (5 s), knockback. */
public class IceSwordWeaponProperty extends WeaponPropertyWithCallback {
   public IceSwordWeaponProperty(String propType, String propModId) {
      super(propType, propModId);
   }

   @Override
   public void onHitEntity(ToolMaterialEx material, ItemStack stack, LivingEntity target, LivingEntity attacker, Entity projectile) {
      if (target instanceof EntityFireDragon) {
         target.hurt(target.damageSources().drown(), 13.5F);
      }
      FrozenEntityProperties frozenProps = FrozenEntityProperties.get(target);
      if (frozenProps != null) {
         frozenProps.setFrozenFor(200);
      }
      target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
      target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 100, 2));
      target.knockback(1.0F, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
   }
}
