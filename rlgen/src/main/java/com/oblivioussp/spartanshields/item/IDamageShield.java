package com.oblivioussp.spartanshields.item;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 1.12 IDamageShield: called when a blocking player is attacked for 3+ damage. */
public interface IDamageShield {
   void damageShield(ItemStack shieldStack, Player player, Entity attacker, float damage);
}
