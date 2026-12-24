package c4.champions.common.rank;

import c4.champions.Champions;
import c4.champions.common.config.ConfigHandler;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** 1.12 Rank (a tier of champions/ranks.json) */
public class Rank {
   private final int tier;
   private final int color;
   private final int affixes;
   private final int growthFactor;
   private final float chance;
   private final String[] potions;

   public Rank() {
      this(0, 0, 0, 0.0F, 0, new String[0]);
   }

   public Rank(int tier, int affixes, int growthFactor, float chance, int color, String[] potions) {
      this.tier = tier;
      this.affixes = affixes;
      this.growthFactor = growthFactor;
      this.chance = chance;
      this.color = color;
      this.potions = potions;
   }

   public int getTier() {
      return this.tier;
   }

   public int getColor() {
      String[] colors = ConfigHandler.client.colors;
      if (colors.length >= this.tier && this.tier > 0) {
         String s = colors[this.tier - 1];
         try {
            return Integer.parseInt(s);
         } catch (NumberFormatException e) {
            Champions.logger.error("Non-integer in color config! " + s);
            return this.color;
         }
      }
      return this.color;
   }

   public int getAffixes() {
      return this.affixes;
   }

   public int getGrowthFactor() {
      return this.growthFactor;
   }

   public float getChance() {
      return this.chance;
   }

   public String[] getPotions() {
      return this.potions == null ? new String[0] : this.potions;
   }

   public void applyGrowth(LivingEntity entityLivingBase) {
      this.applyGrowth(entityLivingBase, Attributes.MAX_HEALTH, ConfigHandler.growth.health, 2);
      entityLivingBase.setHealth(entityLivingBase.getMaxHealth());
      this.applyGrowth(entityLivingBase, Attributes.ATTACK_DAMAGE, ConfigHandler.growth.attackDamage, 2);
      this.applyGrowth(entityLivingBase, Attributes.ARMOR, ConfigHandler.growth.armor, 0);
      this.applyGrowth(entityLivingBase, Attributes.ARMOR_TOUGHNESS, ConfigHandler.growth.armorToughness, 0);
      this.applyGrowth(entityLivingBase, Attributes.KNOCKBACK_RESISTANCE, ConfigHandler.growth.knockbackResist, 0);
   }

   private void applyGrowth(LivingEntity entityLivingBase, Holder<Attribute> attribute, double amount, int operation) {
      AttributeInstance att = entityLivingBase.getAttribute(attribute);
      if (att != null) {
         double oldMax = att.getBaseValue();
         double newMax = 0.0;
         amount *= this.growthFactor;
         switch (operation) {
            case 0 -> newMax = oldMax + amount;
            case 1 -> newMax = oldMax * amount;
            case 2 -> newMax = oldMax * (1.0 + amount);
         }
         att.setBaseValue(newMax);
      }
   }
}
