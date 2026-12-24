package com.elenai.elenaidodge.effects;

import com.elenai.elenaidodge.ElenaiDodge;
import com.elenai.elenaidodge.ModConfig;
import com.elenai.elenaidodge.capability.DodgeCapabilities;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/** 1.12 ServerWallJumpEffects */
public class ServerWallJumpEffects {
   public static void run(ServerPlayer player) {
      player.fallDistance = 0.0F;
      DodgeCapabilities caps = ElenaiDodge.caps(player);
      caps.wallJumps += 1;
      caps.wallJumpCooldown = ModConfig.common.wallJump.cooldown;
      player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.7F, 5.0F);
      if (!player.isCreative() && !player.isSpectator()) {
         player.causeFoodExhaustion((float)ModConfig.common.wallJump.exhaustion);
      }
   }
}
