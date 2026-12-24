package com.elenai.elenaidodge.effects;

import com.elenai.elenaidodge.ElenaiDodge;
import com.elenai.elenaidodge.ModConfig;
import com.elenai.elenaidodge.capability.DodgeCapabilities;
import com.elenai.elenaidodge.network.Messages;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.network.PacketDistributor;

/** 1.12 ServerDodgeEffects (patron tier is always 0: the cloud particles) */
public class ServerDodgeEffects {
   public static void run(ServerPlayer player) {
      player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.8F, 4.0F);
      DodgeCapabilities caps = ElenaiDodge.caps(player);
      caps.invincibility = ModConfig.common.balance.invincibilityTicks;
      caps.particles = 10;
      if (!player.isCreative() && !player.isSpectator()) {
         player.causeFoodExhaustion((float)ModConfig.common.balance.exhaustion);
      }
      if (ModConfig.common.misc.particles) {
         Messages.CParticle msg = new Messages.CParticle(0, player.getX(), player.getY(), player.getZ());
         PacketDistributor.sendToPlayer(player, msg);
         PacketDistributor.sendToPlayersTrackingEntity(player, msg);
      }
   }
}
