package net.silentchaos512.scalinghealth.command;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.level.Level;
import net.silentchaos512.scalinghealth.config.Config;
import net.silentchaos512.scalinghealth.utils.SHPlayerDataHandler;
import net.silentchaos512.scalinghealth.world.ScalingHealthSavedData;

/** 1.12 CommandScalingHealth: /scalinghealth <difficulty|health|world_difficulty> <get|set|add|sub> [value] [player] (op level 2). */
public class CommandScalingHealth {
   private static final String NUMFORMAT = "%.2f";

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(Commands.literal("scalinghealth").requires(s -> s.hasPermission(2))
         .executes(ctx -> execute(ctx.getSource(), new String[0]))
         .then(Commands.argument("args", StringArgumentType.greedyString())
            .suggests((ctx, b) -> {
               String[] a = b.getRemaining().split(" ", -1);
               String base = b.getRemaining().substring(0, b.getRemaining().length() - a[a.length - 1].length());
               List<String> opts = a.length == 1 ? List.of("difficulty", "health", "world_difficulty") : a.length == 2 ? List.of("get", "set", "add", "sub")
                  : List.copyOf(ctx.getSource().getOnlinePlayerNames());
               for (String o : opts) {
                  if (o.startsWith(a[a.length - 1])) {
                     b.suggest(base + o);
                  }
               }
               return b.buildFuture();
            })
            .executes(ctx -> execute(ctx.getSource(), StringArgumentType.getString(ctx, "args").trim().split("\\s+")))));
   }

   private static String getUsage() {
      return ChatFormatting.RED + "Usage: /scalinghealth <difficulty|health|world_difficulty> <get|set|add|sub> [value] [player]";
   }

   private static int execute(CommandSourceStack sender, String[] args) throws CommandSyntaxException {
      if (args.length == 1 && "config_reload".equals(args[0])) {
         sender.sendSystemMessage(Component.literal("Attempting to reload config, check log for details"));
      } else if (args.length < 2) {
         tell(sender, getUsage(), false);
      } else {
         String command = args[0];
         SubCommand subCommand = SubCommand.fromArg(args[1]);
         boolean isGet = subCommand == SubCommand.GET;
         if (subCommand != null && (isGet || args.length >= 3)) {
            double value;
            try {
               value = isGet ? -1.0 : Double.parseDouble(args[2]);
            } catch (NumberFormatException e) {
               sender.sendFailure(Component.translatable("commands.generic.num.invalid", args[2]));
               return 0;
            }
            Collection<ServerPlayer> targets = getTargetPlayers(sender, isGet, args);
            if ("difficulty".equals(command)) {
               executeDifficulty(sender, subCommand, value, targets);
            } else if ("health".equals(command)) {
               executeHealth(sender, subCommand, value, targets);
            } else if ("world_difficulty".equals(command)) {
               executeWorldDifficulty(sender, subCommand, value, sender.getLevel());
            } else {
               tell(sender, getUsage(), false);
            }
         } else {
            tell(sender, getUsage(), false);
         }
      }
      return 1;
   }

   private static Collection<ServerPlayer> getTargetPlayers(CommandSourceStack sender, boolean isGet, String[] args) throws CommandSyntaxException {
      int index = isGet ? 2 : 3;
      if (args.length < index + 1) {
         return ImmutableList.of(sender.getPlayerOrException());
      }
      return EntityArgument.players().parse(new StringReader(args[index])).findPlayers(sender);
   }

   private static void executeDifficulty(CommandSourceStack sender, @Nonnull SubCommand subCommand, double value, Collection<ServerPlayer> targets) {
      for (ServerPlayer player : targets) {
         SHPlayerDataHandler.PlayerData data = SHPlayerDataHandler.get(player);
         if (data == null) {
            tell(sender, "Player data is null for " + player.getName().getString(), false);
         } else if (subCommand == SubCommand.GET) {
            tell(sender, "showDifficulty", true, player.getName().getString(), String.format(NUMFORMAT, data.getDifficulty()),
               String.format(NUMFORMAT, Config.Difficulty.maxValue));
         } else {
            double current = data.getDifficulty();
            double toSet = getValueToSet(subCommand, value, current);
            double min = getMinValue(subCommand, current, (double)Config.Difficulty.minValue, (double)Config.Difficulty.maxValue);
            double max = getMaxValue(subCommand, current, (double)Config.Difficulty.minValue, (double)Config.Difficulty.maxValue);
            if (!checkBounds(value, min, max)) {
               tell(sender, ChatFormatting.RED, "outOfBounds", true, String.format(NUMFORMAT, min), String.format(NUMFORMAT, max));
               return;
            }
            data.setDifficulty(toSet);
            tell(sender, "setDifficulty", true, player.getName().getString(), String.format(NUMFORMAT, toSet));
         }
      }
   }

   private static void executeWorldDifficulty(CommandSourceStack sender, @Nonnull SubCommand subCommand, double value, Level world) {
      ScalingHealthSavedData data = ScalingHealthSavedData.get(world);
      if (subCommand == SubCommand.GET) {
         tell(sender, "showWorldDifficulty", true, String.format(NUMFORMAT, data.difficulty), String.format(NUMFORMAT, Config.Difficulty.maxValue));
      } else {
         double current = data.difficulty;
         double toSet = getValueToSet(subCommand, value, current);
         double min = getMinValue(subCommand, current, (double)Config.Difficulty.minValue, (double)Config.Difficulty.maxValue);
         double max = getMaxValue(subCommand, current, (double)Config.Difficulty.minValue, (double)Config.Difficulty.maxValue);
         if (!checkBounds(value, min, max)) {
            tell(sender, ChatFormatting.RED, "outOfBounds", true, String.format(NUMFORMAT, min), String.format(NUMFORMAT, max));
            return;
         }
         data.difficulty = toSet;
         data.markDirty();
         tell(sender, "setWorldDifficulty", true, String.format(NUMFORMAT, toSet));
      }
   }

   private static void executeHealth(CommandSourceStack sender, @Nonnull SubCommand subCommand, double value, Collection<ServerPlayer> targets) {
      for (ServerPlayer player : targets) {
         SHPlayerDataHandler.PlayerData data = SHPlayerDataHandler.get(player);
         if (data == null) {
            tell(sender, "Player data is null for " + player.getName().getString(), false);
         } else if (subCommand == SubCommand.GET) {
            float current = player.getHealth();
            float max = player.getMaxHealth();
            float modValue = data.getMaxHealth() - (float)Config.Player.Health.startingHealth;
            String strMod = (modValue >= 0.0F ? "+" : "") + modValue;
            tell(sender, "showHealth", true, player.getName().getString(), String.format(NUMFORMAT, current), String.format(NUMFORMAT, max), strMod);
         } else {
            double current = (double)data.getMaxHealth();
            double toSet = getValueToSet(subCommand, value, current);
            double hardMax = (double)Config.Player.Health.maxHealth;
            hardMax = (double)((int)(hardMax <= 0.0 ? ((RangedAttribute)Attributes.MAX_HEALTH.value()).sanitizeValue(2.147483647E9) : hardMax));
            double min = getMinValue(subCommand, current, 2.0, hardMax);
            double max = getMaxValue(subCommand, current, 2.0, hardMax);
            if (!checkBounds(value, min, max)) {
               tell(sender, ChatFormatting.RED, "outOfBounds", true, min, max);
               return;
            }
            float toHeal = (float)(toSet - current);
            data.setMaxHealth((float)toSet);
            if (toHeal > 0.0F) {
               player.heal(toHeal);
            }
            // 1.12 passed the double to a %d lang string; it showed the raw format, the value is shown here
            tell(sender, "setHealth", true, player.getName().getString(), (int)toSet);
         }
      }
   }

   private static double getValueToSet(SubCommand subCommand, double value, double current) {
      double toSet = value;
      if (subCommand == SubCommand.ADD) {
         toSet = current + value;
      } else if (subCommand == SubCommand.SUB) {
         toSet = current - value;
      }
      return toSet;
   }

   private static double getMinValue(SubCommand subCommand, double current, double min, double max) {
      if (subCommand == SubCommand.ADD) {
         return min - current;
      }
      return subCommand == SubCommand.SUB ? current - max : min;
   }

   private static double getMaxValue(SubCommand subCommand, double current, double min, double max) {
      if (subCommand == SubCommand.ADD) {
         return max - current;
      }
      return subCommand == SubCommand.SUB ? current - min : max;
   }

   private static boolean checkBounds(double value, double min, double max) {
      return !(value < min) && !(value > max);
   }

   private static void tell(CommandSourceStack sender, String key, boolean fromLocalizationFile, Object... args) {
      tell(sender, ChatFormatting.RESET, key, fromLocalizationFile, args);
   }

   private static void tell(CommandSourceStack sender, ChatFormatting format, String key, boolean fromLocalizationFile, Object... args) {
      if (fromLocalizationFile) {
         sender.sendSystemMessage(Component.literal(String.valueOf(format)).append(Component.translatable("command.scalinghealth." + key, args)));
      } else {
         // 1.12 quirk kept: the plain message is prefixed with "command.scalinghealth."
         sender.sendSystemMessage(Component.literal(format + String.format("command.scalinghealth." + key, args)));
      }
   }

   enum SubCommand {
      GET,
      SET,
      ADD,
      SUB;

      @Nullable
      static SubCommand fromArg(String arg) {
         for (SubCommand val : values()) {
            if (val.name().equalsIgnoreCase(arg)) {
               return val;
            }
         }
         return null;
      }
   }
}
