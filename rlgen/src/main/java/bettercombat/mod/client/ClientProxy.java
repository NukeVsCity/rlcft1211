package bettercombat.mod.client;

import bettercombat.mod.client.handler.EventHandlersClient;
import net.neoforged.neoforge.common.NeoForge;

/** 1.12 ClientProxy.preInit */
public class ClientProxy {
   public static void preInit() {
      NeoForge.EVENT_BUS.register(EventHandlersClient.INSTANCE);
   }
}
