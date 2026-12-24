package com.elenai.elenaidodge.network;

import com.elenai.elenaidodge.ElenaiDodge;
import com.elenai.elenaidodge.ModConfig;
import com.elenai.elenaidodge.api.DodgeEvent;
import com.elenai.elenaidodge.api.WallJumpEvent;
import com.elenai.elenaidodge.util.Utils;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** 1.12 PacketHandler + the server-side message handlers. Client handlers: client.ClientHandlers (client only). */
public class PacketHandler {
   public static void register(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar r = event.registrar(ElenaiDodge.MODID).versioned("1");
      r.playToServer(Messages.SDodge.TYPE, Messages.SDodge.CODEC, PacketHandler::dodge);
      r.playToServer(Messages.SWeight.TYPE, Messages.SWeight.CODEC, PacketHandler::weight);
      r.playToServer(Messages.SWallJump.TYPE, Messages.SWallJump.CODEC, PacketHandler::wallJump);
      r.playToClient(Messages.CVelocity.TYPE, Messages.CVelocity.CODEC, (m, c) -> c.enqueueWork(() -> client().velocity(m)));
      r.playToClient(Messages.CDodgeEffects.TYPE, Messages.CDodgeEffects.CODEC, (m, c) -> c.enqueueWork(() -> client().dodgeEffects()));
      r.playToClient(Messages.CUpdateConfig.TYPE, Messages.CUpdateConfig.CODEC, (m, c) -> c.enqueueWork(() -> client().updateConfig(m)));
      r.playToClient(Messages.CInitPlayer.TYPE, Messages.CInitPlayer.CODEC, (m, c) -> c.enqueueWork(() -> client().initPlayer()));
      r.playToClient(Messages.CUpdateWeight.TYPE, Messages.CUpdateWeight.CODEC, (m, c) -> c.enqueueWork(() -> client().updateWeight(m)));
      r.playToClient(Messages.CUpdateDodge.TYPE, Messages.CUpdateDodge.CODEC, (m, c) -> c.enqueueWork(() -> client().updateDodge(m)));
      r.playToClient(Messages.CParticle.TYPE, Messages.CParticle.CODEC, (m, c) -> c.enqueueWork(() -> client().particle(m)));
      r.playToClient(Messages.CUpdateRegen.TYPE, Messages.CUpdateRegen.CODEC, (m, c) -> c.enqueueWork(() -> client().updateRegen(m)));
      r.playToClient(Messages.CUpdateCooldown.TYPE, Messages.CUpdateCooldown.CODEC, (m, c) -> c.enqueueWork(() -> client().updateCooldown(m)));
   }

   /** set by the client proxy; the client handler class is never loaded on a dedicated server */
   public static IClientHandlers clientHandlers;

   private static IClientHandlers client() {
      return clientHandlers;
   }

   public interface IClientHandlers {
      void velocity(Messages.CVelocity m);

      void dodgeEffects();

      void updateConfig(Messages.CUpdateConfig m);

      void initPlayer();

      void updateWeight(Messages.CUpdateWeight m);

      void updateDodge(Messages.CUpdateDodge m);

      void particle(Messages.CParticle m);

      void updateRegen(Messages.CUpdateRegen m);

      void updateCooldown(Messages.CUpdateCooldown m);
   }

   /** SDodgeMessage.Handler */
   private static void dodge(Messages.SDodge message, IPayloadContext ctx) {
      ctx.enqueueWork(() -> {
         if (!(ctx.player() instanceof ServerPlayer player)) {
            return;
         }
         DodgeEvent.Direction dir;
         try {
            dir = DodgeEvent.Direction.valueOf(message.dir());
         } catch (IllegalArgumentException e) {
            return;
         }
         DodgeEvent.ServerDodgeEvent event = new DodgeEvent.ServerDodgeEvent(dir, Utils.calculateForce(player), player, message.cooldown());
         if (!NeoForge.EVENT_BUS.post(event).isCanceled()) {
            Utils.handleDodge(dir, event, player);
         }
      });
   }

   /** SWeightMessage.Handler */
   private static void weight(Messages.SWeight message, IPayloadContext ctx) {
      ctx.enqueueWork(() -> {
         if (ctx.player() instanceof ServerPlayer player) {
            ElenaiDodge.caps(player).weight = message.weight();
         }
      });
   }

   /** SWallJumpMessage.Handler */
   private static void wallJump(Messages.SWallJump message, IPayloadContext ctx) {
      ctx.enqueueWork(() -> {
         if (ctx.player() instanceof ServerPlayer player) {
            WallJumpEvent.ServerWallJumpEvent event = new WallJumpEvent.ServerWallJumpEvent(ModConfig.common.wallJump.forwardsForce, player, 0, null);
            if (!NeoForge.EVENT_BUS.post(event).isCanceled()) {
               Utils.handleWallJump(event, player);
            }
         }
      });
   }
}
