package net.silentchaos512.scalinghealth.api;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.silentchaos512.scalinghealth.config.Config;
import net.silentchaos512.scalinghealth.event.BlightHandler;
import net.silentchaos512.scalinghealth.event.DifficultyHandler;
import net.silentchaos512.scalinghealth.utils.SHPlayerDataHandler;

/** 1.12 ScalingHealthAPI */
public final class ScalingHealthAPI {
   private ScalingHealthAPI() {
   }

   public static void spawnWithoutDifficulty(Level world, LivingEntity entity) {
      entity.getPersistentData().putShort(DifficultyHandler.NBT_ENTITY_DIFFICULTY, (short)-1);
      world.addFreshEntity(entity);
   }

   public static double getAreaDifficulty(Level world, BlockPos pos) {
      return Config.Difficulty.AREA_DIFFICULTY_MODE.getAreaDifficulty(world, pos);
   }

   public static double getPlayerDifficulty(Player player) {
      SHPlayerDataHandler.PlayerData data = SHPlayerDataHandler.get(player);
      return data == null ? Double.NaN : data.getDifficulty();
   }

   public static void addPlayerDifficulty(Player player, double amount) {
      SHPlayerDataHandler.PlayerData data = SHPlayerDataHandler.get(player);
      if (data != null) {
         data.incrementDifficulty(amount, false);
      }
   }

   public static double getEntityDifficulty(LivingEntity entity) {
      return entity instanceof Player player
         ? getPlayerDifficulty(player)
         : (double)entity.getPersistentData().getShort(DifficultyHandler.NBT_ENTITY_DIFFICULTY);
   }

   public static boolean isBlight(LivingEntity entity) {
      return BlightHandler.isBlight(entity);
   }
}
