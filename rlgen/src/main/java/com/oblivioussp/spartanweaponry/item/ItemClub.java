package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.WeaponProperties;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;
import java.util.List;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

/** 1.12 ItemClub (nausea; its own durability: wooden 131, studded 250). */
public class ItemClub extends ItemWeaponBase {
   protected int durability;

   public ItemClub(String unlocName, ToolMaterialEx material, int weaponDurability) {
      super(unlocName, material, withUses(material.getMaterial(), weaponDurability), new Tool(List.of(), 1.0F, 2), ConfigHandler.damageBaseClub,
         ConfigHandler.damageMultiplierClub, ConfigHandler.speedClub, WeaponProperties.NAUSEA);
      this.durability = weaponDurability;
   }

   private static Tier withUses(Tier t, int uses) {
      return new Tier() {
         @Override
         public int getUses() {
            return uses;
         }

         @Override
         public float getSpeed() {
            return t.getSpeed();
         }

         @Override
         public float getAttackDamageBonus() {
            return t.getAttackDamageBonus();
         }

         @Override
         public TagKey<Block> getIncorrectBlocksForDrops() {
            return t.getIncorrectBlocksForDrops();
         }

         @Override
         public int getEnchantmentValue() {
            return t.getEnchantmentValue();
         }

         @Override
         public Ingredient getRepairIngredient() {
            return t.getRepairIngredient();
         }
      };
   }
}
