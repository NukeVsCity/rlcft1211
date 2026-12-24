package bettercombat.mod.network;

import bettercombat.mod.util.BetterCombatMod;
import bettercombat.mod.util.Helpers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 1.12 PacketOffhandAttack: entity id + the motion of the player (or its mount) on the client */
public record PacketOffhandAttack(int entityId, double motionX, double motionY, double motionZ) implements CustomPacketPayload {
   public static final Type<PacketOffhandAttack> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(BetterCombatMod.MODID, "offhand_attack"));
   public static final StreamCodec<FriendlyByteBuf, PacketOffhandAttack> CODEC = StreamCodec.of((b, m) -> {
      b.writeVarInt(m.entityId);
      b.writeDouble(m.motionX);
      b.writeDouble(m.motionY);
      b.writeDouble(m.motionZ);
   }, b -> new PacketOffhandAttack(b.readVarInt(), b.readDouble(), b.readDouble(), b.readDouble()));

   @Override
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   /** kept as a nested Handler class: Spartan Weaponry 1.12 looks for "bettercombat.mod.network.PacketOffhandAttack$Handler" in the stack */
   public static class Handler {
      public static void onMessage(PacketOffhandAttack message, IPayloadContext ctx) {
         ctx.enqueueWork(() -> handle(message, ctx));
      }

      private static void handle(PacketOffhandAttack message, IPayloadContext ctx) {
         if (!(ctx.player() instanceof ServerPlayer player)) {
            return;
         }
         Entity theEntity = player.level().getEntity(message.entityId);
         if (theEntity != null) {
            Helpers.attackTargetEntityItem(player, theEntity, true, message.motionX, message.motionY, message.motionZ);
         }
         player.resetLastActionTime();
         player.serverLevel().getChunkSource().broadcast(player, new ClientboundAnimatePacket(player, ClientboundAnimatePacket.SWING_OFF_HAND));
      }
   }
}
