package bettercombat.mod.combat;

import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

/**
 * 1.12 DefaultImplOffHandAttack.swingOffHand. (Its own offhandCooldown counter was ticked but never read in 1.12, so the capability itself
 * is not kept.) Setting swinging without resetting swingTime is the 1.12 behaviour: a swing already in progress continues.
 */
public class DefaultImplOffHandAttack {
   public static void swingOffHand(Player player) {
      player.swinging = true;
      player.swingingArm = InteractionHand.OFF_HAND;
      if (player.level() instanceof ServerLevel sl) {
         sl.getChunkSource().broadcast(player, new ClientboundAnimatePacket(player, ClientboundAnimatePacket.SWING_OFF_HAND));
      }
   }
}
