package net.silentchaos512.scalinghealth.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nonnull;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import net.silentchaos512.scalinghealth.config.Config;

/** 1.12 EntityDifficultyChangeList ("Difficulty Per Kill By Mob"; empty in RLCraft). */
public class EntityDifficultyChangeList {
   private final Map<String, EntityDifficultyChangeList.DifficultyChanges> map = new HashMap<>();

   @Nonnull
   public EntityDifficultyChangeList.DifficultyChanges get(Entity entity) {
      String id = Compat112.id(entity);
      if (id == null) {
         return this.defaultValues(entity);
      }
      String idOld = Compat112.idOld(entity);
      for (Entry<String, EntityDifficultyChangeList.DifficultyChanges> entry : this.map.entrySet()) {
         String key = entry.getKey();
         if (key.equalsIgnoreCase(id) || key.equalsIgnoreCase(idOld) || key.equalsIgnoreCase("minecraft:" + id)) {
            return entry.getValue();
         }
      }
      return this.defaultValues(entity);
   }

   public void put(String entityId, float onStandardKill, float onBlightKill) {
      this.map.put(entityId, new EntityDifficultyChangeList.DifficultyChanges(onStandardKill, onBlightKill));
   }

   public void clear() {
      this.map.clear();
   }

   public EntityDifficultyChangeList.DifficultyChanges defaultValues(Entity entity) {
      boolean isBoss = !Compat112.isNonBoss(entity);
      return new EntityDifficultyChangeList.DifficultyChanges(
         isBoss ? Config.Difficulty.perBossKill : (entity instanceof Enemy ? Config.Difficulty.perHostileKill : Config.Difficulty.perPassiveKill),
         Config.Difficulty.perBlightKill + (isBoss ? Config.Difficulty.perBossKill : 0.0F)
      );
   }

   public static class DifficultyChanges {
      public final float onStandardKill;
      public final float onBlightKill;

      public DifficultyChanges(float standard, float blight) {
         this.onStandardKill = standard;
         this.onBlightKill = blight;
      }
   }
}
