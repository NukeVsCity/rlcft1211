package net.silentchaos512.scalinghealth.event;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.silentchaos512.scalinghealth.config.Config;

/**
 * 1.12 PlayerBonusRegenHandler (RLCraft: on, food 0..20, health strictly between 0 and 6, 400 ticks after being hurt then every 100
 * ticks, heal max health / base max health).
 */
public final class PlayerBonusRegenHandler {
   private static final Map<String, Integer> TIMERS = new HashMap<>();

   private PlayerBonusRegenHandler() {
   }

   static int getTimerForPlayer(Player player) {
      return player != null && TIMERS.containsKey(player.getName().getString()) ? TIMERS.get(player.getName().getString()) : -1;
   }

   /** PlayerTickEvent, both phases on the server (1.12 did not check the phase) */
   @SubscribeEvent
   public static void onPlayerTickPre(PlayerTickEvent.Pre event) {
      onPlayerTick(event.getEntity());
   }

   @SubscribeEvent
   public static void onPlayerTickPost(PlayerTickEvent.Post event) {
      onPlayerTick(event.getEntity());
   }

   private static void onPlayerTick(Player player) {
      if (!player.level().isClientSide && Config.Player.BonusRegen.enabled) {
         int health = (int)Math.ceil((double)player.getHealth());
         if (!((float)health >= player.getMaxHealth())) {
            String name = player.getName().getString();
            if (!TIMERS.containsKey(name)) {
               TIMERS.put(name, Config.Player.BonusRegen.initialDelay);
            }
            int foodLevel = player.getFoodData().getFoodLevel();
            boolean foodLevelOk = foodLevel <= Config.Player.BonusRegen.maxFood && foodLevel >= Config.Player.BonusRegen.minFood;
            boolean healthLevelOk = health < Config.Player.BonusRegen.maxHealth && health > Config.Player.BonusRegen.minHealth;
            if (foodLevelOk && healthLevelOk) {
               int timer = TIMERS.get(name);
               if (--timer <= 0) {
                  player.heal(getRegenTickHealAmount(player));
                  player.causeFoodExhaustion(Config.Player.BonusRegen.exhaustion);
                  timer = Config.Player.BonusRegen.delay;
               }
               TIMERS.put(name, timer);
            }
         }
      }
   }

   private static float getRegenTickHealAmount(LivingEntity entity) {
      if (Config.Player.BonusRegen.scaleWithMaxHealth) {
         AttributeInstance attr = entity.getAttribute(Attributes.MAX_HEALTH);
         return (float)(attr.getValue() / attr.getBaseValue());
      }
      return 1.0F;
   }

   /** LivingHurtEvent */
   @SubscribeEvent
   public static void onPlayerHurt(LivingDamageEvent.Pre event) {
      LivingEntity entityLiving = event.getEntity();
      if (!entityLiving.level().isClientSide && entityLiving instanceof Player) {
         TIMERS.put(entityLiving.getName().getString(), Config.Player.BonusRegen.initialDelay);
      }
   }
}
