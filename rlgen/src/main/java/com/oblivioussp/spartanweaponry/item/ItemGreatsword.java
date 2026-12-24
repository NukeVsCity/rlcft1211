package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.ModSpartanWeaponry;
import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.WeaponProperties;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;
import com.oblivioussp.spartanweaponry.util.WeaponHelper;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

/** 1.12 ItemGreatsword: an ItemSwordBase (sword mining speeds) that still attacks through WeaponHelper with the reach 1 sweep range. */
public class ItemGreatsword extends ItemSwordBase {
   public ItemGreatsword(String unlocName, ToolMaterialEx material) {
      super(unlocName, material, ConfigHandler.damageBaseGreatsword, ConfigHandler.damageMultiplierGreatsword, ConfigHandler.speedGreatsword,
         WeaponProperties.TWO_HANDED_2, WeaponProperties.REACH_1, WeaponProperties.SWEEP_DAMAGE_FULL);
      this.displayName = "greatsword_custom";
   }

   public ItemGreatsword(String unlocName, String externalModId, ToolMaterialEx material) {
      this(unlocName, material);
      this.modId = externalModId;
   }

   @Override
   public boolean onLeftClickEntity(ItemStack stack, Player player, Entity targetEntity) {
      return !ModSpartanWeaponry.isRLCombatLoaded && WeaponHelper.inflictAttackDamage(this, stack, player, targetEntity, WeaponProperties.REACH_1.getMagnitude());
   }

   @Override
   public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
      return !enchantment.is(Enchantments.SWEEPING_EDGE) && super.supportsEnchantment(stack, enchantment);
   }
}
