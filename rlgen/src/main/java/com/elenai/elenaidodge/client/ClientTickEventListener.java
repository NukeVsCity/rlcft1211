package com.elenai.elenaidodge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 1.12 ClientTickEventListener: the 8 tick request cooldown and the dodge cooldown (27 units, minus 27 / regenSpeed per tick). The
 * tutorial toast (off in RLCraft) and the healing/failed flash counters (never drawn) are left out.
 */
public class ClientTickEventListener {
   @SubscribeEvent
   public void onPlayerClientTick(ClientTickEvent.Post event) {
      Player player = Minecraft.getInstance().player;
      if (player != null && !Minecraft.getInstance().isPaused()) {
         if (ClientStorage.cooldown > 0) {
            ClientStorage.cooldown--;
         }
         if (ClientStorage.dodgesDouble > 0.0) {
            ClientStorage.dodgesDouble = ClientStorage.dodgesDouble - 27.0 / (double)ClientStorage.regenSpeed;
            ClientStorage.dodges = (int)Math.ceil(ClientStorage.dodgesDouble);
         }
      }
   }
}
