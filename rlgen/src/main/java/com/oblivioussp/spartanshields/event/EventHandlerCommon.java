package com.oblivioussp.spartanshields.event;

import com.oblivioussp.spartanshields.item.IDamageShield;
import com.oblivioussp.spartanshields.item.ItemShieldBase;
import com.oblivioussp.spartanweaponry.util.EnchHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** 1.12 EventHandlerCommon (LivingAttackEvent -> LivingIncomingDamageEvent: the same point, before the shield blocks). */
public final class EventHandlerCommon {
   public static final ResourceKey<Enchantment> SPIKES = EnchHelper.key("spartanshields:spikes");

   private EventHandlerCommon() {
   }

   @SubscribeEvent
   public static void attackEvent(LivingIncomingDamageEvent ev) {
      float damage = ev.getAmount();
      if (ev.getEntity() instanceof Player player && !player.level().isClientSide) {
         ItemStack activeStack = player.getUseItem();
         if (!activeStack.isEmpty() && activeStack.getItem() instanceof ItemShieldBase && ev.getSource().getDirectEntity() != null) {
            int spikes = EnchHelper.level(activeStack, SPIKES);
            if (spikes > 0) {
               onUserAttackedSpikes(player, ev.getSource().getEntity(), spikes);
            }
            if (damage >= 3.0F && !activeStack.isEmpty() && activeStack.getItem() instanceof IDamageShield ds) {
               ds.damageShield(activeStack, player, ev.getSource().getDirectEntity(), damage);
            }
         }
      }
   }

   /** 1.12 EnchantmentSpikes.onUserAttacked: 20% per level to hit the attacker with thorns damage (2, or 2 + rand(level - 1)) for 9 durability, else 3 */
   private static void onUserAttackedSpikes(LivingEntity user, Entity attacker, int level) {
      RandomSource random = user.getRandom();
      ItemStack itemStack = user.getUseItem();
      EquipmentSlot slot = user.getUsedItemHand() == net.minecraft.world.InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
      if (shouldHit(level, random)) {
         if (attacker != null) {
            attacker.hurt(user.damageSources().thorns(user), (float)getDamage(level, random));
         }
         itemStack.hurtAndBreak(9, user, slot);
      } else {
         itemStack.hurtAndBreak(3, user, slot);
      }
   }

   public static boolean shouldHit(int level, RandomSource rnd) {
      return level > 0 && rnd.nextFloat() < 0.2F * (float)level;
   }

   public static int getDamage(int level, RandomSource rnd) {
      return level == 1 ? 2 : 2 + rnd.nextInt(level - 1);
   }
}
