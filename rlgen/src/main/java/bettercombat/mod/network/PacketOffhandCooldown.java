package bettercombat.mod.network;

import bettercombat.mod.capability.CapabilityOffhandCooldown;
import bettercombat.mod.handler.EventHandlers;
import bettercombat.mod.util.BetterCombatMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 1.12 PacketOffhandCooldown + ScheduledPacketTask (both directions) */
public record PacketOffhandCooldown(int cooldown, int cooldownBeginning) implements CustomPacketPayload {
   public static final Type<PacketOffhandCooldown> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(BetterCombatMod.MODID, "offhand_cooldown"));
   public static final StreamCodec<FriendlyByteBuf, PacketOffhandCooldown> CODEC = StreamCodec.of((b, m) -> {
      b.writeInt(m.cooldown);
      b.writeInt(m.cooldownBeginning);
   }, b -> new PacketOffhandCooldown(b.readInt(), b.readInt()));

   @Override
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void onMessage(PacketOffhandCooldown message, IPayloadContext ctx) {
      ctx.enqueueWork(() -> {
         if (ctx.player() != null) {
            CapabilityOffhandCooldown stg = EventHandlers.offhand(ctx.player());
            stg.setOffhandCooldown(message.cooldown);
            stg.setOffhandBeginningCooldown(message.cooldownBeginning);
         }
      });
   }
}
