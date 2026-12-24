package bettercombat.mod.network;

import bettercombat.mod.util.BetterCombatMod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** 1.12 PacketHandler (SimpleNetworkWrapper "bettercombatmod", messages 1-3) */
public class PacketHandler {
   public static void register(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar r = event.registrar(BetterCombatMod.MODID).versioned("1");
      r.playToServer(PacketOffhandAttack.TYPE, PacketOffhandAttack.CODEC, PacketOffhandAttack.Handler::onMessage);
      r.playToServer(PacketMainhandAttack.TYPE, PacketMainhandAttack.CODEC, PacketMainhandAttack.Handler::onMessage);
      r.playBidirectional(PacketOffhandCooldown.TYPE, PacketOffhandCooldown.CODEC, PacketOffhandCooldown::onMessage);
   }
}
