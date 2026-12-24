package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.WeaponProperties;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** 1.12 ItemCaestus (quick strike; repaired with iron ingots (studded) or leather). */
public class ItemCaestus extends ItemWeaponBase {
   public ItemCaestus(String unlocName, ToolMaterialEx material) {
      super(unlocName, material, ConfigHandler.damageBaseCaestus, ConfigHandler.damageMultiplierCaestus, ConfigHandler.speedCaestus, WeaponProperties.QUICK_STRIKE);
   }

   @Override
   public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
      return repair.is(this.materialEx == ToolMaterialEx.IRON ? Items.IRON_INGOT : Items.LEATHER) || super.isValidRepairItem(toRepair, repair);
   }
}
