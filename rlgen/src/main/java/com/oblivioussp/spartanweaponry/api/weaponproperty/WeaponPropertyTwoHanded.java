package com.oblivioussp.spartanweaponry.api.weaponproperty;

import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 1.12 WeaponPropertyTwoHanded: with something in both hands, mining fatigue (III for level 1, IV for level 2) and damage * (1 -
 * magnitude).
 */
public class WeaponPropertyTwoHanded extends WeaponPropertyWithCallback {
   public WeaponPropertyTwoHanded(String propType, String propModId, int propLevel, float propMagnitude) {
      super(propType, propModId, propLevel, propMagnitude);
   }

   @Override
   public PropertyQuality getQuality() {
      return PropertyQuality.NEGATIVE;
   }

   @Override
   protected void addTooltipDescription(ItemStack stack, List<Component> tooltip) {
      add(tooltip, net.minecraft.ChatFormatting.ITALIC + "  " + com.oblivioussp.spartanweaponry.util.StringHelper.translateFormattedString(this.type + ".desc", "tooltip", this.modId, this.magnitude * 100.0F));
   }

   @Override
   public void onItemUpdate(ToolMaterialEx material, ItemStack stack, Level world, LivingEntity entity, int itemSlot, boolean isSelected) {
      ItemStack mainHand = entity.getMainHandItem();
      ItemStack offHand = entity.getOffhandItem();
      MobEffectInstance mfEffect = entity.getEffect(MobEffects.DIG_SLOWDOWN);
      // ItemStack.areItemsEqualIgnoreDurability
      if ((ItemStack.isSameItem(stack, mainHand) || ItemStack.isSameItem(stack, offHand)) && !mainHand.isEmpty() && !offHand.isEmpty()) {
         int mfLevel = this.level == 2 ? 3 : 2;
         if (mfEffect == null || mfEffect.getDuration() <= 1) {
            entity.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 20, mfLevel, false, false));
         }
      } else if (mfEffect != null && mfEffect.getDuration() <= 0) {
         entity.removeEffect(MobEffects.DIG_SLOWDOWN);
      }
   }

   @Override
   public float modifyDamageDealt(ToolMaterialEx material, float baseDamage, DamageSource source, LivingEntity attacker, LivingEntity victim) {
      if (!attacker.getMainHandItem().isEmpty() && !attacker.getOffhandItem().isEmpty()) {
         return baseDamage * (1.0F - this.magnitude);
      }
      return baseDamage;
   }
}
