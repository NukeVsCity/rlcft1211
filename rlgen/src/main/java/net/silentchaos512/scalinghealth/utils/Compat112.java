package net.silentchaos512.scalinghealth.utils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.level.Level;

/** 1.12 helpers that have no 1.21 method: Entity.isNonBoss, EntityList.getKey / getEntityString. */
public final class Compat112 {
   private Compat112() {
   }

   /** 1.12 Entity.isNonBoss: false for EntityWither, EntityDragon and Lycanites bosses (BaseCreatureEntity overrides it). */
   public static boolean isNonBoss(Entity entity) {
      if (entity instanceof com.lycanitesmobs.core.entity.BaseCreatureEntity creature) {
         return creature.isNonBoss();
      }
      return !(entity instanceof WitherBoss) && !(entity instanceof EnderDragon);
   }

   /** EntityList.getKey(entity).toString(), or null for entities without a registry name (players). */
   public static String id(Entity entity) {
      ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
      return key == null ? null : key.toString();
   }

   /** EntityList.getEntityString: the 1.12 registration name; for these lists the registry path is the closest 1.21 value. */
   public static String idOld(Entity entity) {
      ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
      return key == null ? null : key.getPath();
   }

   /** 1.12 dimension id: overworld 0, nether -1, end 1; other dimensions get a value no 1.12 config can name. */
   public static int dimension(Level level) {
      if (level.dimension() == Level.OVERWORLD) {
         return 0;
      } else if (level.dimension() == Level.NETHER) {
         return -1;
      } else if (level.dimension() == Level.END) {
         return 1;
      }
      return Integer.MIN_VALUE;
   }
}
