package net.silentchaos512.scalinghealth.utils;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.silentchaos512.scalinghealth.ScalingHealth;
import net.silentchaos512.scalinghealth.config.Config;

/**
 * 1.12 ModifierHandler. The 1.12 modifier UUIDs (c0bef565-..., d3560b15-...) become ids; the modifier holds the difference to the
 * attribute's base value, like 1.12.
 */
public class ModifierHandler {
   public static final ResourceLocation MODIFIER_ID_HEALTH = ResourceLocation.fromNamespaceAndPath(ScalingHealth.MOD_ID_LOWER, "health_modifier");
   public static final ResourceLocation MODIFIER_ID_DAMAGE = ResourceLocation.fromNamespaceAndPath(ScalingHealth.MOD_ID_LOWER, "damage_modifier");

   /** 1.12 AttributeModifier operation numbers. */
   public static AttributeModifier.Operation op(int op) {
      return switch (op) {
         case 1 -> AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
         case 2 -> AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
         default -> AttributeModifier.Operation.ADD_VALUE;
      };
   }

   private static void setModifier(AttributeInstance attr, ResourceLocation id, double amount, int op) {
      if (attr != null) {
         double normalValue = attr.getBaseValue();
         double difference = amount - normalValue;
         AttributeModifier newMod = new AttributeModifier(id, difference, op(op));
         if (attr.getModifier(id) != null) {
            attr.removeModifier(id);
         }
         attr.addPermanentModifier(newMod);
      }
   }

   public static void setMaxHealth(LivingEntity entity, double amount, int op) {
      if (amount <= 0.0) {
         ScalingHealth.LOGGER.warn("ModifierHandler.setMaxHealth: amount <= 0!");
      } else if (entity instanceof Player && !Config.Player.Health.allowModify) {
         ScalingHealth.LOGGER.info(String.format(
            "Would have set player %s's health to %.1f, but modified player health has been disabled in the config!", entity.getName().getString(), amount));
      } else {
         float originalHealth = entity.getHealth();
         AttributeInstance attr = entity.getAttribute(Attributes.MAX_HEALTH);
         if (attr != null) {
            setModifier(attr, MODIFIER_ID_HEALTH, amount, op);
            entity.setHealth(originalHealth);
         }
      }
   }

   public static void addAttackDamage(LivingEntity entity, double amount, int op) {
      AttributeInstance attr = entity.getAttribute(Attributes.ATTACK_DAMAGE);
      if (attr != null) {
         amount += attr.getBaseValue();
         setModifier(attr, MODIFIER_ID_DAMAGE, amount, op);
      }
   }

   public static double getHealthModifier(LivingEntity entity) {
      return get(entity, Attributes.MAX_HEALTH, MODIFIER_ID_HEALTH);
   }

   public static double getDamageModifier(LivingEntity entity) {
      return get(entity, Attributes.ATTACK_DAMAGE, MODIFIER_ID_DAMAGE);
   }

   private static double get(LivingEntity entity, Holder<Attribute> attribute, ResourceLocation id) {
      AttributeInstance attr = entity.getAttribute(attribute);
      if (attr == null) {
         return 0.0;
      }
      AttributeModifier mod = attr.getModifier(id);
      return mod != null ? mod.amount() : 0.0;
   }

   /** SilentLib AttributeHelper.apply: replace only when amount or operation changed. */
   public static void apply(LivingEntity entity, Holder<Attribute> attribute, ResourceLocation id, double amount, int op) {
      AttributeInstance instance = entity.getAttribute(attribute);
      if (instance != null) {
         AttributeModifier currentMod = instance.getModifier(id);
         AttributeModifier newMod = new AttributeModifier(id, amount, op(op));
         if (currentMod == null) {
            instance.addPermanentModifier(newMod);
         } else if (currentMod.amount() != amount || currentMod.operation() != op(op)) {
            instance.removeModifier(id);
            instance.addPermanentModifier(newMod);
         }
      }
   }

   /** SilentLib AttributeHelper.remove */
   public static void remove(LivingEntity entity, Holder<Attribute> attribute, ResourceLocation id) {
      AttributeInstance instance = entity.getAttribute(attribute);
      if (instance != null) {
         instance.removeModifier(id);
      }
   }
}
