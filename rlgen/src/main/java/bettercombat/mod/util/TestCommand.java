package bettercombat.mod.util;

import bettercombat.mod.handler.EventHandlers;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/**
 * Dev-server testing only (not part of RLCombat): with -Dbettercombatmod.testcommands=true, "rlcombattest <target> <offhand> <n>" makes a
 * fake player with an iron sword (main) and a stone sword (off hand) next to the target hit it n times through Helpers.attackTargetEntityItem
 * (full cooldown each time, target healed and hurt timers cleared between hits) and prints the damage dealt and the crit count.
 */
public class TestCommand {
   private static final GameProfile PROFILE = new GameProfile(UUID.fromString("6c7963e5-7465-7374-0000-0000000000bc"), "BCTester");
   public static int crits;

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      if (!Boolean.getBoolean("bettercombatmod.testcommands")) {
         return;
      }
      NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.CriticalHitEvent e) -> {
         if (e.isCriticalHit() && e.getEntity().getGameProfile() == PROFILE) {
            crits++;
         }
      });
      dispatcher.register(Commands.literal("rlcombattest").requires(s -> s.hasPermission(2))
         .then(Commands.argument("target", EntityArgument.entity())
            .then(Commands.argument("offhand", BoolArgumentType.bool())
               .then(Commands.argument("n", IntegerArgumentType.integer(1))
                  .executes(ctx -> {
                     ServerLevel level = ctx.getSource().getLevel();
                     Entity target = EntityArgument.getEntity(ctx, "target");
                     boolean offhand = BoolArgumentType.getBool(ctx, "offhand");
                     int n = IntegerArgumentType.getInteger(ctx, "n");
                     FakePlayer player = FakePlayerFactory.get(level, PROFILE);
                     player.moveTo(target.getX() + 1.5, target.getY(), target.getZ(), 90.0F, 0.0F);
                     player.setOnGround(true);
                     player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
                     player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.STONE_SWORD));
                     // apply the main-hand item modifiers like the equipment tick does
                     Helpers.addNewModifiers(player, player.getMainHandItem());
                     crits = 0;
                     double total = 0;
                     float min = Float.MAX_VALUE, max = 0;
                     for (int i = 0; i < n; i++) {
                        if (target instanceof LivingEntity le) {
                           le.setHealth(le.getMaxHealth());
                           le.invulnerableTime = 0;
                           le.hurtTime = 0;
                        }
                        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
                        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.STONE_SWORD));
                        EventHandlers.secondHurtTimer(target).setHurtTimerBCM(0);
                        EventHandlers.offhand(player).setOffhandCooldown(0);
                        net.neoforged.fml.util.ObfuscationReflectionHelper.setPrivateValue(LivingEntity.class, player, 1000, "attackStrengthTicker");
                        float before = target instanceof LivingEntity le ? le.getHealth() : 0;
                        Helpers.attackTargetEntityItem(player, target, offhand, 0, 0, 0);
                        float d = target instanceof LivingEntity le ? before - le.getHealth() : 0;
                        total += d;
                        min = Math.min(min, d);
                        max = Math.max(max, d);
                     }
                     int c = crits;
                     double avg = total / n;
                     float fmin = min, fmax = max;
                     int cd = Helpers.getOffhandCooldown(player);
                     ctx.getSource().sendSuccess(() -> Component.literal(String.format("rlcombattest offhand=%s n=%d avg=%.3f min=%.2f max=%.2f crits=%d offhandCooldownTicks=%d mainCooldown=%.2f",
                        offhand, n, avg, fmin, fmax, c, cd, player.getCurrentItemAttackStrengthDelay())), false);
                     return 1;
                  })))));
   }
}
