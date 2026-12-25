package c4.champions.command;

import c4.champions.common.affix.AffixRegistry;
import c4.champions.common.affix.IAffix;
import c4.champions.common.capability.CapabilityChampionship;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.rank.Rank;
import c4.champions.common.rank.RankManager;
import c4.champions.common.util.ChampionHelper;
import com.google.common.collect.Sets;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.Set;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;

/**
 * 1.12 CommandSpawnChampion and CommandSpawnChampionAt: /spawnchampion &lt;entity&gt; &lt;tier&gt; [affixes]... and
 * /spawnchampionat &lt;x&gt; &lt;y&gt; &lt;z&gt; &lt;entity&gt; &lt;tier&gt; [affixes]...
 */
public class CommandSpawnChampion {
   public static void register(CommandDispatcher<CommandSourceStack> d) {
      d.register(Commands.literal("spawnchampion").requires(s -> s.hasPermission(2))
         .then(Commands.argument("args", StringArgumentType.greedyString()).executes(c -> {
            String[] args = StringArgumentType.getString(c, "args").split(" ");
            return spawn(c.getSource(), BlockPos.containing(c.getSource().getPosition()), args, 0);
         })));
      d.register(Commands.literal("spawnchampionat").requires(s -> s.hasPermission(2))
         .then(Commands.argument("args", StringArgumentType.greedyString()).executes(c -> {
            String[] args = StringArgumentType.getString(c, "args").split(" ");
            if (args.length < 5) {
               c.getSource().sendFailure(Component.translatable("champions.commands.spawnchampionat.usage"));
               return 0;
            }
            BlockPos pos = BlockPos.containing(Double.parseDouble(args[0]), Double.parseDouble(args[1]), Double.parseDouble(args[2]));
            return spawn(c.getSource(), pos, args, 3);
         })));
   }

   private static int spawn(CommandSourceStack src, BlockPos blockPos, String[] args, int start) {
      if (args.length < start + 2) {
         src.sendFailure(Component.translatable("champions.commands.spawnchampion.usage"));
         return 0;
      }
      ServerLevel world = src.getLevel();
      ResourceLocation id = ResourceLocation.tryParse(args[start]);
      Entity entity = id == null || !BuiltInRegistries.ENTITY_TYPE.containsKey(id) ? null : BuiltInRegistries.ENTITY_TYPE.get(id).create(world);
      if (!(entity instanceof Mob living)) {
         src.sendFailure(Component.translatable("champions.commands.spawnchampion.entityError", args[start]));
         return 0;
      }
      int tier;
      try {
         tier = Integer.parseInt(args[start + 1]);
      } catch (NumberFormatException e) {
         src.sendFailure(Component.translatable("champions.commands.spawnchampion.tierError", args[start + 1]));
         return 0;
      }
      Set<String> argAffix = Sets.newHashSet();
      for (int i = start + 2; i < args.length; i++) {
         if (AffixRegistry.getAffix(args[i]) == null) {
            src.sendFailure(Component.translatable("champions.commands.spawnchampion.affixError", args[i]));
            return 0;
         }
         argAffix.add(args[i]);
      }
      living.moveTo(blockPos.getX(), blockPos.getY(), blockPos.getZ());
      IChampionship chp = CapabilityChampionship.getChampionship(living);
      if (chp != null) {
         Rank rank = RankManager.getRankForTier(tier);
         chp.setRank(rank);
         if (rank.getTier() > 0) {
            chp.setAffixes(argAffix.isEmpty() ? ChampionHelper.generateAffixes(rank, living) : argAffix);
            chp.setName(ChampionHelper.generateRandomName());
            chp.getRank().applyGrowth(living);
            for (String s : chp.getAffixes()) {
               IAffix affix = AffixRegistry.getAffix(s);
               if (affix != null) {
                  affix.onInitialSpawn(living, chp);
               }
            }
         }
      }
      living.finalizeSpawn(world, world.getCurrentDifficultyAt(blockPos), MobSpawnType.COMMAND, null);
      world.addFreshEntity(living);
      src.sendSuccess(() -> Component.translatable("champions.commands.spawnchampion.success", blockPos.toShortString()), true);
      return 1;
   }
}
