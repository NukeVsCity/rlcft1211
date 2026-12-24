package net.silentchaos512.scalinghealth.event;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.silentchaos512.scalinghealth.ScalingHealth;
import net.silentchaos512.scalinghealth.api.ScalingHealthAPI;
import net.silentchaos512.scalinghealth.config.Config;

/**
 * 1.12 DamageScaling (main.player.damage). RLCraft: MAX_HEALTH mode, generic scale 0, so only the listed sources scale, by
 * (max health - 20) / 20 times the source scale (fire, drowning, starving 0.5, void 1, Simple Difficulty damage 0.25).
 * 1.12 canceled the LivingAttackEvent and attacked again with the new amount; the incoming damage event lets us set the amount.
 */
public final class DamageScaling {
   private static final String[] SOURCES = new String[]{
      "inFire 0.0", "lightningBolt 0.0", "onFire 0.5", "lava 0.0", "hotFloor 0.0", "inWall 0.0", "cramming 0.0", "drown 0.5", "starve 0.5",
      "cactus 0.0", "fall 0.0", "flyIntoWall 0.0", "outOfWorld 1.0", "generic 0.0", "magic 0.0", "wither 0.0", "anvil 0.0", "fallingBlock 0.0",
      "dragonBreath 0.5", "fireworks 0.0", "hyperthermia 0.25", "hypothermia 0.25", "parasites 0.25", "dehydration 0.25"
   };
   public static final DamageScaling INSTANCE = new DamageScaling();
   private float genericScale;
   private float difficultyWeight;
   private boolean affectHostileMobs;
   private boolean affectPassiveMobs;
   private DamageScaling.Mode scaleMode;
   private final Map<String, Float> scalingMap = new HashMap<>();
   private final Set<UUID> entityAttackedThisTick = new HashSet<>();

   private DamageScaling() {
   }

   /** LivingAttackEvent (HIGHEST) */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onPlayerHurt(LivingIncomingDamageEvent event) {
      LivingEntity entity = event.getEntity();
      if (!entity.level().isClientSide && !entity.isInvulnerableTo(event.getSource()) && entity.invulnerableTime <= 10
         && !this.entityAttackedThisTick.contains(entity.getUUID())
         && (!(entity instanceof Enemy) || this.affectHostileMobs)
         && (entity instanceof Player || this.affectPassiveMobs)) {
         DamageSource source = event.getSource();
         float scale = this.scalingMap.getOrDefault(source.getMsgId(), this.genericScale);
         float affectedAmount = this.getEffectScale(entity);
         float original = event.getAmount();
         float change = scale * affectedAmount * original;
         if (change != 0.0F) {
            float newAmount = makeSane(event.getAmount() + change);
            this.entityAttackedThisTick.add(entity.getUUID());
            event.setAmount(newAmount);
            if (Config.Debug.debugMode && Config.Debug.logPlayerDamage) {
               ScalingHealth.LOGGER.info("{} on {}: {} -> {} (scale={}, affected={}, change={})", source.getMsgId(), entity.getName().getString(), original,
                  newAmount, scale, affectedAmount, change);
            }
         }
      }
   }

   private float getEffectScale(LivingEntity entity) {
      switch (this.scaleMode) {
         case AREA_DIFFICULTY:
            return (float)ScalingHealthAPI.getAreaDifficulty(entity.level(), entity.blockPosition()) * this.difficultyWeight;
         case MAX_HEALTH:
            float baseHealth = entity instanceof Player
               ? (float)Config.Player.Health.startingHealth
               : (float)entity.getAttribute(Attributes.MAX_HEALTH).getBaseValue();
            return (entity.getMaxHealth() - baseHealth) / baseHealth;
         case PLAYER_DIFFICULTY:
            return (float)ScalingHealthAPI.getEntityDifficulty(entity) * this.difficultyWeight;
         default:
            throw new IllegalStateException("Unknown damage scaling mode: " + this.scaleMode);
      }
   }

   private static float makeSane(float scaledAmount) {
      if (scaledAmount < 0.0F) {
         return 0.0F;
      }
      return !Float.isFinite(scaledAmount) ? Float.MAX_VALUE : scaledAmount;
   }

   @SubscribeEvent
   public void onServerTick(ServerTickEvent.Pre event) {
      this.entityAttackedThisTick.clear();
   }

   @SubscribeEvent
   public void onServerTickPost(ServerTickEvent.Post event) {
      this.entityAttackedThisTick.clear();
   }

   /** RLCraft main.player.damage */
   public void loadConfig() {
      this.genericScale = 0.0F;
      this.difficultyWeight = 0.0F;
      this.scaleMode = DamageScaling.Mode.MAX_HEALTH;
      this.affectHostileMobs = false;
      this.affectPassiveMobs = false;
      this.scalingMap.clear();
      for (String str : SOURCES) {
         String[] values = str.split("\\s");
         this.scalingMap.put(values[0], Float.parseFloat(values[1]));
      }
   }

   public enum Mode {
      MAX_HEALTH,
      PLAYER_DIFFICULTY,
      AREA_DIFFICULTY
   }
}
