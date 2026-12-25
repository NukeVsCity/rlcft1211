package atomicstryker.infernalmobs.common;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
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
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/**
 * Dev-server test command (only with -Dinfernalmobs.testcommands=true): /infernaltest roll <type> <n> spawns n mobs, counts rare mobs by
 * modifier count and removes them; /infernaltest effects <mods...> checks a few modifiers on a villager; /infernaltest loot <mods...>
 * kills an infernal zombie by a fake player and counts the drops.
 */
public class InfernalTestCommand {
   private static void say(CommandSourceStack s, String msg) {
      s.sendSuccess(() -> Component.literal(msg), false);
      InfernalMobsCore.LOGGER.info("[infernaltest] {}", msg);
   }

   public static void register(CommandDispatcher<CommandSourceStack> d) {
      d.register(Commands.literal("infernaltest").requires(s -> s.hasPermission(2))
         .then(Commands.literal("roll").then(Commands.argument("type", net.minecraft.commands.arguments.ResourceLocationArgument.id()).then(Commands.argument("n", IntegerArgumentType.integer(1))
            .executes(c -> roll(c.getSource(), net.minecraft.commands.arguments.ResourceLocationArgument.getId(c, "type").toString(), IntegerArgumentType.getInteger(c, "n"))))))
         .then(Commands.literal("effects").then(Commands.argument("mods", StringArgumentType.greedyString())
            .executes(c -> effects(c.getSource(), StringArgumentType.getString(c, "mods")))))
         .then(Commands.literal("loot").then(Commands.argument("mods", StringArgumentType.greedyString())
            .executes(c -> loot(c.getSource(), StringArgumentType.getString(c, "mods"))))));
   }

   private static int roll(CommandSourceStack s, String typeName, int n) {
      ServerLevel level = s.getLevel();
      EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(typeName));
      BlockPos pos = BlockPos.containing(s.getPosition());
      TreeMap<Integer, Integer> sizes = new TreeMap<>();
      int rare = 0;
      int rareClass = 0;
      int ultraClass = 0;
      int infernalClass = 0;
      List<Entity> spawned = new ArrayList<>();
      for (int i = 0; i < n; i++) {
         Entity e = type.spawn(level, pos, MobSpawnType.COMMAND);
         if (e == null) {
            continue;
         }
         spawned.add(e);
         if (e instanceof LivingEntity l) {
            MobModifier mod = InfernalMobsCore.getMobModifiers(l);
            if (mod != null) {
               rare++;
               int size = mod.getModSize();
               sizes.merge(size, 1, Integer::sum);
               if (size <= 5) {
                  rareClass++;
               } else if (size <= 10) {
                  ultraClass++;
               } else {
                  infernalClass++;
               }
            }
         }
      }
      spawned.forEach(Entity::discard);
      say(s, String.format("%s x%d: elites %d (%.2f%%), Rare %d Ultra %d Infernal %d, modifier counts %s", typeName, spawned.size(), rare,
         100.0 * rare / Math.max(1, spawned.size()), rareClass, ultraClass, infernalClass, sizes));
      return 1;
   }

   private static Mob infernal(ServerLevel level, BlockPos pos, String mods) {
      Mob mob = EntityType.ZOMBIE.create(level);
      mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
      level.addFreshEntity(mob);
      InfernalMobsCore.proxy.getRareMobs().remove(mob);
      mob.getPersistentData().remove(InfernalMobsCore.instance().getNBTTag());
      InfernalMobsCore.instance().addEntityModifiersByString(mob, mods);
      return mob;
   }

   private static int effects(CommandSourceStack s, String mods) {
      ServerLevel level = s.getLevel();
      BlockPos pos = BlockPos.containing(s.getPosition());
      Mob mob = infernal(level, pos, mods);
      MobModifier mod = InfernalMobsCore.getMobModifiers(mob);
      say(s, "infernal zombie: " + (mod == null ? "none" : mod.getLinkedModNameUntranslated()) + " hp " + mob.getHealth() + "/" + mob.getMaxHealth());
      Mob villager = EntityType.VILLAGER.create(level);
      villager.moveTo(pos.getX() + 1.5, pos.getY(), pos.getZ() + 0.5);
      level.addFreshEntity(villager);
      float vBefore = villager.getHealth();
      boolean hit = mob.doHurtTarget(villager);
      say(s, "zombie hits villager: " + hit + " villager hp " + vBefore + " -> " + villager.getHealth() + " effects " + villager.getActiveEffectsMap().keySet()
         + " onFire " + villager.getRemainingFireTicks());
      villager.removeAllEffects();
      villager.clearFire();
      villager.setHealth(villager.getMaxHealth());
      villager.invulnerableTime = 0;
      float mBefore = mob.getHealth();
      float vb = villager.getHealth();
      mob.invulnerableTime = 0;
      mob.hurt(level.damageSources().mobAttack(villager), 8.0F);
      say(s, "villager hits zombie for 8: zombie hp " + mBefore + " -> " + mob.getHealth() + " (max " + mob.getMaxHealth() + "), villager hp " + vb + " -> "
         + villager.getHealth() + " effects " + villager.getActiveEffectsMap().keySet() + " onFire " + villager.getRemainingFireTicks()
         + " zombie at " + mob.blockPosition());
      mob.discard();
      villager.discard();
      return 1;
   }

   private static int loot(CommandSourceStack s, String mods) {
      ServerLevel level = s.getLevel();
      BlockPos pos = BlockPos.containing(s.getPosition());
      AABB box = new AABB(pos).inflate(8);
      level.getEntitiesOfClass(ItemEntity.class, box).forEach(Entity::discard);
      Mob mob = infernal(level, pos, mods);
      FakePlayer fp = FakePlayerFactory.getMinecraft(level);
      mob.hurt(level.damageSources().playerAttack(fp), 10000.0F);
      List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, box);
      StringBuilder b = new StringBuilder();
      for (ItemEntity it : items) {
         b.append(it.getItem().getCount()).append("x").append(BuiltInRegistries.ITEM.getKey(it.getItem().getItem())).append(it.getItem().isEnchanted() ? "(ench)" : "")
            .append(it.getItem().getComponents().get(net.minecraft.core.component.DataComponents.STORED_ENCHANTMENTS) != null ? "(book)" : "").append(" ");
      }
      say(s, "killed " + mods + " (" + InfernalMobsCore.getMobModifiers(mob) + ") dead=" + mob.isDeadOrDying() + " drops: " + b);
      items.forEach(Entity::discard);
      return 1;
   }
}
