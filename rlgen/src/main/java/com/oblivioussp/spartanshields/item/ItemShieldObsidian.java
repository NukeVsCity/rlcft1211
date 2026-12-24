package com.oblivioussp.spartanshields.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** 1.12 ItemShieldObsidian: in either hand -30% movement speed (multiply total) and +0.5 knockback resistance; repaired with obsidian. */
public class ItemShieldObsidian extends ItemShieldBasic {
   public ItemShieldObsidian(String unlocName, int maxDamage, int enchantability) {
      super(unlocName, maxDamage, enchantability, Items.OBSIDIAN, modifiers());
   }

   public static ItemAttributeModifiers modifiers() {
      return ItemAttributeModifiers.builder()
         .add(Attributes.MOVEMENT_SPEED, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("spartanshields", "shield_movement_speed"), -0.3,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.HAND)
         .add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("spartanshields", "shield_movement_knockback"), 0.5,
            AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HAND)
         .build();
   }
}
