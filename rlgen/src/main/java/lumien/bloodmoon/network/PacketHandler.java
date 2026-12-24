package lumien.bloodmoon.network;

import io.netty.buffer.ByteBuf;
import lumien.bloodmoon.client.ClientBloodmoonHandler;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** 1.12 PacketHandler (channel "bloodmoon") with MessageBloodmoonStatus / HandleBloodmoonStatus. */
public class PacketHandler {
   public static void register(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar r = event.registrar("bloodmoon").versioned("1");
      r.playToClient(MessageBloodmoonStatus.TYPE, MessageBloodmoonStatus.CODEC,
         (msg, ctx) -> ctx.enqueueWork(() -> ClientBloodmoonHandler.INSTANCE.setBloodmoon(msg.bloodmoonActive())));
   }

   public static void sendTo(MessageBloodmoonStatus message, ServerPlayer player) {
      PacketDistributor.sendToPlayer(player, message);
   }

   /** sendToDimension(message, 0) */
   public static void sendToDimension(MessageBloodmoonStatus message, ServerLevel overworld) {
      PacketDistributor.sendToPlayersInDimension(overworld, message);
   }

   public record MessageBloodmoonStatus(boolean bloodmoonActive) implements CustomPacketPayload {
      public static final Type<MessageBloodmoonStatus> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("bloodmoon", "status"));
      public static final StreamCodec<ByteBuf, MessageBloodmoonStatus> CODEC = ByteBufCodecs.BOOL.map(MessageBloodmoonStatus::new,
         MessageBloodmoonStatus::bloodmoonActive);

      @Override
      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }
}
