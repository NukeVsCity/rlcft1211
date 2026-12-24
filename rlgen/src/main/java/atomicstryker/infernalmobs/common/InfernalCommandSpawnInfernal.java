package atomicstryker.infernalmobs.common;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** 1.12 InfernalCommandSpawnInfernal: /spawninfernal x y z ENTCLASS X spawns an Infernal Mob of class ENTCLASS at x, y, z with Modifiers X */
public class InfernalCommandSpawnInfernal {
   public static void register(CommandDispatcher<CommandSourceStack> d) {
      d.register(Commands.literal("spawninfernal").requires(s -> s.hasPermission(2))
         .then(Commands.argument("args", StringArgumentType.greedyString()).executes(c -> {
            String[] args = StringArgumentType.getString(c, "args").split(" ");
            CommandSourceStack src = c.getSource();
            if (args.length < 5) {
               src.sendFailure(Component.literal("Invalid Usage of SpawnInfernal command, too few arguments"));
               return 0;
            }
            BlockPos here = BlockPos.containing(src.getPosition());
            int x = args[0].equals("~") ? here.getX() : Integer.parseInt(args[0]);
            int y = args[1].equals("~") ? here.getY() : Integer.parseInt(args[1]);
            int z = args[2].equals("~") ? here.getZ() : Integer.parseInt(args[2]);
            String modifier = args[4];
            for (int i = 5; i < args.length; i++) {
               modifier = modifier + " " + args[i];
            }
            EntityType<?> type = null;
            for (ResourceLocation rsl : BuiltInRegistries.ENTITY_TYPE.keySet()) {
               if (rsl.getPath().contains(args[3])) {
                  type = BuiltInRegistries.ENTITY_TYPE.get(rsl);
                  break;
               }
            }
            if (type == null) {
               src.sendFailure(Component.literal("Invalid SpawnInfernal command, no Entity containing [" + args[3] + "] known"));
               return 0;
            }
            ServerLevel level = src.getLevel();
            Entity instance = type.create(level);
            if (!(instance instanceof Mob mob)) {
               src.sendFailure(Component.literal("Invalid SpawnInfernal command, resulting entity not EntityLiving"));
               return 0;
            }
            mob.setPos(x + 0.5, y + 0.5, z + 0.5);
            level.addFreshEntity(mob);
            InfernalMobsCore.proxy.getRareMobs().remove(mob);
            InfernalMobsCore.instance().addEntityModifiersByString(mob, modifier);
            MobModifier mod = InfernalMobsCore.getMobModifiers(mob);
            if (mod == null) {
               src.sendFailure(Component.literal("Error adding Infernal Modifier " + modifier + " to mob " + mob));
               return 0;
            }
            InfernalMobsCore.LOGGER.info("{} spawned: {} at [{}|{}|{}]", src.getTextName(), mod.getLinkedModNameUntranslated(), x, y, z);
            return 1;
         })));
   }
}
