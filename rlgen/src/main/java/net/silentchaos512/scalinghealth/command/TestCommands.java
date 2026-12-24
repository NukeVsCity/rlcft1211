package net.silentchaos512.scalinghealth.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.scalinghealth.ScalingHealth;
import net.silentchaos512.scalinghealth.api.ScalingHealthAPI;
import net.silentchaos512.scalinghealth.config.Config;
import net.silentchaos512.scalinghealth.event.BlightHandler;
import net.silentchaos512.scalinghealth.event.DifficultyHandler;
import net.silentchaos512.scalinghealth.init.ModItems;
import net.silentchaos512.scalinghealth.utils.ModifierHandler;

/**
 * Dev testing only (not part of Scaling Health): with -Dscalinghealth.testcommands=true, "shtest mobs <radius>" logs every mob's
 * difficulty, blight flag and health/damage modifiers; "shtest blight <radius>" re-rolls nearby mobs as forced blights;
 * "shtest useheart" makes the executing player use a heart container; "shtest bm" counts monsters spawned by the blood moon.
 */
public class TestCommands {
   private static float lastHp = -1.0F;

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      if (!Boolean.getBoolean("scalinghealth.testcommands")) {
         return;
      }
      dispatcher.register(Commands.literal("shtest").requires(s -> s.hasPermission(2))
         .then(Commands.literal("mobs").then(Commands.argument("radius", IntegerArgumentType.integer(1)).executes(ctx -> {
            int r = IntegerArgumentType.getInteger(ctx, "radius");
            ServerLevel level = ctx.getSource().getLevel();
            int n = 0;
            for (Entity e : level.getAllEntities()) {
               if (e instanceof Mob mob && e.position().distanceTo(ctx.getSource().getPosition()) <= r) {
                  String line = String.format("SHTEST mob %s hostile=%s diff=%d blight=%s base=%.1f max=%.2f hp=%.2f hmod=%.3f dmod=%.3f atk=%s",
                     net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()), e instanceof Enemy,
                     (int)ScalingHealthAPI.getEntityDifficulty(mob), BlightHandler.isBlight(mob),
                     mob.getAttribute(Attributes.MAX_HEALTH).getBaseValue(), mob.getMaxHealth(), mob.getHealth(), ModifierHandler.getHealthModifier(mob),
                     ModifierHandler.getDamageModifier(mob), mob.getAttribute(Attributes.ATTACK_DAMAGE) == null ? "-"
                        : String.format("%.2f", mob.getAttributeValue(Attributes.ATTACK_DAMAGE)));
                  ScalingHealth.LOGGER.info(line);
                  n++;
               }
            }
            int fn = n;
            ctx.getSource().sendSuccess(() -> Component.literal("SHTEST logged " + fn + " mobs; area difficulty "
               + ScalingHealthAPI.getAreaDifficulty(level, net.minecraft.core.BlockPos.containing(ctx.getSource().getPosition()))), false);
            return n;
         })))
         .then(Commands.literal("blight").then(Commands.argument("radius", IntegerArgumentType.integer(1)).executes(ctx -> {
            int r = IntegerArgumentType.getInteger(ctx, "radius");
            boolean old = Config.Mob.Blight.blightAlways;
            Config.Mob.Blight.blightAlways = true;
            int n = 0;
            for (Entity e : ctx.getSource().getLevel().getAllEntities()) {
               if (e instanceof Mob mob && mob.isAlive() && e instanceof Enemy && e.position().distanceTo(ctx.getSource().getPosition()) <= r) {
                  BlightHandler.markBlight(mob, false);
                  if (DifficultyHandler.INSTANCE.recalculate(mob)) {
                     n++;
                  }
               }
            }
            Config.Mob.Blight.blightAlways = old;
            int fn = n;
            ctx.getSource().sendSuccess(() -> Component.literal("SHTEST blighted " + fn), false);
            return n;
         })))
         .then(Commands.literal("useheart").executes(ctx -> {
            ServerPlayer player = ctx.getSource().getPlayerOrException();
            float before = player.getMaxHealth();
            int lvl = player.experienceLevel;
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.heart.get()));
            ModItems.heart.get().use(player.level(), player, InteractionHand.MAIN_HAND);
            String line = String.format("SHTEST useheart max %.1f -> %.1f, xp level %d -> %d, health %.1f", before, player.getMaxHealth(), lvl,
               player.experienceLevel, player.getHealth());
            ScalingHealth.LOGGER.info(line);
            ctx.getSource().sendSuccess(() -> Component.literal(line), false);
            return 1;
         }))
         .then(Commands.literal("items").then(Commands.argument("radius", IntegerArgumentType.integer(1)).executes(ctx -> {
            int r = IntegerArgumentType.getInteger(ctx, "radius");
            int xp = 0;
            StringBuilder sb = new StringBuilder("SHTEST items:");
            for (Entity e : ctx.getSource().getLevel().getAllEntities()) {
               if (e.position().distanceTo(ctx.getSource().getPosition()) <= r) {
                  if (e instanceof net.minecraft.world.entity.item.ItemEntity item) {
                     sb.append(' ').append(item.getItem().getCount()).append('x').append(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item.getItem().getItem()));
                  } else if (e instanceof net.minecraft.world.entity.ExperienceOrb orb) {
                     xp += orb.getValue();
                  }
               }
            }
            sb.append(" xp=").append(xp);
            ScalingHealth.LOGGER.info(sb.toString());
            ctx.getSource().sendSuccess(() -> Component.literal(sb.toString()), false);
            return 1;
         })))
         .then(Commands.literal("hp").executes(ctx -> {
            ServerPlayer player = ctx.getSource().getPlayerOrException();
            if (player.getHealth() != lastHp) {
               lastHp = player.getHealth();
               ScalingHealth.LOGGER.info("SHTEST hp t={} health={} food={} max={}", player.level().getGameTime(), player.getHealth(),
                  player.getFoodData().getFoodLevel(), player.getMaxHealth());
            }
            return 1;
         }))
         .then(Commands.literal("bm").executes(ctx -> {
            int bm = 0;
            int monsters = 0;
            for (Entity e : ctx.getSource().getLevel().getAllEntities()) {
               if (e instanceof Enemy && e instanceof LivingEntity) {
                  monsters++;
                  if (e.getPersistentData().getBoolean("bloodmoonSpawned")) {
                     bm++;
                  }
               }
            }
            String line = "SHTEST bloodmoon active=" + (lumien.bloodmoon.server.BloodmoonHandler.INSTANCE != null
               && lumien.bloodmoon.server.BloodmoonHandler.INSTANCE.isBloodmoonActive()) + " monsters=" + monsters + " bloodmoonSpawned=" + bm
               + " time=" + ctx.getSource().getLevel().getDayTime() % 24000L;
            ScalingHealth.LOGGER.info(line);
            ctx.getSource().sendSuccess(() -> Component.literal(line), false);
            return bm;
         })));
   }
}
