package bettercombat.mod.event;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;

/**
 * 1.12 RLCombatCriticalHitEvent (a Forge CriticalHitEvent, so plain CriticalHitEvent listeners see RLCombat attacks too). The 1.12
 * Result ALLOW/DENY/DEFAULT is the 1.21 isCriticalHit()/setCriticalHit().
 */
public class RLCombatCriticalHitEvent extends CriticalHitEvent {
   private final boolean offhand;

   public RLCombatCriticalHitEvent(Player player, Entity target, float damageModifier, boolean vanillaCritical, boolean offhand) {
      super(player, target, damageModifier, vanillaCritical);
      this.offhand = offhand;
   }

   public boolean getOffhand() {
      return this.offhand;
   }
}
