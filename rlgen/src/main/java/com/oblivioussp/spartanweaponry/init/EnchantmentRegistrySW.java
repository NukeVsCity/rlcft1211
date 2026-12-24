package com.oblivioussp.spartanweaponry.init;

import com.oblivioussp.spartanweaponry.util.EnchHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * 1.12 EnchantmentRegistrySW. 1.21 enchantments are data: data/spartanweaponry/enchantment/*.json (the 1.12 rarity weights, min/max
 * enchantability, max levels; throwing weapons = #spartanweaponry:throwing_weapons, crossbows = #spartanweaponry:crossbows); the code
 * reads the levels like 1.12 did.
 */
public final class EnchantmentRegistrySW {
   public static final ResourceKey<Enchantment> THROWING_RANGE = EnchHelper.key("spartanweaponry:propulsion");
   public static final ResourceKey<Enchantment> THROWING_DAMAGE = EnchHelper.key("spartanweaponry:razors_edge");
   public static final ResourceKey<Enchantment> THROWING_FIRE = EnchHelper.key("spartanweaponry:incendiary");
   public static final ResourceKey<Enchantment> THROWING_LUCK = EnchHelper.key("spartanweaponry:lucky_throw");
   public static final ResourceKey<Enchantment> THROWING_HYDRODYNAMIC = EnchHelper.key("spartanweaponry:hydrodynamic");
   public static final ResourceKey<Enchantment> THROWING_CHARGE = EnchHelper.key("spartanweaponry:supercharge");
   public static final ResourceKey<Enchantment> THROWING_AMMO = EnchHelper.key("spartanweaponry:expanse");
   public static final ResourceKey<Enchantment> THROWING_RETURN = EnchHelper.key("spartanweaponry:return");
   public static final ResourceKey<Enchantment> CROSSBOW_CHARGE = EnchHelper.key("spartanweaponry:rapid_load");
   public static final ResourceKey<Enchantment> CROSSBOW_SPREADSHOT = EnchHelper.key("spartanweaponry:spreadshot");
   public static final ResourceKey<Enchantment> CROSSBOW_SHARPSHOOTER = EnchHelper.key("spartanweaponry:sharpshooter");

   private EnchantmentRegistrySW() {
   }
}
