package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.ModSpartanWeaponry;
import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponProperty;
import com.oblivioussp.spartanweaponry.util.WeaponHelper;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.component.Tool;

/**
 * 1.12 ItemWeaponBase: mining speed 1 on everything (no sword web/plant speed), and without RLCombat its attack is
 * WeaponHelper.inflictAttackDamage (onLeftClickEntity returns true so the vanilla attack does not run).
 */
public class ItemWeaponBase extends ItemSwordBase {
   protected float weaponReach;

   public ItemWeaponBase(String unlocName, ToolMaterialEx material, float weaponDamageBase, float weaponDamageMultiplier, double weaponSpeed,
                         WeaponProperty... weaponProperties) {
      this(unlocName, material, material.getMaterial(), new Tool(List.of(), 1.0F, 2), weaponDamageBase, weaponDamageMultiplier, weaponSpeed, weaponProperties);
   }

   protected ItemWeaponBase(String unlocName, ToolMaterialEx material, Tier tier, Tool tool, float weaponDamageBase, float weaponDamageMultiplier,
                            double weaponSpeed, WeaponProperty... weaponProperties) {
      super(unlocName, material, tier, tool, weaponDamageBase, weaponDamageMultiplier, weaponSpeed, weaponProperties);
      WeaponProperty reachProp = this.getFirstWeaponPropertyWithType("reach");
      this.weaponReach = reachProp != null ? reachProp.getMagnitude() : 3.0F;
   }

   @Override
   public boolean onLeftClickEntity(ItemStack stack, Player player, Entity targetEntity) {
      return !ModSpartanWeaponry.isRLCombatLoaded && WeaponHelper.inflictAttackDamage(this, stack, player, targetEntity, this.weaponReach);
   }
}
