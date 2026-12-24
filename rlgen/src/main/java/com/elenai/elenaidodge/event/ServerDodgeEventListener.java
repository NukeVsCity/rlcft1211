package com.elenai.elenaidodge.event;

import com.elenai.elenaidodge.ElenaiDodge;
import com.elenai.elenaidodge.ModConfig;
import com.elenai.elenaidodge.api.DodgeEvent;
import com.elenai.elenaidodge.init.PotionInit;
import com.elenai.elenaidodge.network.Messages;
import com.elenai.elenaidodge.util.Utils;
import com.elenai.elenaidodge.util.WeightTier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** 1.12 ServerDodgeEventListener: everything that can stop or scale a dodge */
public class ServerDodgeEventListener {
   @SubscribeEvent
   public void onServerDodge(DodgeEvent.ServerDodgeEvent event) {
      Player player = event.getPlayer();
      if (ModConfig.common.weights.enable) {
         WeightTier weightTier = Utils.getWeightTier(player);
         event.setForce(weightTier.getForce());
         PacketDistributor.sendToPlayer((ServerPlayer)player, new Messages.CUpdateCooldown(Utils.getWeightTier(player).getCooldown()));
      }
      if (!player.onGround() && !ModConfig.common.balance.enableWhilstAirborne && !player.hasEffect(PotionInit.SKYSTRIDE_EFFECT)
         && !ElenaiDodge.caps(player).airborne) {
         event.setCanceled(true);
      }
      if (!ElenaiDodge.caps(player).enabled) {
         event.setCanceled(true);
      }
      if (player.hasEffect(PotionInit.SLUGGISH_EFFECT)) {
         event.setCanceled(true);
      }
      if (ModConfig.common.balance.requiresPotion && !player.hasEffect(PotionInit.CAN_DODGE_EFFECT)) {
         event.setCanceled(true);
      }
      if (player.getFoodData().getFoodLevel() <= ModConfig.common.balance.hunger) {
         event.setCanceled(true);
      }
      if (player.isShiftKeyDown() && !ModConfig.common.balance.enableWhilstSneaking) {
         event.setCanceled(true);
      }
      if (player.isBlocking() && !ModConfig.common.balance.enableWhilstBlocking) {
         event.setCanceled(true);
      }
      if (player.isPassenger()) {
         event.setCanceled(true);
      }
      if (!player.isCreative() && !player.isSpectator() && event.getCooldown() > 0) {
         event.setCanceled(true);
      }
      for (String i : ModConfig.common.balance.potions) {
         for (MobEffectInstance p : player.getActiveEffects()) {
            if (p.getEffect().unwrapKey().map(k -> k.location().equals(ResourceLocation.tryParse(i))).orElse(false)) {
               event.setCanceled(true);
            }
         }
      }
      MobEffectInstance slowness = player.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
      if (slowness != null) {
         event.setForce(event.getForce() / (double)(slowness.getAmplifier() + 2));
         if (slowness.getAmplifier() > 5) {
            event.setCanceled(true);
         }
      }
      if (player.level().dimension() == Level.NETHER && ModConfig.common.misc.nether) {
         event.setForce(event.getForce() * 1.25);
      }
      if (player.level().dimension() == Level.END && ModConfig.common.misc.end) {
         event.setForce(event.getForce() / 1.25);
      }
      MobEffectInstance forceful = player.getEffect(PotionInit.FORCEFUL_EFFECT);
      if (forceful != null) {
         event.setForce(event.getForce() + ((double)forceful.getAmplifier() + 0.3) / 2.0);
      }
      MobEffectInstance feeble = player.getEffect(PotionInit.FEEBLE_EFFECT);
      if (feeble != null) {
         event.setForce(event.getForce() / (double)(feeble.getAmplifier() + 2));
      }
      if (event.getForce() <= 0.0) {
         event.setCanceled(true);
      }
   }
}
