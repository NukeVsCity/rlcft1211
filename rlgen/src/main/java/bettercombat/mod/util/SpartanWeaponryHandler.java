package bettercombat.mod.util;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

/**
 * 1.12 SpartanWeaponryHandler.handleSpartanQuickStrike: weapons with the quick_strike property set the target's hurtResistantTime to
 * ConfigHandler.quickStrikeHurtResistTicks. Soft dependency (only called when spartanweaponry is loaded), looked up by reflection.
 */
public abstract class SpartanWeaponryHandler {
   private static boolean failed;
   private static Class<?> swordBase;
   private static Method hasProp;
   private static Object quickStrike;
   private static Field ticks;

   public static void handleSpartanQuickStrike(ItemStack stack, Entity targetEntity) {
      if (failed) {
         return;
      }
      try {
         if (swordBase == null) {
            swordBase = Class.forName("com.oblivioussp.spartanweaponry.item.ItemSwordBase");
            Class<?> props = Class.forName("com.oblivioussp.spartanweaponry.api.WeaponProperties");
            quickStrike = props.getField("QUICK_STRIKE").get(null);
            hasProp = swordBase.getMethod("hasWeaponProperty", quickStrike.getClass().getSuperclass() == Object.class
               ? quickStrike.getClass() : Class.forName("com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponProperty"));
            ticks = Class.forName("com.oblivioussp.spartanweaponry.util.ConfigHandler").getField("quickStrikeHurtResistTicks");
         }
         if (swordBase.isInstance(stack.getItem()) && (Boolean)hasProp.invoke(stack.getItem(), quickStrike)) {
            targetEntity.invulnerableTime = ((Number)ticks.get(null)).intValue();
         }
      } catch (ReflectiveOperationException | RuntimeException e) {
         failed = true;
         BetterCombatMod.LOG.warn("Spartan Weaponry quick strike integration unavailable: {}", e.toString());
      }
   }
}
