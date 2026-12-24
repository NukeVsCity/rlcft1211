package lumien.bloodmoon.config;

import java.util.HashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

/** 1.12 BloodmoonConfig (@Config "bloodmoon") with RLCraft 2.9.3's bloodmoon.cfg values. */
public class BloodmoonConfig {
   public static BloodmoonConfig.General GENERAL = new BloodmoonConfig.General();
   public static BloodmoonConfig.Appearance APPEARANCE = new BloodmoonConfig.Appearance();
   public static BloodmoonConfig.Schedule SCHEDULE = new BloodmoonConfig.Schedule();
   public static BloodmoonConfig.Spawning SPAWNING = new BloodmoonConfig.Spawning();
   static HashMap<EntityType<?>, String> classToEntityNameMap = new HashMap<>();

   public static boolean canSpawn(EntityType<?> entityClass) {
      if (SPAWNING.SPAWN_WHITELIST.length == 0) {
         if (SPAWNING.SPAWN_BLACKLIST.length == 0) {
            return true;
         }
         String entityName = classToEntityNameMap.computeIfAbsent(entityClass, BloodmoonConfig::getEntityName);
         for (String s : SPAWNING.SPAWN_BLACKLIST) {
            if (s.equals(entityName)) {
               return false;
            }
         }
         return true;
      }
      String entityName = classToEntityNameMap.computeIfAbsent(entityClass, BloodmoonConfig::getEntityName);
      for (String s : SPAWNING.SPAWN_WHITELIST) {
         if (s.equals(entityName)) {
            return true;
         }
      }
      return false;
   }

   /** EntityList.getTranslationName(key): the 1.12 entity name ("Skeleton"); the 1.21 registry path is the closest. */
   public static String getEntityName(EntityType<?> entityClass) {
      return BuiltInRegistries.ENTITY_TYPE.getKey(entityClass).getPath();
   }

   public static class Appearance {
      public boolean RED_MOON = true;
      public boolean RED_SKY = true;
      public boolean RED_LIGHT = true;
      public boolean BLACK_FOG = false;
   }

   public static class General {
      public boolean NO_SLEEP = true;
      public boolean VANISH = true;
      public boolean RESPECT_GAMERULE = true;
      public boolean SEND_MESSAGE = true;
   }

   public static class Schedule {
      public double CHANCE = 0.01;
      public boolean FULLMOON = false;
      public int NTH_NIGHT = 0;
   }

   public static class Spawning {
      public int SPAWN_SPEED = 4;
      public int SPAWN_LIMIT_MULT = 3;
      public int SPAWN_RANGE = 2;
      public int SPAWN_DISTANCE = 24;
      public String[] SPAWN_WHITELIST = new String[0];
      public String[] SPAWN_BLACKLIST = new String[0];
   }
}
