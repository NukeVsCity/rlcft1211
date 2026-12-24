package meldexun.reachfix.integration;

import java.lang.reflect.Method;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

/**
 * 1.12 SpartanWeaponry integration: reach property magnitude - 5. Soft dependency: looked up by reflection
 * (IWeaponPropertyContainer.getFirstWeaponPropertyWithType("reach").getMagnitude()), so this compiles without Spartan Weaponry.
 */
public class SpartanWeaponry {
   private static Class<?> container;
   private static Method getProp;
   private static Method getMagnitude;
   private static boolean failed;

   public static double getReachBonus(Player player, InteractionHand hand) {
      Item item = player.getItemInHand(hand).getItem();
      if (failed) {
         return 0.0;
      }
      try {
         if (container == null) {
            container = Class.forName("com.oblivioussp.spartanweaponry.api.IWeaponPropertyContainer");
            getProp = container.getMethod("getFirstWeaponPropertyWithType", String.class);
         }
         if (!container.isInstance(item)) {
            return 0.0;
         }
         Object prop = getProp.invoke(item, "reach");
         if (prop == null) {
            return 0.0;
         }
         if (getMagnitude == null) {
            getMagnitude = prop.getClass().getMethod("getMagnitude");
         }
         return ((Number)getMagnitude.invoke(prop)).doubleValue() - 5.0;
      } catch (ReflectiveOperationException | RuntimeException e) {
         failed = true;
         return 0.0;
      }
   }
}
