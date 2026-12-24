package c4.champions.common.config;

/** 1.12 ConfigHandler with RLCraft 2.9.3's champions.cfg values (where they differ from the defaults: noted). */
public class ConfigHandler {
   public static boolean hideEffects = false;
   public static boolean championSpawners = false;
   public static PermissionMode dimensionPermission = PermissionMode.BLACKLIST;
   public static String[] dimensionList = new String[0];
   public static PermissionMode mobPermission = PermissionMode.BLACKLIST;
   /** RLCraft: aether_legacy:sun_spirit, artifacts:mimic (neither exists, so 1.12 logged them as invalid and the list stayed empty) */
   public static String[] mobList = new String[]{"aether_legacy:sun_spirit", "artifacts:mimic"};
   public static String[] championsList = new String[0];
   public static LootSource lootSource = LootSource.LOOT_TABLE;
   public static String[] lootDrops = new String[0];
   public static boolean lootScaling = false;
   public static boolean lootFake = true;
   /** RLCraft */
   public static String[] championNames = new String[]{"POG", "Grognak"};
   /** RLCraft */
   public static String[] championNameSuffixes = new String[]{"Poggers", "Explosions"};
   public static int beaconRange = 64;
   /** RLCraft: 5 */
   public static int deathMessageTier = 5;
   public static Client client = new Client();
   public static Growth growth = new Growth();
   public static Affix affix = new Affix();
   public static ScalingHealth scalingHealth = new ScalingHealth();

   public static class Affix {
      public int abilityRange = 0;
      public Adaptable adaptable = new Adaptable();
      public Arctic arctic = new Arctic();
      public Cinder cinder = new Cinder();
      public Dampening dampening = new Dampening();
      public Desecrator desecrator = new Desecrator();
      public Hasty hasty = new Hasty();
      public Infested infested = new Infested();
      public Jailer jailer = new Jailer();
      public Knockback knockback = new Knockback();
      public Lively lively = new Lively();
      public Molten molten = new Molten();
      public Plagued plagued = new Plagued();
      public Reflecting reflecting = new Reflecting();
      public Scrapper scrapper = new Scrapper();
      public Vortex vortex = new Vortex();

      public static class Adaptable {
         public double damageReductionIncrement = 0.15;
         public double maxDamageReduction = 0.9;
      }

      public static class Arctic {
         public int attackInterval = 20;
      }

      public static class Cinder {
         public int attackInterval = 20;
      }

      public static class Dampening {
         public double damageReduction = 0.8;
      }

      public static class Desecrator {
         public int attackInterval = 60;
         public int activationTicks = 20;
         public double cloudRadius = 4.0;
         public int cloudDuration = 200;
      }

      public static class Hasty {
         public double movementBonus = 0.25;
      }

      public static class Infested {
         public int silverfishAmount = 2;
         public int silverfishInterval = 60;
         public double silverfishPerHealth = 0.5;
         public int silverfishTotal = 20;
      }

      public static class Jailer {
         public double chance = 0.2;
      }

      public static class Knockback {
         public double multiplier = 5.0;
      }

      public static class Lively {
         public double healAmount = 1.0;
         public double passiveMultiplier = 5.0;
         public int cooldown = 3;
      }

      public static class Molten {
         public boolean waterResistant = false;
      }

      public static class Plagued {
         public int duration = 300;
         public String infectPotion = "minecraft:poison";
         public int infectDuration = 200;
         public int infectPower = 1;
         public int infectRange = 3;
      }

      public static class Reflecting {
         public double minimumPerc = 0.1;
         /** RLCraft: 0.5 */
         public double maximumPerc = 0.5;
         public double maxDamage = 100.0;
         public boolean killingBlow = true;
      }

      public static class Scrapper {
         public double chance = 0.4;
      }

      public static class Vortex {
         public double strength = 0.05;
      }
   }

   public static class Client {
      public String[] colors = new String[0];
      public int xOffset = 0;
      public int yOffset = 0;
      public int healthVisibility = 50;
      public boolean nameVisibility = true;
   }

   public static class Growth {
      /** RLCraft: 0.5 */
      public double health = 0.5;
      public double attackDamage = 0.5;
      /** RLCraft: 1.0 */
      public double armor = 1.0;
      /** RLCraft: 0.5 */
      public double armorToughness = 0.5;
      public double knockbackResist = 0.05;
      public double exp = 1.0;
      public int creeperStrength = 2;
   }

   public enum LootSource {
      LOOT_TABLE,
      CONFIG,
      BOTH
   }

   public enum PermissionMode {
      BLACKLIST,
      WHITELIST
   }

   public static class ScalingHealth {
      public String[] spawnModifiers = new String[0];
   }
}
