package lumien.bloodmoon.server;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.HashSet;
import java.util.Set;
import lumien.bloodmoon.config.BloodmoonConfig;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.monster.Enemy;

/** 1.12 CommandBloodmoon: /bloodmoon <force|stop|entitynames> (op level 2). */
public class CommandBloodmoon {
   private static final SimpleCommandExceptionType NOT_LOADED = new SimpleCommandExceptionType(Component.translatable("text.bloodmoon.commandError"));

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(Commands.literal("bloodmoon").requires(s -> s.hasPermission(2))
         .then(Commands.literal("force").executes(ctx -> {
            handler().force();
            ctx.getSource().sendSystemMessage(Component.translatable("text.bloodmoon.force"));
            return 1;
         }))
         .then(Commands.literal("stop").executes(ctx -> {
            handler().stop();
            ctx.getSource().sendSystemMessage(Component.translatable("text.bloodmoon.stop"));
            return 1;
         }))
         .then(Commands.literal("entitynames").executes(ctx -> {
            handler();
            Entity senderEntity = ctx.getSource().getEntityOrException();
            Set<String> names = new HashSet<>();
            for (Entity e : senderEntity.level().getEntities(senderEntity, senderEntity.getBoundingBox().inflate(10.0, 10.0, 10.0), EntitySelector.NO_SPECTATORS)) {
               if (e instanceof Enemy) {
                  names.add(BloodmoonConfig.getEntityName(e.getType()));
               }
            }
            ctx.getSource().sendSystemMessage(Component.translatable("text.bloodmoon.entity"));
            for (String s : names) {
               ctx.getSource().sendSystemMessage(Component.literal(" - " + s));
            }
            return 1;
         })));
   }

   private static BloodmoonHandler handler() throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      if (BloodmoonHandler.INSTANCE == null) {
         throw NOT_LOADED.create();
      }
      return BloodmoonHandler.INSTANCE;
   }
}
