package com.oblivioussp.spartanweaponry.api;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 1.12 IWeaponCallback (bows/crossbows of addon materials, e.g. Spartan Fire's dragonbone bows). */
public interface IWeaponCallback {
   default void onTooltip(ToolMaterialEx material, ItemStack stack, Level world, List<Component> tooltip) {
   }

   default void onItemUpdate(ToolMaterialEx material, ItemStack stack, Level world, LivingEntity entity, int itemSlot, boolean isSelected) {
   }

   default void onCreateItem(ToolMaterialEx material, ItemStack stack) {
   }
}
