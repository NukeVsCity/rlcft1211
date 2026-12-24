package com.oblivioussp.spartanweaponry.util;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.oblivioussp.spartanweaponry.init.ItemRegistrySW;
import com.oblivioussp.spartanweaponry.item.ItemCrossbow;
import com.oblivioussp.spartanweaponry.item.ItemSwordBase;
import com.oblivioussp.spartanweaponry.item.ItemThrowingWeapon;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;

/**
 * Dev-server testing only (not part of Spartan Weaponry): with -Dspartanweaponry.testcommands=true, "swtest attrs" lists the main hand
 * attack damage / speed / entity reach of every Spartan weapon, "swtest hit <item> <mob>" lets a fake player at full attack strength hit
 * a fresh no-AI mob in front of it with the real attack and prints the damage, "swtest shoot <item> <ticks> <mob>" fires a bow /
 * crossbow / throwing weapon / dagger at a mob 8 blocks away (the result is printed by "swtest status").
 */
public final class TestCommands {
   private static final GameProfile PROFILE = new GameProfile(UUID.fromString("5370a127-616e-7465-7374-000000000001"), "SpartanTester");
   private static TestPlayer player;
   private static LivingEntity lastTarget;
   private static float lastHealth;

   private TestCommands() {
   }

   static class TestPlayer extends FakePlayer {
      TestPlayer(ServerLevel level) {
         super(level, PROFILE);
      }

      void fullStrength() {
         this.attackStrengthTicker = 1000;
      }

      void hold(ItemStack stack) {
         ItemStack old = this.getMainHandItem();
         old.forEachModifier(EquipmentSlot.MAINHAND, (attr, mod) -> {
            AttributeInstance inst = this.getAttribute(attr);
            if (inst != null) {
               inst.removeModifier(mod.id());
            }
         });
         this.setItemInHand(InteractionHand.MAIN_HAND, stack);
         stack.forEachModifier(EquipmentSlot.MAINHAND, (attr, mod) -> {
            AttributeInstance inst = this.getAttribute(attr);
            if (inst != null) {
               inst.addOrReplacePermanentModifier(mod);
            }
         });
      }
   }

   private static TestPlayer player(ServerLevel level, Vec3 pos) {
      if (player == null || player.level() != level || player.isRemoved()) {
         player = new TestPlayer(level);
         level.addNewPlayer(player);
      }
      player.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
      player.setYHeadRot(0.0F);
      return player;
   }

   private static LivingEntity spawnTarget(ServerLevel level, String mob, Vec3 pos) {
      EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(mob));
      LivingEntity e = (LivingEntity)type.create(level);
      e.moveTo(pos.x, pos.y, pos.z, 180.0F, 0.0F);
      if (e instanceof Mob m) {
         m.setNoAi(true);
         m.setPersistenceRequired();
      }
      for (EquipmentSlot s : EquipmentSlot.values()) {
         e.setItemSlot(s, ItemStack.EMPTY);
      }
      level.addFreshEntity(e);
      return e;
   }

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      if (!Boolean.getBoolean("spartanweaponry.testcommands")) {
         return;
      }
      dispatcher.register(Commands.literal("swtest").requires(s -> s.hasPermission(2))
         .then(Commands.literal("attrs").executes(ctx -> {
            ServerLevel level = ctx.getSource().getLevel();
            TestPlayer p = player(level, ctx.getSource().getPosition());
            StringBuilder sb = new StringBuilder();
            for (String name : ItemRegistrySW.BY_NAME.keySet()) {
               Item item = ItemRegistrySW.get(name);
               p.hold(new ItemStack(item));
               sb.append(name).append(' ').append(fmt(p.getAttributeValue(Attributes.ATTACK_DAMAGE))).append(' ')
                  .append(fmt(p.getAttributeValue(Attributes.ATTACK_SPEED))).append(' ').append(fmt(p.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE)))
                  .append(' ').append(new ItemStack(item).getMaxDamage()).append('\n');
            }
            p.hold(ItemStack.EMPTY);
            com.oblivioussp.spartanweaponry.ModSpartanWeaponry.LOG.info("SWTEST attrs\n{}", sb);
            ctx.getSource().sendSuccess(() -> Component.literal("attrs logged"), false);
            return 1;
         }))
         .then(Commands.literal("hit").then(Commands.argument("item", StringArgumentType.word()).then(Commands.argument("mob", StringArgumentType.greedyString())
            .executes(ctx -> {
               ServerLevel level = ctx.getSource().getLevel();
               Vec3 pos = ctx.getSource().getPosition();
               TestPlayer p = player(level, pos);
               p.hold(new ItemStack(ItemRegistrySW.get(StringArgumentType.getString(ctx, "item"))));
               LivingEntity target = spawnTarget(level, StringArgumentType.getString(ctx, "mob"), pos.add(0, 0, 2.0));
               float before = target.getHealth();
               p.fullStrength();
               p.setOnGround(true);
               p.attack(target);
               float after = target.getHealth();
               String msg = String.format("SWTEST hit %s %s: health %.2f -> %.2f damage %.2f", StringArgumentType.getString(ctx, "item"), StringArgumentType.getString(ctx, "mob"),
                  before, after, before - after);
               com.oblivioussp.spartanweaponry.ModSpartanWeaponry.LOG.info(msg);
               target.discard();
               ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
               return 1;
            }))))
         .then(Commands.literal("shoot").then(Commands.argument("item", StringArgumentType.word()).then(Commands.argument("ticks", IntegerArgumentType.integer(0))
            .then(Commands.argument("mob", StringArgumentType.greedyString()).executes(ctx -> {
               ServerLevel level = ctx.getSource().getLevel();
               Vec3 pos = ctx.getSource().getPosition();
               TestPlayer p = player(level, pos);
               ItemStack stack = new ItemStack(ItemRegistrySW.get(StringArgumentType.getString(ctx, "item")));
               if (stack.getItem() instanceof ItemThrowingWeapon tw) {
                  stack = tw.creativeStack();
                  NBTHelper.edit(stack, t -> t.putUUID("UUID", UUID.randomUUID()));
               }
               p.hold(stack);
               p.getInventory().add(new ItemStack(ItemRegistrySW.arrowIron.get(), 16));
               p.getInventory().add(new ItemStack(ItemRegistrySW.bolt.get(), 16));
               lastTarget = spawnTarget(level, StringArgumentType.getString(ctx, "mob"), pos.add(0, 0, 8.0));
               lastHealth = lastTarget.getHealth();
               int ticks = IntegerArgumentType.getInteger(ctx, "ticks");
               if (stack.getItem() instanceof ItemCrossbow cb) {
                  cb.finishUsingItem(stack, level, p);
               }
               p.startUsingItem(InteractionHand.MAIN_HAND);
               stack.getItem().releaseUsing(stack, level, p, stack.getUseDuration(p) - ticks);
               p.stopUsingItem();
               String msg = "shot " + stack.getHoverName().getString() + " charge " + ticks + " target health " + lastHealth;
               ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
               return 1;
            })))))
         .then(Commands.literal("status").executes(ctx -> {
            String msg = lastTarget == null ? "no target" : String.format("SWTEST status target %s health %.2f -> %.2f damage %.2f", lastTarget.getType().toShortString(),
               lastHealth, lastTarget.getHealth(), lastHealth - lastTarget.getHealth());
            com.oblivioussp.spartanweaponry.ModSpartanWeaponry.LOG.info(msg);
            if (lastTarget != null) {
               lastTarget.discard();
               lastTarget = null;
            }
            ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
            return 1;
         })));
   }

   private static String fmt(double d) {
      return String.format("%.3f", d);
   }
}
