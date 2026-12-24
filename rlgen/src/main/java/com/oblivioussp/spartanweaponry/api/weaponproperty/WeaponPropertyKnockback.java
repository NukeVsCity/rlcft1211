package com.oblivioussp.spartanweaponry.api.weaponproperty;

import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** 1.12 WeaponPropertyKnockback: an extra knockBack(1 + knockback enchantment (+1 sprinting)) on every hit. */
public class WeaponPropertyKnockback extends WeaponPropertyWithCallback {
   public WeaponPropertyKnockback(String propType, String propModId) {
      super(propType, propModId);
   }

   @Override
   public void onHitEntity(ToolMaterialEx material, ItemStack stack, LivingEntity target, LivingEntity attacker, Entity projectile) {
      // EnchantmentHelper.getKnockbackModifier(attacker) = knockback level of the held item
      float knockbackStrength = (float)(1 + com.oblivioussp.spartanweaponry.util.EnchHelper.level(attacker.getMainHandItem(), net.minecraft.world.item.enchantment.Enchantments.KNOCKBACK));
      if (attacker.isSprinting()) {
         knockbackStrength++;
      }
      Vec3 m = target.getDeltaMovement();
      target.knockback(knockbackStrength * 1.0F, Mth.sin(attacker.getYRot() * (float)(Math.PI / 180.0)), -Mth.cos(attacker.getYRot() * (float)(Math.PI / 180.0)));
      if (target instanceof ServerPlayer sp && target.hurtMarked) {
         sp.connection.send(new ClientboundSetEntityMotionPacket(target));
         target.hurtMarked = false;
         target.setDeltaMovement(m);
      }
   }
}
