package net.silentchaos512.scalinghealth.scoreboard;

import java.lang.reflect.Method;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ScoreAccess;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import net.silentchaos512.scalinghealth.ScalingHealth;

/** 1.12 SHScoreCriteria: the "scalinghealth:difficulty" scoreboard criterion (player difficulty as integer). */
public class SHScoreCriteria {
   public static ObjectiveCriteria difficulty;

   /** new ScoreCriteria(name) registered itself in 1.12; the 1.21 registerCustom is private. */
   public static void init() {
      try {
         Method m = ObjectiveCriteria.class.getDeclaredMethod("registerCustom", String.class);
         m.setAccessible(true);
         difficulty = (ObjectiveCriteria)m.invoke(null, "scalinghealth:difficulty");
      } catch (ReflectiveOperationException | RuntimeException e) {
         ScalingHealth.LOGGER.warn("Could not register the scalinghealth:difficulty score criterion: " + e);
      }
   }

   public static void updateScore(Player player, int amount) {
      if (difficulty == null || player.level().isClientSide) {
         return;
      }
      Scoreboard scoreboard = player.getScoreboard();
      scoreboard.forAllObjectives(difficulty, player, (ScoreAccess score) -> score.set(amount));
   }
}
