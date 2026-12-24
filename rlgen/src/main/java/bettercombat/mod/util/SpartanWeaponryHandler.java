package bettercombat.mod.util;

import com.oblivioussp.spartanweaponry.api.WeaponProperties;
import com.oblivioussp.spartanweaponry.item.ItemSwordBase;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

/** 1.12 SpartanWeaponryHandler (only called when spartanweaponry is loaded) */
public abstract class SpartanWeaponryHandler {
   public static void handleSpartanQuickStrike(ItemStack stack, Entity targetEntity) {
      if (stack.getItem() instanceof ItemSwordBase sword && sword.hasWeaponProperty(WeaponProperties.QUICK_STRIKE)) {
         targetEntity.invulnerableTime = ConfigHandler.quickStrikeHurtResistTicks;
      }
   }
}
