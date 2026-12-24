package com.oblivioussp.spartanweaponry.compat.rlcombat;

import bettercombat.mod.event.RLCombatModifyDamageEvent;
import bettercombat.mod.event.RLCombatSweepEvent;
import com.oblivioussp.spartanweaponry.api.IWeaponPropertyContainer;
import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponProperty;
import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponPropertyExtraDamage;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;
import com.oblivioussp.spartanweaponry.util.DamageSourcesSW;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;

/**
 * Spartan Weaponry 1.5.3 compat.rlcombat.EventHandlerRLCombat (registered when both mods are loaded; added by the RLCombat port):
 * armour piercing damage source and the riding speed for extra_damage_riding on RLCombat hits, sweep_damage scaling of RLCombat sweeps
 * and no sweep for Spartan weapons without sweep_damage.
 */
public class EventHandlerRLCombat {
   @SubscribeEvent
   public void onModifyDamage(RLCombatModifyDamageEvent.Post ev) {
      ItemStack weaponStack = ev.getStack();
      if (weaponStack.getItem() instanceof IWeaponPropertyContainer weaponItem) {
         WeaponProperty armourPiercingProp = weaponItem.getFirstWeaponPropertyWithType("armour_piercing");
         if (armourPiercingProp != null) {
            ev.setDamageSource(DamageSourcesSW.armorPiercing(ev.getEntityPlayer(), armourPiercingProp.getMagnitude() / 100.0F));
         }
         if (ConfigHandler.damageBonusRidingCheckSpeed && weaponItem.getFirstWeaponPropertyWithType("extra_damage_riding") != null) {
            Vec3 motionVec = new Vec3(ev.getMotionX(), ev.getMotionY() + 0.0784000015258789, ev.getMotionZ());
            ev.getEntityPlayer().getPersistentData().putFloat(WeaponPropertyExtraDamage.NBT_RIDING_SPEED, (float)motionVec.length());
         }
      }
   }

   @SubscribeEvent
   public void onSweepAttack(RLCombatSweepEvent ev) {
      ItemStack weaponStack = ev.getItemStack();
      if (weaponStack.getItem() instanceof IWeaponPropertyContainer weaponItem) {
         WeaponProperty sweepProp = weaponItem.getFirstWeaponPropertyWithType("sweep_damage");
         if (sweepProp != null) {
            if (sweepProp.getLevel() > 1) {
               float modifier = sweepProp.getMagnitude() / 100.0F;
               float directDmg = ev.getBaseDamage() * modifier;
               modifier *= (directDmg - 1.0F) / directDmg;
               ev.setSweepModifier(modifier);
            }
         } else {
            ev.setDoSweep(false);
         }
      }
   }
}
