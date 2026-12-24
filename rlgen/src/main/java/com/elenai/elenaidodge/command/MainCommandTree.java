package com.elenai.elenaidodge.command;

import com.elenai.elenaidodge.ElenaiDodge;
import com.elenai.elenaidodge.capability.DodgeCapabilities;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.function.BiFunction;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** 1.12 MainCommandTree: /elenaidodge enable|disable|toggle|enable_airborne|disable_airborne|toggle_airborne <player> (permission 0) */
public class MainCommandTree {
   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("elenaidodge");
      root.then(sub("enable", (c, p) -> { c.enabled = true; return "Enabled Elenai Dodge for "; }));
      root.then(sub("disable", (c, p) -> { c.enabled = false; return "Disabled Elenai Dodge for "; }));
      root.then(sub("toggle", (c, p) -> { c.enabled = !c.enabled; return "Toggled Elenai Dodge for "; }));
      root.then(sub("enable_airborne", (c, p) -> { c.airborne = true; return "Enabled dodging whilst airborne for "; }));
      root.then(sub("disable_airborne", (c, p) -> { c.airborne = false; return "Disabled dodging whilst airborne for "; }));
      root.then(sub("toggle_airborne", (c, p) -> { c.airborne = !c.airborne; return "Toggled dodging whilst airborne for "; }));
      dispatcher.register(root);
   }

   private static LiteralArgumentBuilder<CommandSourceStack> sub(String name, BiFunction<DodgeCapabilities, ServerPlayer, String> action) {
      return Commands.literal(name)
         .executes(ctx -> {
            ctx.getSource().sendFailure(Component.literal("/elenaidodge " + name + " <player>"));
            return 0;
         })
         .then(Commands.argument("player", EntityArgument.player()).executes(ctx -> {
            ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
            String msg = action.apply(ElenaiDodge.caps(target), target);
            ctx.getSource().sendSuccess(() -> Component.literal(msg + target.getName().getString() + "!").withStyle(ChatFormatting.GREEN), false);
            return 1;
         }));
   }
}
