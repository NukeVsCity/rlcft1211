package com.oblivioussp.spartanweaponry.util;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

/** EnchantmentHelper.getEnchantmentLevel(ench, stack) for 1.21's data driven enchantments (no registry access needed). */
public final class EnchHelper {
   private EnchHelper() {
   }

   public static ResourceKey<Enchantment> key(String id) {
      return ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse(id));
   }

   public static int level(ItemStack stack, ResourceKey<Enchantment> ench) {
      if (stack.isEmpty()) {
         return 0;
      }
      for (Object2IntMap.Entry<Holder<Enchantment>> e : stack.getEnchantments().entrySet()) {
         if (e.getKey().is(ench)) {
            return e.getIntValue();
         }
      }
      return 0;
   }
}
