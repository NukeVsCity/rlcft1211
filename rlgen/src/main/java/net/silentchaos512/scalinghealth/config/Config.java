package net.silentchaos512.scalinghealth.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.silentchaos512.scalinghealth.event.DamageScaling;
import net.silentchaos512.scalinghealth.lib.EnumAreaDifficultyMode;
import net.silentchaos512.scalinghealth.lib.EnumHealthModMode;
import net.silentchaos512.scalinghealth.lib.EnumResetTime;
import net.silentchaos512.scalinghealth.lib.SimpleExpression;
import net.silentchaos512.scalinghealth.utils.EntityDifficultyChangeList;
import net.silentchaos512.scalinghealth.utils.EntityMatchList;
import net.silentchaos512.scalinghealth.utils.PlayerMatchList;

/**
 * 1.12 Config (ConfigBaseNew, config/scalinghealth/main.cfg) with the values of RLCraft 2.9.3's main.cfg hard coded. Field names are the
 * 1.12 ones; each comment gives the 1.12 config key.
 */
public class Config {
   /** "Max Health Cap" (main): written into the MAX_HEALTH RangedAttribute's maximum. */
   public static int MAX_HEALTH_CAP = 69420;
   public static int BLIGHT_EQUIPMENT_HIGHEST_COMMON_TIER = 1;
   public static float BLIGHT_EQUIPMENT_TIER_UP_CHANCE = 0.095F;
   public static float BLIGHT_EQUIPMENT_ARMOR_PIECE_CHANCE = 0.5F;
   public static float BLIGHT_EQUIPMENT_HAND_PIECE_CHANCE = 0.5F;
   public static int PET_REGEN_DELAY = 600;
   public static int PACKET_DELAY = 20;
   public static float HEART_CRYSTAL_ORE_VEIN_COUNT = 0.5F;
   public static int HEART_CRYSTAL_ORE_VEIN_SIZE = 4;
   public static int HEART_CRYSTAL_ORE_MIN_HEIGHT = 10;
   public static int HEART_CRYSTAL_ORE_MAX_HEIGHT = 35;
   public static float HEART_CRYSTAL_ORE_EXTRA_VEIN_CAP = 3.0F;
   public static float HEART_CRYSTAL_ORE_EXTRA_VEIN_RATE = 0.5F;
   public static int HEART_CRYSTAL_ORE_QUANTITY_DROPPED = 1;
   public static boolean MORPHEUS_OVERRIDE = true;

   public static final class Client {
      public static boolean enableWitSupport = true;

      public static final class Difficulty {
         public static boolean renderMeter = false;
         public static boolean renderMeterAlways = false;
         public static int meterDisplayTime = 160;
         public static int meterPosX = 5;
         public static int meterPosY = -30;
         public static boolean warnWhenSleeping = true;
         public static String sleepMessageOverride = "";
      }

      public static final class Hearts {
         /** "Custom Heart Rendering" is false in RLCraft: the vanilla heart rows are drawn (HeartDisplayHandler not ported). */
         public static boolean customHeartRendering = false;
         public static boolean replaceVanillaRow = false;
      }
   }

   public static final class Debug {
      public static boolean debugMode = false;
      public static boolean debugOverlay = false;
      public static boolean logSpawns = false;
      public static boolean logPlayerDamage = false;
   }

   public static final class Difficulty {
      public static float forSleeping = 0.0F;
      public static float groupAreaBonus = 0.0F;
      public static float idleMulti = 0.0F;
      public static float lostOnDeath = 0.0F;
      public static float maxValue = 1.0F;
      public static float minValue = 1.0F;
      public static float perBlightKill = 0.0F;
      public static float perBossKill = 0.0F;
      public static float perBlock = 0.0F;
      public static float perHostileKill = 0.0F;
      public static float perPassiveKill = 0.0F;
      public static float perSecond = 0.0F;
      public static int searchRadius = 0;
      public static float startValue = 0.0F;
      public static boolean statsConsumeDifficulty = false;
      public static final Map<String, Integer> DIFFICULTY_BY_GAME_STAGES = new HashMap<>();
      public static PlayerMatchList DIFFICULTY_EXEMPT_PLAYERS = new PlayerMatchList();
      public static EntityDifficultyChangeList DIFFICULTY_PER_KILL_BY_MOB = new EntityDifficultyChangeList();
      /** Keys are 1.12 dimension ids (0 overworld, -1 nether, 1 end); empty in RLCraft. */
      public static Map<Integer, Float> DIMENSION_INCREASE_MULTIPLIER = new HashMap<>();
      public static Map<Integer, SimpleExpression> DIMENSION_VALUE_FACTOR = new HashMap<>();
      public static EnumAreaDifficultyMode AREA_DIFFICULTY_MODE = EnumAreaDifficultyMode.SERVER_WIDE;
      public static EnumResetTime DIFFFICULTY_RESET_TIME = EnumResetTime.NONE;
      public static boolean DIFFICULTY_LUNAR_MULTIPLIERS_ENABLED = false;
      public static float[] DIFFICULTY_LUNAR_MULTIPLIERS = {1.5F, 1.3F, 1.2F, 1.0F, 0.8F, 1.0F, 1.2F, 1.3F};
   }

   public static final class FakePlayer {
      public static boolean generateHearts = false;
      public static boolean haveDifficulty = false;
   }

   public static final class Items {
      public static float cursedHeartChange = 0.0F;
      public static float enchantedHeartChange = 0.0F;
      public static boolean healingItemFireEvent = true;

      public static final class Heart {
         public static int blightMin = 2;
         public static int blightMax = 8;
         public static int bossMin = 8;
         public static int bossMax = 16;
         public static float chanceHostile = 0.01F;
         public static float chancePassive = 0.001F;
         public static boolean dropShardsInstead = true;
         public static boolean healingEvent = true;
         public static int healthRestored = 0;
         public static boolean increaseHealth = true;
         public static int xpCost = 1;
      }
   }

   public static final class Mob {
      public static float damageMultiplier = 0.0F;
      public static float maxDamageBoost = 0.0F;
      public static float hostilePotionChance = 0.0F;
      public static float passivePotionChance = 0.0F;
      public static float xpBoost = 0.0F;
      public static EntityMatchList damageBonusBlacklist = new EntityMatchList();

      public static final class Blight {
         public static boolean blacklistBosses = false;
         public static boolean blacklistHostiles = false;
         public static boolean blacklistPassives = true;
         public static boolean blightAlways = false;
         public static float chanceMultiplier = 0.005F;
         public static boolean fixedBlightChance = false;
         public static float difficultyMultiplier = 20.0F;
         public static boolean fireRidesBlight = false;
         public static boolean fireResist = true;
         public static boolean immuneToSuffocation = true;
         public static boolean invisibility = false;
         public static boolean notifyOnDeath = true;
         public static int potionDuration = 6000;
         public static int speedAmp = 4;
         public static int strengthAmp = 2;
         public static boolean superchargeCreepers = true;
         public static float xpMultiplier = 40.0F;
         public static EntityMatchList blightAllList = new EntityMatchList();
         public static EntityMatchList blacklist = EntityMatchList.of("minecraft:villager", "minecolonies:citizen");
      }

      public static final class Health {
         public static boolean allowBoss = true;
         public static boolean allowPeaceful = true;
         public static boolean allowHostile = true;
         public static float hostileHealthMultiplier = 1.0F;
         public static float peacefulHealthMultiplier = 0.0F;
         public static EnumHealthModMode healthScalingMode = EnumHealthModMode.ADD;
         public static List<Integer> dimensionBlacklist = new ArrayList<>();
         public static EntityMatchList mobBlacklist = new EntityMatchList();
      }
   }

   public static final class Player {
      public static final class BonusRegen {
         public static boolean enabled = true;
         public static boolean scaleWithMaxHealth = true;
         public static int minFood = 0;
         public static int maxFood = 20;
         public static int minHealth = 0;
         public static int maxHealth = 6;
         public static int initialDelay = 400;
         public static int delay = 100;
         public static float exhaustion = 0.0F;
      }

      public static final class Health {
         public static boolean allowModify = true;
         public static int startingHealth = 20;
         public static int maxHealth = 40;
         public static int minHealth = 12;
         public static int lostOnDeath = 0;
         public static EnumResetTime resetTime = EnumResetTime.NONE;
         public static Map<Integer, Integer> byXP = new HashMap<>();
      }
   }

   /** 1.12 Config.load: the parts that are not plain fields ("Scale By Source" and the damage scaling options). */
   public static void init() {
      DamageScaling.INSTANCE.loadConfig();
   }
}
