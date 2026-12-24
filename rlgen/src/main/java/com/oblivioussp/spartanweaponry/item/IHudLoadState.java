package com.oblivioussp.spartanweaponry.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** 1.12 IHudLoadState */
public interface IHudLoadState {
   boolean isLoaded(ItemStack stack);

   float getLoadProgress(ItemStack stack, LivingEntity entity);
}
