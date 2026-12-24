package net.silentchaos512.scalinghealth.utils;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.silentchaos512.scalinghealth.ScalingHealth;
import net.silentchaos512.scalinghealth.config.Config;
import net.silentchaos512.scalinghealth.lib.EnumAreaDifficultyMode;
import net.silentchaos512.scalinghealth.network.NetworkHandler;
import net.silentchaos512.scalinghealth.scoreboard.SHScoreCriteria;
import net.silentchaos512.scalinghealth.world.ScalingHealthSavedData;

/**
 * 1.12 SHPlayerDataHandler: player difficulty and max health, saved in the player's persisted data ("PlayerPersisted" /
 * "scalinghealth_data", kept through death like 1.12's Forge entity data), cached per player like 1.12 (including the 1.12 key
 * expression {@code hashCode << 1 + remote}).
 */
public final class SHPlayerDataHandler {
   private static final String NBT_ROOT = "scalinghealth_data";
   private static final Map<Integer, SHPlayerDataHandler.PlayerData> playerData = new ConcurrentHashMap<>();

   private SHPlayerDataHandler() {
   }

   @Nullable
   public static SHPlayerDataHandler.PlayerData get(Player player) {
      if (player instanceof FakePlayer && !Config.FakePlayer.haveDifficulty) {
         return null;
      }
      int key = getKey(player);
      if (!playerData.containsKey(key)) {
         playerData.put(key, new SHPlayerDataHandler.PlayerData(player));
      }
      SHPlayerDataHandler.PlayerData data = playerData.get(key);
      if (data != null && data.playerWR.get() != player) {
         CompoundTag tags = new CompoundTag();
         data.writeToNBT(tags);
         playerData.remove(key);
         data = get(player);
         data.readFromNBT(tags);
      }
      return data;
   }

   private static void cleanup() {
      List<Integer> remove = new ArrayList<>();
      for (int i : playerData.keySet()) {
         SHPlayerDataHandler.PlayerData d = playerData.get(i);
         if (d != null && d.playerWR.get() == null) {
            remove.add(i);
         }
      }
      for (int ix : remove) {
         playerData.remove(ix);
      }
   }

   private static int getKey(Player player) {
      return player.hashCode() << 1 + (player.level().isClientSide ? 1 : 0);
   }

   private static CompoundTag getDataCompoundForPlayer(Player player) {
      CompoundTag forgeData = player.getPersistentData();
      if (!forgeData.contains(Player.PERSISTED_NBT_TAG)) {
         forgeData.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
      }
      CompoundTag persistentData = forgeData.getCompound(Player.PERSISTED_NBT_TAG);
      if (!persistentData.contains(NBT_ROOT)) {
         persistentData.put(NBT_ROOT, new CompoundTag());
      }
      return persistentData.getCompound(NBT_ROOT);
   }

   public static class EventHandler {
      @SubscribeEvent
      public void onServerTick(ServerTickEvent.Post event) {
         SHPlayerDataHandler.cleanup();
      }

      /** LivingUpdateEvent for players */
      @SubscribeEvent
      public void onPlayerTick(EntityTickEvent.Pre event) {
         if (event.getEntity() instanceof Player player) {
            SHPlayerDataHandler.PlayerData data = SHPlayerDataHandler.get(player);
            if (data != null) {
               data.tick();
            }
            // 1.12 precedence: (time % 5) * PACKET_DELAY == 0, i.e. every 5 ticks
            if (!player.level().isClientSide && player.level().getGameTime() % 5L * (long)Config.PACKET_DELAY == 0L) {
               for (Player p : getNearbyPlayers(player)) {
                  SHPlayerDataHandler.PlayerData data1 = SHPlayerDataHandler.get(p);
                  if (data1 != null) {
                     NetworkHandler.sendTo(NetworkHandler.dataSync(data1, p), (ServerPlayer)player);
                  }
               }
            }
         }
      }

      private static Collection<Player> getNearbyPlayers(Player center) {
         int radius = Config.Difficulty.searchRadius;
         int radiusSquared = radius <= 0 ? Integer.MAX_VALUE : radius * radius;
         BlockPos centerPos = center.blockPosition();
         return center.level().players().stream()
            .filter(p -> p != null && !p.equals(center) && centerPos.distToLowCornerSqr(p.getX(), p.getY(), p.getZ()) < (double)radiusSquared)
            .collect(Collectors.toList());
      }

      @SubscribeEvent
      public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
         if (event.getEntity() instanceof ServerPlayer playerMP) {
            SHPlayerDataHandler.PlayerData data = SHPlayerDataHandler.get(playerMP);
            if (data != null) {
               NetworkHandler.sendTo(NetworkHandler.dataSync(data, playerMP), playerMP);
            } else {
               ScalingHealth.LOGGER.error("Player data for '{}' not found!", playerMP.getName().getString());
            }
            if (Config.Difficulty.AREA_DIFFICULTY_MODE == EnumAreaDifficultyMode.SERVER_WIDE) {
               NetworkHandler.sendTo(NetworkHandler.worldDataSync(ScalingHealthSavedData.get(playerMP.level())), playerMP);
            }
         }
      }
   }

   public static class PlayerData {
      static final String NBT_DIFFICULTY = "difficulty";
      static final String NBT_HEALTH = "health";
      static final String NBT_MAX_HEALTH = "max_health";
      static final String NBT_LAST_LOGIN = "last_login";
      /** 1.12 UUID_XP_HEALTH_BONUS 3d3cb1b5-03b0-496a-aaac-60bf63ba139b */
      private static final ResourceLocation UUID_XP_HEALTH_BONUS = ResourceLocation.fromNamespaceAndPath(ScalingHealth.MOD_ID_LOWER, "health_from_xp");
      double difficulty = 0.0;
      float health = 20.0F;
      float maxHealth = (float)Config.Player.Health.startingHealth;
      Calendar lastTimePlayed = Calendar.getInstance();
      WeakReference<Player> playerWR;
      private final boolean client;
      private int lastPosX = 0;
      private int lastPosY = 0;
      private int lastPosZ = 0;

      public PlayerData(Player player) {
         this.playerWR = new WeakReference<>(player);
         this.client = player.level().isClientSide;
         this.load();
      }

      public double getDifficulty() {
         return this.difficulty;
      }

      public void setDifficulty(double value) {
         Player player = this.playerWR.get();
         if (Config.Difficulty.DIFFICULTY_EXEMPT_PLAYERS.contains(player)) {
            this.difficulty = 0.0;
         } else {
            this.difficulty = Mth.clamp(value, (double)Config.Difficulty.minValue, (double)Config.Difficulty.maxValue);
         }
         if (player != null) {
            SHScoreCriteria.updateScore(player, (int)this.difficulty);
         }
      }

      public void incrementDifficulty(double amount) {
         this.incrementDifficulty(amount, false);
      }

      public void incrementDifficulty(double amount, boolean alsoAffectWorldDifficulty) {
         Player player = this.playerWR.get();
         if (player != null) {
            if (!player.level().getGameRules().getBoolean(ScalingHealth.GAME_RULE_DIFFICULTY)) {
               return;
            }
            int dim = Compat112.dimension(player.level());
            if (Config.Difficulty.DIMENSION_INCREASE_MULTIPLIER.containsKey(dim)) {
               amount *= (double)Config.Difficulty.DIMENSION_INCREASE_MULTIPLIER.get(dim).floatValue();
            }
         }
         this.setDifficulty(this.difficulty + amount);
         if (alsoAffectWorldDifficulty && player != null) {
            ScalingHealthSavedData data = ScalingHealthSavedData.get(player.level());
            if (data != null) {
               data.difficulty += amount;
               data.markDirty();
            }
         }
      }

      public float getHealth() {
         return this.health;
      }

      public float getMaxHealth() {
         if (this.maxHealth < 2.0F) {
            this.maxHealth = (float)Config.Player.Health.startingHealth;
         }
         return this.maxHealth;
      }

      public void setMaxHealth(float value) {
         if (Config.Player.Health.allowModify) {
            int configMax = Config.Player.Health.maxHealth <= 0 ? Integer.MAX_VALUE : Config.Player.Health.maxHealth;
            this.maxHealth = Mth.clamp(value, 2.0F, (float)configMax);
            Player player = this.playerWR.get();
            if (player != null) {
               ModifierHandler.setMaxHealth(player, (double)this.maxHealth, 0);
            }
            this.save();
            this.sendUpdateMessage();
         }
      }

      public void incrementMaxHealth(float amount) {
         this.setMaxHealth(this.maxHealth + amount);
         Player player = this.playerWR.get();
         if (player != null) {
            int current = (int)player.getHealth();
            heal(player, amount, Config.Items.Heart.healingEvent);
            int newHealth = (int)player.getHealth();
            if (current + (int)amount != newHealth) {
               ScalingHealth.LOGGER.warn("Another mod seems to have canceled healing from a max health increase (player {})", player.getName().getString());
            }
         }
      }

      public Calendar getLastTimePlayed() {
         return this.lastTimePlayed;
      }

      private void tick() {
         if (!this.client) {
            Player player = this.playerWR.get();
            if (player == null) {
               return;
            }
            if (player.level().getGameTime() % 20L == 0L) {
               float amount = Config.Difficulty.perSecond;
               if (this.lastPosX == (int)player.getX() && this.lastPosZ == (int)player.getZ()) {
                  amount *= Config.Difficulty.idleMulti;
               }
               this.incrementDifficulty((double)amount, false);
               this.lastPosX = (int)player.getX();
               this.lastPosY = (int)player.getY();
               this.lastPosZ = (int)player.getZ();
               // Game Stages compat: no Game Stages in this pack
               if (!Config.Player.Health.byXP.isEmpty()) {
                  int highestLevel = 0;
                  for (int key : Config.Player.Health.byXP.keySet()) {
                     if (key > highestLevel && key <= player.experienceLevel) {
                        highestLevel = key;
                     }
                  }
                  if (Config.Player.Health.byXP.containsKey(highestLevel)) {
                     float modAmount = (float)(Config.Player.Health.byXP.get(highestLevel) - Config.Player.Health.startingHealth);
                     ModifierHandler.apply(player, Attributes.MAX_HEALTH, UUID_XP_HEALTH_BONUS, (double)modAmount, 0);
                  } else {
                     ModifierHandler.remove(player, Attributes.MAX_HEALTH, UUID_XP_HEALTH_BONUS);
                  }
               }
            }
            this.health = player.getHealth();
            if (player.level().getGameTime() % (long)Config.PACKET_DELAY == 0L) {
               this.save();
               this.sendUpdateMessage();
            }
         }
      }

      private void sendUpdateMessage() {
         if (!this.client) {
            Player player = this.playerWR.get();
            if (player instanceof ServerPlayer playerMP) {
               SHPlayerDataHandler.PlayerData data = SHPlayerDataHandler.get(player);
               if (data != null) {
                  NetworkHandler.sendTo(NetworkHandler.dataSync(data, player), playerMP);
                  if (Config.Difficulty.AREA_DIFFICULTY_MODE == EnumAreaDifficultyMode.SERVER_WIDE) {
                     NetworkHandler.sendTo(NetworkHandler.worldDataSync(ScalingHealthSavedData.get(player.level())), playerMP);
                  }
               }
            }
         }
      }

      public void save() {
         if (!this.client) {
            Player player = this.playerWR.get();
            if (player != null) {
               this.writeToNBT(SHPlayerDataHandler.getDataCompoundForPlayer(player));
            }
         }
      }

      public void writeToNBT(CompoundTag tags) {
         tags.putDouble(NBT_DIFFICULTY, this.difficulty);
         tags.putFloat(NBT_HEALTH, this.health);
         tags.putFloat(NBT_MAX_HEALTH, this.maxHealth);
         int year = this.lastTimePlayed.get(Calendar.YEAR);
         int month = this.lastTimePlayed.get(Calendar.MONTH) + 1;
         int date = this.lastTimePlayed.get(Calendar.DATE);
         tags.putString(NBT_LAST_LOGIN, year + "/" + month + "/" + date);
      }

      public void load() {
         if (!this.client) {
            Player player = this.playerWR.get();
            if (player != null) {
               this.readFromNBT(SHPlayerDataHandler.getDataCompoundForPlayer(player));
            }
         }
      }

      public void readFromNBT(CompoundTag tags) {
         this.difficulty = tags.getDouble(NBT_DIFFICULTY);
         this.health = tags.getFloat(NBT_HEALTH);
         this.maxHealth = tags.getFloat(NBT_MAX_HEALTH);
         String[] dateParts = tags.getString(NBT_LAST_LOGIN).split("/");
         if (dateParts.length >= 3) {
            try {
               int year = Integer.parseInt(dateParts[0]);
               int month = Integer.parseInt(dateParts[1]) - 1;
               int date = Integer.parseInt(dateParts[2]);
               this.lastTimePlayed.set(year, month, date);
            } catch (NumberFormatException e) {
               ScalingHealth.LOGGER.warn("Could not parse player's last login time.");
               e.printStackTrace();
            }
         }
      }
   }

   /** SilentLib EntityHelper.heal: heal() fires the healing event, setHealth() does not. */
   public static void heal(net.minecraft.world.entity.LivingEntity entity, float healAmount, boolean cancelable) {
      if (cancelable) {
         entity.heal(healAmount);
      } else {
         entity.setHealth(entity.getHealth() + healAmount);
      }
   }
}
