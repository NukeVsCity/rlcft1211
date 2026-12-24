package bettercombat.mod.handler;

import bettercombat.mod.capability.CapabilityOffhandCooldown;
import bettercombat.mod.combat.DefaultImplSecondHurtTimer;
import bettercombat.mod.util.BetterCombatMod;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * 1.12 EventHandlers. onAttack (sweep particle for every item) only runs with "More swipe animation", which RLCraft has off, so it is
 * not ported. LivingUpdateEvent ticks the second hurt timer and the off-hand cooldown.
 */
public class EventHandlers {
   public static final EventHandlers INSTANCE = new EventHandlers();

   private EventHandlers() {
   }

   @SubscribeEvent
   public void onLivingUpdate(EntityTickEvent.Pre event) {
      Entity e = event.getEntity();
      if (!(e instanceof LivingEntity)) {
         return;
      }
      if (e.hasData(BetterCombatMod.SECOND_HURT_TIMER)) {
         DefaultImplSecondHurtTimer sht = e.getData(BetterCombatMod.SECOND_HURT_TIMER);
         if (sht.getHurtTimerBCM() > 0) {
            sht.tick();
         }
      }
      if (e instanceof Player player) {
         CapabilityOffhandCooldown cof = player.getData(BetterCombatMod.OFFHAND_COOLDOWN);
         if (cof.getOffhandCooldown() > 0 || cof.getOffhandBeginningCooldown() > 0) {
            cof.tick();
         }
      }
   }

   public static CapabilityOffhandCooldown offhand(Player player) {
      return player.getData(BetterCombatMod.OFFHAND_COOLDOWN);
   }

   public static DefaultImplSecondHurtTimer secondHurtTimer(Entity entity) {
      return entity.getData(BetterCombatMod.SECOND_HURT_TIMER);
   }
}
