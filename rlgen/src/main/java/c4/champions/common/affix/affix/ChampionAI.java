package c4.champions.common.affix.affix;

import java.util.EnumSet;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * 1.12 EntityAIBase as used by the affix tasks (no mutex bits), added with {@code entity.tasks.addTask(priority, task)}: a 1.21 goal
 * with no flags that runs while shouldExecute holds and updates every tick.
 */
public abstract class ChampionAI {
   public abstract boolean shouldExecute();

   public boolean shouldContinueExecuting() {
      return this.shouldExecute();
   }

   public void startExecuting() {
   }

   public void resetTask() {
   }

   public void updateTask() {
   }

   public static void addTask(Mob mob, int priority, ChampionAI task) {
      mob.goalSelector.addGoal(priority, new Wrapper(task));
   }

   public static final class Wrapper extends Goal {
      public final ChampionAI task;

      Wrapper(ChampionAI task) {
         this.task = task;
         this.setFlags(EnumSet.noneOf(Goal.Flag.class));
      }

      @Override
      public boolean canUse() {
         return this.task.shouldExecute();
      }

      @Override
      public boolean canContinueToUse() {
         return this.task.shouldContinueExecuting();
      }

      @Override
      public void start() {
         this.task.startExecuting();
      }

      @Override
      public void stop() {
         this.task.resetTask();
      }

      @Override
      public boolean requiresUpdateEveryTick() {
         return true;
      }

      @Override
      public void tick() {
         this.task.updateTask();
      }
   }
}
