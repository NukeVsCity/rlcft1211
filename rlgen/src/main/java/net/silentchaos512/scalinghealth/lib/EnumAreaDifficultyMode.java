package net.silentchaos512.scalinghealth.lib;

import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.silentchaos512.scalinghealth.ScalingHealth;
import net.silentchaos512.scalinghealth.config.Config;
import net.silentchaos512.scalinghealth.utils.Compat112;
import net.silentchaos512.scalinghealth.utils.SHPlayerDataHandler;
import net.silentchaos512.scalinghealth.world.ScalingHealthSavedData;

/**
 * 1.12 EnumAreaDifficultyMode (RLCraft: SERVER_WIDE, min = max = 1, so every mob near a player in a dimension with players gets
 * difficulty 1). Quirk kept: with no player in the mob's world the difficulty is 0, before clamping.
 */
public enum EnumAreaDifficultyMode {
   WEIGHTED_AVERAGE,
   AVERAGE,
   MIN_LEVEL,
   MAX_LEVEL,
   DISTANCE_FROM_SPAWN,
   DISTANCE_FROM_ORIGIN,
   DISTANCE_AND_TIME,
   SERVER_WIDE;

   public double getAreaDifficulty(Level world, BlockPos pos) {
      return this.getAreaDifficulty(world, pos, true);
   }

   public double getAreaDifficulty(Level world, BlockPos pos, boolean addGroupBonus) {
      return this.getAreaDifficulty(world, pos, addGroupBonus, true);
   }

   public double getAreaDifficulty(Level world, BlockPos pos, boolean addGroupBonus, boolean clampValue) {
      if (!world.isClientSide && !world.getGameRules().getBoolean(ScalingHealth.GAME_RULE_DIFFICULTY)) {
         return 0.0;
      }
      int radius = Config.Difficulty.searchRadius;
      long radiusSquared = radius <= 0 ? Long.MAX_VALUE : (long)(radius * radius);
      radius = radius <= 0 ? Integer.MAX_VALUE : radius;
      List<Player> players = world.players().stream()
         .filter(p -> pos.distToLowCornerSqr(p.getX(), p.getY(), p.getZ()) <= (double)radiusSquared)
         .collect(Collectors.toList());
      if (players.isEmpty()) {
         return 0.0;
      }
      double total = 0.0;
      double ret = 0.0;
      BlockPos origin = BlockPos.ZERO;
      switch (this) {
         case WEIGHTED_AVERAGE:
            int totalWeight = 0;
            for (Player player : players) {
               SHPlayerDataHandler.PlayerData data = SHPlayerDataHandler.get(player);
               if (data != null) {
                  int dx = pos.getX() - (int)player.getX();
                  int dz = pos.getZ() - (int)player.getZ();
                  int distance = (int)Math.sqrt((double)dx * dx + (double)dz * dz);
                  int weight = (radius - distance) / 16 + 1;
                  total += (double)weight * data.getDifficulty();
                  totalWeight += weight;
               }
            }
            ret = totalWeight <= 0 ? 0.0 : total / (double)totalWeight;
            break;
         case AVERAGE:
            for (Player player : players) {
               SHPlayerDataHandler.PlayerData data = SHPlayerDataHandler.get(player);
               if (data != null) {
                  total += data.getDifficulty();
               }
            }
            ret = total / (double)players.size();
            break;
         case MAX_LEVEL:
            double max = 0.0;
            for (Player player : players) {
               SHPlayerDataHandler.PlayerData data = SHPlayerDataHandler.get(player);
               if (data != null) {
                  max = Math.max(data.getDifficulty(), max);
               }
            }
            ret = max;
            break;
         case MIN_LEVEL:
            double min = (double)Config.Difficulty.maxValue;
            for (Player player : players) {
               SHPlayerDataHandler.PlayerData data = SHPlayerDataHandler.get(player);
               if (data != null) {
                  min = Math.min(data.getDifficulty(), min);
               }
            }
            ret = min;
            break;
         case DISTANCE_FROM_SPAWN:
            origin = world.getSharedSpawnPos();
         case DISTANCE_FROM_ORIGIN:
            double ddx = (double)(pos.getX() - origin.getX());
            double ddz = (double)(pos.getZ() - origin.getZ());
            ret = Math.sqrt(ddx * ddx + ddz * ddz) * (double)Config.Difficulty.perBlock;
            break;
         case DISTANCE_AND_TIME:
            double diffFromPlayers = WEIGHTED_AVERAGE.getAreaDifficulty(world, pos, false, false);
            double diffFromDistance = DISTANCE_FROM_SPAWN.getAreaDifficulty(world, pos, false, false);
            ret = diffFromPlayers + diffFromDistance;
            break;
         case SERVER_WIDE:
            ScalingHealthSavedData data = ScalingHealthSavedData.get(world);
            if (data != null) {
               ret = data.difficulty;
            }
      }
      if (clampValue) {
         ret = Mth.clamp(ret, (double)Config.Difficulty.minValue, (double)Config.Difficulty.maxValue);
      }
      if (addGroupBonus) {
         ret *= (double)(1.0F + Config.Difficulty.groupAreaBonus * (float)(players.size() - 1));
      }
      SimpleExpression dimensionFactor = Config.Difficulty.DIMENSION_VALUE_FACTOR.get(Compat112.dimension(world));
      if (dimensionFactor != null) {
         ret = dimensionFactor.apply(ret);
      }
      return ret;
   }
}
