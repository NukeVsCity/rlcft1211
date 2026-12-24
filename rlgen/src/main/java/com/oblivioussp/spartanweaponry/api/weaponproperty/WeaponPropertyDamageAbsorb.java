package com.oblivioussp.spartanweaponry.api.weaponproperty;

import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** 1.12 WeaponPropertyDamageAbsorb: the held weapon takes floor(damage * magnitude) durability and the victim that much less damage. */
public class WeaponPropertyDamageAbsorb extends WeaponPropertyWithCallback {
   public WeaponPropertyDamageAbsorb(String propType, String propModId, float propMagnitude) {
      super(propType, propModId, propMagnitude);
   }

   @Override
   protected void addTooltipDescription(ItemStack stack, List<Component> tooltip) {
      add(tooltip, net.minecraft.ChatFormatting.ITALIC + "  " + com.oblivioussp.spartanweaponry.util.StringHelper.translateFormattedString(this.type + ".desc", "tooltip", this.modId, this.magnitude * 100.0F));
   }

   @Override
   public float modifyDamageTaken(ToolMaterialEx material, float baseDamage, DamageSource source, LivingEntity attacker, LivingEntity victim) {
      ItemStack heldItemVictim = victim.getMainHandItem();
      if (!heldItemVictim.isEmpty()) {
         heldItemVictim.hurtAndBreak(Mth.floor(baseDamage * this.magnitude), victim, EquipmentSlot.MAINHAND);
         return baseDamage * (1.0F - this.magnitude);
      }
      return baseDamage;
   }
}
