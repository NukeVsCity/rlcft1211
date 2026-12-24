package net.silentchaos512.scalinghealth.event;

import java.util.Calendar;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.silentchaos512.scalinghealth.ScalingHealth;
import net.silentchaos512.scalinghealth.config.Config;
import net.silentchaos512.scalinghealth.init.ModItems;
import net.silentchaos512.scalinghealth.init.ModSounds;
import net.silentchaos512.scalinghealth.lib.module.ModuleAprilTricks;
import net.silentchaos512.scalinghealth.network.NetworkHandler;
import net.silentchaos512.scalinghealth.utils.Compat112;
import net.silentchaos512.scalinghealth.utils.ModifierHandler;
import net.silentchaos512.scalinghealth.utils.SHPlayerDataHandler;

/** 1.12 ScalingHealthCommonEvents: heart drops, blight xp, player health on respawn/login, sleeping. */
public class ScalingHealthCommonEvents {
   @SubscribeEvent
   public void onLivingDrops(LivingDropsEvent event) {
      Player player = this.getPlayerThatCausedDeath(event.getSource());
      if (player != null && (!(player instanceof FakePlayer) || Config.FakePlayer.generateHearts)) {
         if (player.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
            LivingEntity killedEntity = event.getEntity();
            if (!killedEntity.level().isClientSide) {
               Random rand = ScalingHealth.random;
               int stackSize = 0;
               float dropRate = killedEntity instanceof Enemy ? Config.Items.Heart.chanceHostile : Config.Items.Heart.chancePassive;
               if (killedEntity instanceof Slime) {
                  dropRate /= 6.0F;
               }
               if (event.isRecentlyHit() && rand.nextFloat() <= dropRate) {
                  stackSize++;
               }
               if (!Compat112.isNonBoss(killedEntity)) {
                  int min = Config.Items.Heart.bossMin;
                  int max = Config.Items.Heart.bossMax;
                  stackSize += min + rand.nextInt(max - min + 1);
               }
               if (stackSize > 0) {
                  Item itemToDrop = Config.Items.Heart.dropShardsInstead ? ModItems.crystalShard.get() : ModItems.heart.get();
                  killedEntity.spawnAtLocation(new ItemStack(itemToDrop, stackSize), 0.0F);
               }
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onXPDropped(LivingExperienceDropEvent event) {
      LivingEntity entityLiving = event.getEntity();
      short difficulty = entityLiving.getPersistentData().getShort(DifficultyHandler.NBT_ENTITY_DIFFICULTY);
      float multi = 1.0F + Config.Mob.xpBoost * (float)difficulty;
      float amount = (float)event.getDroppedExperience();
      amount *= multi;
      if (BlightHandler.isBlight(entityLiving)) {
         amount *= Config.Mob.Blight.xpMultiplier;
      }
      event.setDroppedExperience(Math.round(amount));
   }

   @Nullable
   private Player getPlayerThatCausedDeath(DamageSource source) {
      if (source == null) {
         return null;
      }
      Entity entitySource = source.getEntity();
      if (entitySource instanceof Player player) {
         return player;
      }
      if (entitySource instanceof TamableAnimal tamed && tamed.isTame() && tamed.getOwner() instanceof Player owner) {
         return owner;
      }
      return null;
   }

   @SubscribeEvent
   public void onPlayerDied(LivingDeathEvent event) {
      if (event.getEntity() instanceof Player player) {
         if (ModuleAprilTricks.instance.isEnabled() && ModuleAprilTricks.instance.isRightDay()) {
            ScalingHealth.playSoundOnClient(player, ModSounds.PLAYER_DIED.get(), 0.6F, 1.0F);
         }
      }
   }

   @SubscribeEvent
   public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         SHPlayerDataHandler.PlayerData data = SHPlayerDataHandler.get(player);
         if (data == null) {
            return;
         }
         if (Config.Player.Health.lostOnDeath > 0 && !event.isEndConquered()) {
            float newHealth = data.getMaxHealth() - (float)Config.Player.Health.lostOnDeath;
            float minHealth = (float)Config.Player.Health.minHealth;
            data.setMaxHealth(newHealth < minHealth ? minHealth : newHealth);
         }
         if (!event.isEndConquered()) {
            double currentDifficulty = data.getDifficulty();
            double newDifficulty = Mth.clamp(currentDifficulty - (double)Config.Difficulty.lostOnDeath, (double)Config.Difficulty.minValue,
               (double)Config.Difficulty.maxValue);
            data.setDifficulty(newDifficulty);
         }
         if (Config.Player.Health.allowModify) {
            float health = player.getHealth();
            float maxHealth = data.getMaxHealth();
            ModifierHandler.setMaxHealth(player, (double)maxHealth, 0);
            if (health != maxHealth && maxHealth > 0.0F) {
               player.setHealth(player.getMaxHealth());
            }
         }
      }
   }

   @SubscribeEvent
   public void onPlayerJoinedServer(PlayerEvent.PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         SHPlayerDataHandler.PlayerData data = SHPlayerDataHandler.get(player);
         Calendar today = Calendar.getInstance();
         Calendar lastTimePlayed = data.getLastTimePlayed();
         if (Config.Difficulty.DIFFFICULTY_RESET_TIME.shouldReset(today, lastTimePlayed)) {
            ScalingHealth.LOGGER.info("Reset player {}'s difficulty to {}", player.getName().getString(), (int)Config.Difficulty.startValue);
            player.sendSystemMessage(Component.literal("[Scaling Health] Your difficulty has been reset."));
            data.setDifficulty((double)Config.Difficulty.startValue);
         }
         if (Config.Player.Health.resetTime.shouldReset(today, lastTimePlayed)) {
            data.setMaxHealth((float)Config.Player.Health.startingHealth);
            ScalingHealth.LOGGER.info("Reset player {}'s health to {}", player.getName().getString(), Config.Player.Health.startingHealth);
            player.sendSystemMessage(Component.literal("[Scaling Health] Your health has been reset."));
         }
         data.getLastTimePlayed().setTime(today.getTime());
         if (Config.Player.Health.allowModify) {
            ModifierHandler.setMaxHealth(player, (double)data.getMaxHealth(), 0);
         }
      }
      if (ModuleAprilTricks.instance.isEnabled() && ModuleAprilTricks.instance.isRightDay()) {
         event.getEntity().sendSystemMessage(Component.literal(ChatFormatting.RED + "[Scaling Health] It's April Fool's time... hehehe."));
      }
   }

   /** PlayerSleepInBedEvent */
   @SubscribeEvent
   public void onPlayerSleepInBed(CanPlayerSleepEvent event) {
      Player player = event.getEntity();
      if (!player.level().isClientSide && Config.Client.Difficulty.warnWhenSleeping && Config.Difficulty.forSleeping != 0.0F) {
         String override = Config.Client.Difficulty.sleepMessageOverride;
         if (!override.isEmpty()) {
            player.sendSystemMessage(Component.literal(override));
         } else {
            player.sendSystemMessage(Component.translatable("misc.scalinghealth.sleepWarning"));
         }
      }
   }

   @SubscribeEvent
   public void onPlayerWakeUp(PlayerWakeUpEvent event) {
      if (!event.getEntity().level().isClientSide && !event.updateLevel()) {
         SHPlayerDataHandler.PlayerData data = SHPlayerDataHandler.get(event.getEntity());
         if (data != null) {
            data.incrementDifficulty((double)Config.Difficulty.forSleeping, false);
         }
      }
   }
}
