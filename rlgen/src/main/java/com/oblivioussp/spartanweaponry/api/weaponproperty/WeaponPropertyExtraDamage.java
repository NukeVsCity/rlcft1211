package com.oblivioussp.spartanweaponry.api.weaponproperty;

import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;
import com.oblivioussp.spartanweaponry.util.StringHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

/**
 * 1.12 WeaponPropertyExtraDamage: chest (no chestplate), unarmoured (no armour at all), riding (scaled by the mount speed RLCombat
 * stores), undead (creature attribute UNDEAD = 1.21 #minecraft:undead), backstab (within 30 degrees of the victim's yaw). With
 * damageBonusCheckArmorValue (RLCraft: on) the victim's base armour must also be at most damageBonusMaxArmorValue (2).
 */
public class WeaponPropertyExtraDamage extends WeaponPropertyWithCallback {
   public static final String NBT_RIDING_SPEED = "spartanweaponry_RidingSpeed";

   public WeaponPropertyExtraDamage(String propType, String propModId, float propMagnitude) {
      super(propType, propModId, propMagnitude);
   }

   @Override
   public PropertyQuality getQuality() {
      return this.type.equals("extra_damage_thrown") ? PropertyQuality.NEUTRAL : PropertyQuality.POSITIVE;
   }

   @Override
   protected void addTooltipDescription(ItemStack stack, List<Component> tooltip) {
      if (!ConfigHandler.damageBonusCheckArmorValue || !this.type.equals("extra_damage_chest") && !this.type.equals("extra_damage_unarmoured")) {
         add(tooltip, ChatFormatting.GRAY + "" + ChatFormatting.ITALIC + "  "
            + StringHelper.translateFormattedString(this.type + ".desc", "tooltip", this.modId, Mth.floor((this.magnitude - 1.0F) * 100.0F)));
      } else {
         add(tooltip, ChatFormatting.GRAY + "" + ChatFormatting.ITALIC + "  "
            + StringHelper.translateFormattedString(this.type + ".desc.armor_points", "tooltip", this.modId, Mth.floor((this.magnitude - 1.0F) * 100.0F),
               ConfigHandler.damageBonusMaxArmorValue));
      }
   }

   private static boolean armorOk(LivingEntity victim) {
      return !ConfigHandler.damageBonusCheckArmorValue || victim.getAttribute(Attributes.ARMOR).getBaseValue() <= ConfigHandler.damageBonusMaxArmorValue;
   }

   @Override
   public float modifyDamageDealt(ToolMaterialEx material, float baseDamage, float initialDamage, DamageSource source, LivingEntity attacker, LivingEntity victim) {
      if (attacker == null || victim == null) {
         return baseDamage;
      }
      float bonusDamage = (this.getMagnitude() - 1.0F) * Math.min(baseDamage, initialDamage);
      switch (this.type) {
         case "extra_damage_chest":
            if (victim.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
               return armorOk(victim) ? baseDamage + bonusDamage : baseDamage;
            }
            // 1.12 fall-through into the unarmoured case
         case "extra_damage_unarmoured":
            if (victim.getItemBySlot(EquipmentSlot.HEAD).isEmpty() && victim.getItemBySlot(EquipmentSlot.CHEST).isEmpty()
               && victim.getItemBySlot(EquipmentSlot.LEGS).isEmpty() && victim.getItemBySlot(EquipmentSlot.FEET).isEmpty()) {
               return armorOk(victim) ? baseDamage + bonusDamage : baseDamage;
            }
            return baseDamage;
         case "extra_damage_riding":
            if (!attacker.isPassenger()) {
               return baseDamage;
            }
            if (ConfigHandler.damageBonusRidingCheckSpeed) {
               if (attacker.getPersistentData().contains(NBT_RIDING_SPEED)) {
                  float velocity = attacker.getPersistentData().getFloat(NBT_RIDING_SPEED);
                  attacker.getPersistentData().remove(NBT_RIDING_SPEED);
                  bonusDamage *= Mth.clamp(velocity / ConfigHandler.damageBonusRidingSpeedMax, 0.0F, 1.0F);
               }
            }
            return baseDamage + bonusDamage;
         case "extra_damage_undead":
            return victim.getType().is(EntityTypeTags.UNDEAD) ? baseDamage + bonusDamage : baseDamage;
         case "extra_damage_backstab": {
            Entity immediateEntity = source.getDirectEntity();
            if (immediateEntity == null) {
               return baseDamage;
            }
            float yaw = source.is(DamageTypeTags.IS_PROJECTILE) ? -immediateEntity.getYRot() : immediateEntity.getYRot();
            float difference = victim.getYRot() - yaw;
            difference = posMod(difference + 180.0F, 360.0F) - 180.0F;
            return Math.abs(difference) <= 30.0F ? baseDamage + bonusDamage : baseDamage;
         }
         default:
            return baseDamage;
      }
   }

   private static float posMod(float num, float den) {
      return (num % den + den) % den;
   }
}
