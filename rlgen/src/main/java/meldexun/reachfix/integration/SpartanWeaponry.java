package meldexun.reachfix.integration;

import com.oblivioussp.spartanweaponry.api.IWeaponPropertyContainer;
import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponProperty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

/** 1.12 integration.SpartanWeaponry: reach property magnitude - 5 (only called when spartanweaponry is loaded) */
public class SpartanWeaponry {
   public static double getReachBonus(Player player, InteractionHand hand) {
      Item item = player.getItemInHand(hand).getItem();
      if (!(item instanceof IWeaponPropertyContainer propertyContainer)) {
         return 0.0;
      }
      WeaponProperty reachProperty = propertyContainer.getFirstWeaponPropertyWithType("reach");
      return reachProperty == null ? 0.0 : (double)reachProperty.getMagnitude() - 5.0;
   }
}
