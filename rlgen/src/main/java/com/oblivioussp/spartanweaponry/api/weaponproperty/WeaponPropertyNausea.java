package com.oblivioussp.spartanweaponry.api.weaponproperty;

import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** 1.12 WeaponPropertyNausea: nausea II for magnitude seconds on targets without a helmet. */
public class WeaponPropertyNausea extends WeaponPropertyWithCallback {
   public WeaponPropertyNausea(String propType, String propModId, float propMagnitude) {
      super(propType, propModId, 0, propMagnitude);
   }

   @Override
   protected void addTooltipDescription(ItemStack stack, List<Component> tooltip) {
      add(tooltip, net.minecraft.ChatFormatting.ITALIC + "  " + com.oblivioussp.spartanweaponry.util.StringHelper.translateFormattedString(this.type + ".desc", "tooltip", this.modId, this.magnitude));
   }

   @Override
   public void onHitEntity(ToolMaterialEx material, ItemStack stack, LivingEntity target, LivingEntity attacker, Entity projectile) {
      if (target.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
         target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, (int)(this.getMagnitude() * 20.0F), 1));
      }
   }
}
