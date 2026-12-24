package com.elenai.elenaidodge.effects;

import com.elenai.elenaidodge.ElenaiDodge;
import com.elenai.elenaidodge.ModConfig;
import com.elenai.elenaidodge.capability.DodgeCapabilities;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/** 1.12 ServerLedgeGrabEffects */
public class ServerLedgeGrabEffects {
   public static void run(ServerPlayer player) {
      DodgeCapabilities caps = ElenaiDodge.caps(player);
      caps.ledgeGrabs += 1;
      player.fallDistance = 0.0F;
      caps.ledgeGrabCooldown = ModConfig.common.ledgeGrab.cooldown;
      player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.7F, 5.0F);
      if (!player.isCreative() && !player.isSpectator()) {
         player.causeFoodExhaustion((float)ModConfig.common.ledgeGrab.exhaustion);
      }
   }
}
