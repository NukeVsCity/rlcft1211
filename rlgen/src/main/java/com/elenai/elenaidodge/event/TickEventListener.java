package com.elenai.elenaidodge.event;

import com.elenai.elenaidodge.ElenaiDodge;
import com.elenai.elenaidodge.capability.DodgeCapabilities;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** 1.12 TickEventListener (server side, END phase). The patron particle trail is not ported (tier 0). */
public class TickEventListener {
   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent.Post event) {
      Player player = event.getEntity();
      if (player.level().isClientSide) {
         return;
      }
      DodgeCapabilities c = ElenaiDodge.caps(player);
      if (c.invincibility > 0) {
         c.invincibility--;
      }
      if (player.onGround() && c.wallJumps > 0) {
         c.wallJumps = 0;
      }
      if (c.ledgeGrabCooldown > 0) {
         c.ledgeGrabCooldown--;
      }
      if (c.wallJumpCooldown > 0) {
         c.wallJumpCooldown--;
      }
      if (player.onGround() && c.ledgeGrabs > 0) {
         c.ledgeGrabs = 0;
      }
      if (c.particles > 0) {
         c.particles--;
      }
   }
}
