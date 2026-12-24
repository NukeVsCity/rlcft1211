package net.silentchaos512.scalinghealth.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.silentchaos512.scalinghealth.ScalingHealth;
import net.silentchaos512.scalinghealth.api.ScalingHealthAPI;
import net.silentchaos512.scalinghealth.event.BlightHandler;
import net.silentchaos512.scalinghealth.event.DifficultyHandler;
import net.silentchaos512.scalinghealth.network.NetworkHandler;
import net.silentchaos512.scalinghealth.utils.ModifierHandler;

/** 1.12 CommandRecalculate: /sh_recalculate re-rolls difficulty, blight and stats of every loaded non-player entity in the world. */
public class CommandRecalculate {
   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(Commands.literal("sh_recalculate").requires(s -> s.hasPermission(2)).executes(ctx -> {
         int processed = recalculateAllEntities(ctx.getSource().getLevel());
         ScalingHealth.LOGGER.info("Recalculated difficulty for {} entities, see details above", processed);
         ctx.getSource().sendSystemMessage(Component.translatable("command.scalinghealth.recalculate.result", processed));
         return processed;
      }));
   }

   private static int recalculateAllEntities(ServerLevel world) {
      int processed = 0;
      java.util.List<LivingEntity> list = new java.util.ArrayList<>();
      for (Entity e : world.getAllEntities()) {
         if (e instanceof LivingEntity living && !(e instanceof Player)) {
            list.add(living);
         }
      }
      for (LivingEntity entity : list) {
         boolean oldBlightFlag = BlightHandler.isBlight(entity);
         double oldDifficulty = ScalingHealthAPI.getEntityDifficulty(entity);
         double oldMaxHealth = ModifierHandler.getHealthModifier(entity);
         double oldAttackDamage = ModifierHandler.getDamageModifier(entity);
         BlightHandler.markBlight(entity, false);
         entity.removeAllEffects();
         if (DifficultyHandler.INSTANCE.recalculate(entity)) {
            processed++;
            boolean newBlightFlag = BlightHandler.isBlight(entity);
            if (oldBlightFlag != newBlightFlag) {
               NetworkHandler.sendToAllAround(new NetworkHandler.MessageMarkBlight(entity, newBlightFlag), entity, 128.0);
            }
            ScalingHealth.LOGGER.info("Recalculate {}: blight {} -> {}; difficulty {} -> {}; max health {} -> {}; attack damage {} -> {}",
               entity.getName().getString(), oldBlightFlag, newBlightFlag, oldDifficulty, ScalingHealthAPI.getEntityDifficulty(entity), oldMaxHealth,
               ModifierHandler.getHealthModifier(entity), oldAttackDamage, ModifierHandler.getDamageModifier(entity));
         }
      }
      return processed;
   }
}
