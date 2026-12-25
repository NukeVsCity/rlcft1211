package c4.champions.command;

import c4.champions.common.capability.CapabilityChampionship;
import c4.champions.common.capability.IChampionship;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/**
 * Dev-server test command (only with -Dchampions.testcommands=true): /championstest roll &lt;type&gt; &lt;n&gt; &lt;natural|spawner&gt;,
 * /championstest info (the champions near the source), /championstest hits &lt;entity id of a champion&gt; &lt;n&gt; (n melee hits on a
 * villager), /championstest hurt &lt;n&gt; (a villager hits the nearest champion n times), /championstest loot &lt;tier&gt;.
 */
public class ChampionsTestCommand {
   private static void say(CommandSourceStack s, String msg) {
      s.sendSuccess(() -> Component.literal(msg), false);
      c4.champions.Champions.logger.info("[championstest] {}", msg);
   }

   public static void register(CommandDispatcher<CommandSourceStack> d) {
      d.register(Commands.literal("championstest").requires(s -> s.hasPermission(2))
         .then(Commands.literal("roll").then(Commands.argument("type", ResourceLocationArgument.id()).then(Commands.argument("n", IntegerArgumentType.integer(1))
            .then(Commands.argument("how", StringArgumentType.word()).executes(c -> roll(c.getSource(), BuiltInRegistries.ENTITY_TYPE.get(
               ResourceLocationArgument.getId(c, "type")), IntegerArgumentType.getInteger(c, "n"), StringArgumentType.getString(c, "how")))))))
         .then(Commands.literal("ranksim").then(Commands.argument("n", IntegerArgumentType.integer(1)).executes(c -> {
            Mob z = EntityType.ZOMBIE.create(c.getSource().getLevel());
            TreeMap<Integer, Integer> t = new TreeMap<>();
            for (int i = 0; i < IntegerArgumentType.getInteger(c, "n"); i++) {
               t.merge(c4.champions.common.util.ChampionHelper.generateRank(z).getTier(), 1, Integer::sum);
            }
            say(c.getSource(), "ranks " + c4.champions.common.rank.RankManager.getRanks().keySet() + " simulated tiers " + t);
            return 1;
         })))
         .then(Commands.literal("target").executes(c -> {
            for (Mob champ : near(c.getSource())) {
               Mob villager = EntityType.VILLAGER.create(c.getSource().getLevel());
               villager.moveTo(champ.getX() + 6, champ.getY(), champ.getZ());
               villager.setNoAi(true);
               villager.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0);
               villager.setHealth(1000.0F);
               villager.addTag("ctarget");
               c.getSource().getLevel().addFreshEntity(villager);
               champ.setTarget(villager);
               say(c.getSource(), champ.getId() + " targets villager " + villager.getId());
            }
            return 1;
         }))
         .then(Commands.literal("status").executes(c -> {
            for (Mob v : c.getSource().getLevel().getEntitiesOfClass(Mob.class, new AABB(BlockPos.containing(c.getSource().getPosition())).inflate(16),
                  m -> m.getTags().contains("ctarget"))) {
               say(c.getSource(), "villager " + v.getId() + " hp " + v.getHealth() + " effects "
                  + v.getActiveEffectsMap().keySet().stream().map(h -> h.unwrapKey().get().location().toString()).toList() + " fire " + v.getRemainingFireTicks());
            }
            for (Entity e : c.getSource().getLevel().getEntities((Entity)null, new AABB(BlockPos.containing(c.getSource().getPosition())).inflate(16),
                  e -> e.getType().builtInRegistryHolder().key().location().getNamespace().equals("champions")
                     || e instanceof net.minecraft.world.entity.AreaEffectCloud || e instanceof net.minecraft.world.entity.monster.Silverfish)) {
               say(c.getSource(), "  entity " + EntityType.getKey(e.getType()) + " at " + e.blockPosition());
            }
            return 1;
         }))
         .then(Commands.literal("info").executes(c -> info(c.getSource())))
         .then(Commands.literal("hits").then(Commands.argument("n", IntegerArgumentType.integer(1)).executes(c -> hits(c.getSource(), IntegerArgumentType.getInteger(c, "n")))))
         .then(Commands.literal("hurt").then(Commands.argument("n", IntegerArgumentType.integer(1)).executes(c -> hurt(c.getSource(), IntegerArgumentType.getInteger(c, "n")))))
         .then(Commands.literal("loot").executes(c -> loot(c.getSource()))));
   }

   private static String describe(Mob m) {
      IChampionship chp = CapabilityChampionship.getChampionship(m);
      String base = EntityType.getKey(m.getType()) + " hp " + m.getHealth() + "/" + m.getMaxHealth() + " atk "
         + (m.getAttribute(Attributes.ATTACK_DAMAGE) == null ? "-" : m.getAttributeValue(Attributes.ATTACK_DAMAGE)) + " armor "
         + m.getAttributeValue(Attributes.ARMOR) + " tough " + m.getAttributeValue(Attributes.ARMOR_TOUGHNESS) + " kb "
         + m.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) + " speed " + m.getAttributeValue(Attributes.MOVEMENT_SPEED);
      if (chp == null || chp.getRank() == null) {
         return base + " (no rank)";
      }
      return base + " tier " + chp.getRank().getTier() + " name '" + chp.getName() + "' affixes " + chp.getAffixes() + " effects "
         + m.getActiveEffectsMap().keySet().stream().map(h -> h.unwrapKey().get().location().getPath()).toList() + " fireImmune " + m.fireImmune();
   }

   private static List<Mob> near(CommandSourceStack s) {
      return s.getLevel().getEntitiesOfClass(Mob.class, new AABB(BlockPos.containing(s.getPosition())).inflate(6),
         m -> CapabilityChampionship.getChampionship(m) != null && CapabilityChampionship.getChampionship(m).getRank() != null
            && CapabilityChampionship.getChampionship(m).getRank().getTier() > 0);
   }

   private static int roll(CommandSourceStack s, EntityType<?> type, int n, String how) {
      ServerLevel level = s.getLevel();
      BlockPos pos = BlockPos.containing(s.getPosition());
      TreeMap<Integer, Integer> tiers = new TreeMap<>();
      TreeMap<String, Integer> affixes = new TreeMap<>();
      List<Entity> spawned = new ArrayList<>();
      for (int i = 0; i < n; i++) {
         Entity e = type.spawn(level, pos, how.equals("spawner") ? MobSpawnType.SPAWNER : MobSpawnType.NATURAL);
         if (e == null) {
            continue;
         }
         spawned.add(e);
         if (e instanceof Mob m) {
            IChampionship chp = CapabilityChampionship.getChampionship(m);
            int t = chp == null || chp.getRank() == null ? -1 : chp.getRank().getTier();
            tiers.merge(t, 1, Integer::sum);
            if (chp != null && t > 0) {
               for (String a : chp.getAffixes()) {
                  affixes.merge(a, 1, Integer::sum);
               }
               if (t >= 4 && tiers.get(t) == 1) {
                  say(s, "example: " + describe(m));
               }
            }
         }
      }
      spawned.forEach(Entity::discard);
      say(s, EntityType.getKey(type) + " x" + spawned.size() + " (" + how + "): tiers " + tiers + " affixes " + affixes);
      return 1;
   }

   private static int info(CommandSourceStack s) {
      for (Mob m : near(s)) {
         say(s, m.getId() + ": " + describe(m));
      }
      return 1;
   }

   private static int hits(CommandSourceStack s, int n) {
      ServerLevel level = s.getLevel();
      for (Mob champ : near(s)) {
         Mob villager = EntityType.VILLAGER.create(level);
         villager.moveTo(champ.getX() + 1, champ.getY(), champ.getZ());
         level.addFreshEntity(villager);
         villager.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0);
         StringBuilder b = new StringBuilder();
         float dmg = 0;
         for (int i = 0; i < n; i++) {
            villager.invulnerableTime = 0;
            villager.setHealth(villager.getMaxHealth());
            float before = villager.getHealth();
            champ.doHurtTarget(villager);
            dmg += before - villager.getHealth();
         }
         b.append("avg dmg ").append(dmg / n).append(" effects ")
            .append(villager.getActiveEffectsMap().keySet().stream().map(h -> h.unwrapKey().get().location().toString()).toList())
            .append(" fire ").append(villager.getRemainingFireTicks()).append(" motion ").append(villager.getDeltaMovement());
         say(s, champ.getId() + " " + CapabilityChampionship.getChampionship(champ).getAffixes() + " x" + n + " hits on a villager: " + b);
         villager.discard();
      }
      return 1;
   }

   private static int hurt(CommandSourceStack s, int n) {
      ServerLevel level = s.getLevel();
      for (Mob champ : near(s)) {
         Mob villager = EntityType.VILLAGER.create(level);
         villager.moveTo(champ.getX() + 1, champ.getY(), champ.getZ());
         level.addFreshEntity(villager);
         float vb = villager.getHealth();
         int cancelled = 0;
         float taken = 0;
         for (int i = 0; i < n; i++) {
            champ.invulnerableTime = 0;
            float hb = champ.getHealth();
            boolean ok = champ.hurt(level.damageSources().mobAttack(villager), 4.0F);
            if (!ok) {
               cancelled++;
            }
            taken += hb - champ.getHealth();
            if (champ.isDeadOrDying()) {
               break;
            }
         }
         say(s, champ.getId() + " " + CapabilityChampionship.getChampionship(champ).getAffixes() + " hit " + n + "x for 4 by a villager: cancelled " + cancelled
            + ", champion lost " + taken + " (now " + champ.getHealth() + "), villager hp " + vb + " -> " + villager.getHealth());
         villager.discard();
      }
      return 1;
   }

   private static int loot(CommandSourceStack s) {
      ServerLevel level = s.getLevel();
      for (Mob champ : near(s)) {
         int tier = CapabilityChampionship.getChampionship(champ).getRank().getTier();
         AABB box = champ.getBoundingBox().inflate(4);
         level.getEntitiesOfClass(ItemEntity.class, box).forEach(Entity::discard);
         champ.invulnerableTime = 0;
         champ.hurt(level.damageSources().playerAttack(FakePlayerFactory.getMinecraft(level)), 100000.0F);
         StringBuilder b = new StringBuilder();
         for (ItemEntity it : level.getEntitiesOfClass(ItemEntity.class, box)) {
            b.append(it.getItem().getCount()).append("x").append(BuiltInRegistries.ITEM.getKey(it.getItem().getItem()));
            var ench = it.getItem().get(DataComponents.STORED_ENCHANTMENTS);
            if (ench == null || ench.isEmpty()) {
               ench = it.getItem().get(DataComponents.ENCHANTMENTS);
            }
            if (ench != null && !ench.isEmpty()) {
               b.append(ench.entrySet().stream().map(e -> e.getKey().unwrapKey().get().location().getPath() + " " + e.getIntValue()).toList());
            }
            b.append(" ");
            it.discard();
         }
         say(s, "tier " + tier + " champion killed by a fake player, dead=" + champ.isDeadOrDying() + ", drops: " + b);
      }
      return 1;
   }
}
