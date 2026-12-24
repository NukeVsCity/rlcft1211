package com.oblivioussp.spartanweaponry.api.weaponproperty;

import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 1.12 IPropertyCallback */
public interface IPropertyCallback {
   default float modifyDamageDealt(ToolMaterialEx material, float baseDamage, DamageSource source, LivingEntity attacker, LivingEntity victim) {
      return baseDamage;
   }

   default float modifyDamageDealt(ToolMaterialEx material, float baseDamage, float initialDamage, DamageSource source, LivingEntity attacker, LivingEntity victim) {
      return this.modifyDamageDealt(material, baseDamage, source, attacker, victim);
   }

   default float modifyDamageTaken(ToolMaterialEx material, float baseDamage, DamageSource source, LivingEntity attacker, LivingEntity victim) {
      return baseDamage;
   }

   default void onItemUpdate(ToolMaterialEx material, ItemStack stack, Level world, LivingEntity entity, int itemSlot, boolean isSelected) {
   }

   default void onHitEntity(ToolMaterialEx material, ItemStack stack, LivingEntity target, LivingEntity attacker, Entity projectile) {
   }

   default void onCreateItem(ToolMaterialEx material, ItemStack stack) {
   }
}
