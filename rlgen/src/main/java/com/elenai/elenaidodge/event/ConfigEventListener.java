package com.elenai.elenaidodge.event;

import com.elenai.elenaidodge.ElenaiDodge;
import com.elenai.elenaidodge.capability.DodgeCapabilities;
import com.elenai.elenaidodge.network.Messages;
import com.elenai.elenaidodge.util.Utils;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** 1.12 ConfigEventListener.playerJoinsWorld + CapabilityHandler.onPlayerCloned */
public class ConfigEventListener {
   @SubscribeEvent
   public void playerJoinsWorld(EntityJoinLevelEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && !event.getLevel().isClientSide && player.connection != null) {
         Utils.updateClientConfig(player);
         DodgeCapabilities c = ElenaiDodge.caps(player);
         PacketDistributor.sendToPlayer(player, new Messages.CUpdateWeight(c.weight));
         PacketDistributor.sendToPlayer(player, new Messages.CUpdateRegen(c.regen));
         if (!c.joined) {
            Utils.initPlayer(player);
            c.joined = true;
         }
      }
   }

   @SubscribeEvent
   public void onPlayerCloned(PlayerEvent.Clone event) {
      DodgeCapabilities c = ElenaiDodge.caps(event.getEntity());
      DodgeCapabilities old = ElenaiDodge.caps(event.getOriginal());
      c.joined = old.joined;
      c.enabled = old.enabled;
      c.airborne = old.airborne;
   }
}
