package com.chaosbuffalo.spartanfire.integrations;

import com.github.alexthe666.iceandfire.entity.EntityIceDragon;
import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponPropertyWithCallback;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** 1.12 FireSwordWeaponProperty: +13.5 in-fire damage to ice dragons, sets the target on fire (5 s), knocks it back. */
public class FireSwordWeaponProperty extends WeaponPropertyWithCallback {
   public FireSwordWeaponProperty(String propType, String propModId) {
      super(propType, propModId);
   }

   @Override
   public void onHitEntity(ToolMaterialEx material, ItemStack stack, LivingEntity target, LivingEntity attacker, Entity projectile) {
      if (target instanceof EntityIceDragon) {
         target.hurt(target.damageSources().inFire(), 13.5F);
      }
      target.igniteForSeconds(5.0F);
      target.knockback(1.0F, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
   }
}
