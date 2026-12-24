package atomicstryker.infernalmobs.common;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** 1.12 InfernalCommandFindEntityClass: /feclass X lists the registered entity names containing X */
public class InfernalCommandFindEntityClass {
   public static void register(CommandDispatcher<CommandSourceStack> d) {
      d.register(Commands.literal("feclass").requires(s -> s.hasPermission(2))
         .then(Commands.argument("name", StringArgumentType.greedyString()).executes(c -> {
            String classname = StringArgumentType.getString(c, "name");
            String result = "Found Entity classes: ";
            boolean found = false;
            for (ResourceLocation rsl : BuiltInRegistries.ENTITY_TYPE.keySet()) {
               String entclass = rsl.getPath();
               if (entclass.toLowerCase().contains(classname.toLowerCase())) {
                  result = result + (found ? ", " : "") + entclass;
                  found = true;
               }
            }
            if (!found) {
               result = result + "Nothing found.";
            }
            String r = result;
            c.getSource().sendSuccess(() -> Component.literal(r), false);
            InfernalMobsCore.LOGGER.info("{}: {}", c.getSource().getTextName(), result);
            return 1;
         })));
   }
}
