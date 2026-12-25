package atomicstryker.infernalmobs.common.network;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * 1.12 NetworkHelper ("AS_IF" channel) with its five packets as payloads: MobModsPacket, HealthPacket, VelocityPacket, KnockBackPacket,
 * AirPacket. MobModsPacket and HealthPacket go both ways (a request from the client, the answer from the server), like 1.12.
 */
public final class NetworkHelper {
   private NetworkHelper() {
   }

   private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> mk(String n) {
      return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(InfernalMobsCore.MODID, n));
   }

   /** 1.12 MobModsPacket: sentFromServer 0 = request (stringData = player name), 1 = answer (stringData = modifier names) */
   public record MobModsPacket(String stringData, int entID, byte sentFromServer) implements CustomPacketPayload {
      public static final Type<MobModsPacket> TYPE = mk("mobmods");
      public static final StreamCodec<FriendlyByteBuf, MobModsPacket> CODEC = StreamCodec.of((b, m) -> {
         b.writeByte(m.sentFromServer);
         b.writeUtf(m.stringData);
         b.writeInt(m.entID);
      }, b -> {
         byte s = b.readByte();
         String str = b.readUtf();
         return new MobModsPacket(str, b.readInt(), s);
      });

      @Override
      public Type<MobModsPacket> type() {
         return TYPE;
      }
   }

   /** 1.12 HealthPacket: maxhealth 0 = request from the client */
   public record HealthPacket(String stringData, int entID, float health, float maxhealth) implements CustomPacketPayload {
      public static final Type<HealthPacket> TYPE = mk("health");
      public static final StreamCodec<FriendlyByteBuf, HealthPacket> CODEC = StreamCodec.of((b, m) -> {
         b.writeUtf(m.stringData);
         b.writeInt(m.entID);
         b.writeFloat(m.health);
         b.writeFloat(m.maxhealth);
      }, b -> new HealthPacket(b.readUtf(), b.readInt(), b.readFloat(), b.readFloat()));

      @Override
      public Type<HealthPacket> type() {
         return TYPE;
      }
   }

   public record VelocityPacket(float xv, float yv, float zv) implements CustomPacketPayload {
      public static final Type<VelocityPacket> TYPE = mk("velocity");
      public static final StreamCodec<FriendlyByteBuf, VelocityPacket> CODEC = StreamCodec.of((b, m) -> {
         b.writeFloat(m.xv);
         b.writeFloat(m.yv);
         b.writeFloat(m.zv);
      }, b -> new VelocityPacket(b.readFloat(), b.readFloat(), b.readFloat()));

      @Override
      public Type<VelocityPacket> type() {
         return TYPE;
      }
   }

   public record KnockBackPacket(float xv, float zv) implements CustomPacketPayload {
      public static final Type<KnockBackPacket> TYPE = mk("knockback");
      public static final StreamCodec<FriendlyByteBuf, KnockBackPacket> CODEC = StreamCodec.of((b, m) -> {
         b.writeFloat(m.xv);
         b.writeFloat(m.zv);
      }, b -> new KnockBackPacket(b.readFloat(), b.readFloat()));

      @Override
      public Type<KnockBackPacket> type() {
         return TYPE;
      }
   }

   public record AirPacket(int air) implements CustomPacketPayload {
      public static final Type<AirPacket> TYPE = mk("air");
      public static final StreamCodec<FriendlyByteBuf, AirPacket> CODEC = StreamCodec.of((b, m) -> b.writeInt(m.air), b -> new AirPacket(b.readInt()));

      @Override
      public Type<AirPacket> type() {
         return TYPE;
      }
   }

   public static void register(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar r = event.registrar(InfernalMobsCore.MODID).versioned("1");
      r.playBidirectional(MobModsPacket.TYPE, MobModsPacket.CODEC, NetworkHelper::mobMods);
      r.playBidirectional(HealthPacket.TYPE, HealthPacket.CODEC, NetworkHelper::health);
      r.playToClient(VelocityPacket.TYPE, VelocityPacket.CODEC,
         (m, c) -> c.enqueueWork(() -> InfernalMobsCore.proxy.onVelocityPacket(m.xv, m.yv, m.zv)));
      r.playToClient(KnockBackPacket.TYPE, KnockBackPacket.CODEC, (m, c) -> c.enqueueWork(() -> InfernalMobsCore.proxy.onKnockBackPacket(m.xv, m.zv)));
      r.playToClient(AirPacket.TYPE, AirPacket.CODEC, (m, c) -> c.enqueueWork(() -> InfernalMobsCore.proxy.onAirPacket(m.air)));
   }

   /** MobModsPacket.ScheduledCode */
   private static void mobMods(MobModsPacket m, IPayloadContext ctx) {
      ctx.enqueueWork(() -> {
         if (m.sentFromServer != 0) {
            InfernalMobsCore.proxy.onMobModsPacketToClient(m.stringData, m.entID);
         } else if (ctx.player() instanceof ServerPlayer p) {
            Entity ent = p.level().getEntity(m.entID);
            if (ent instanceof LivingEntity e) {
               MobModifier mod = InfernalMobsCore.getMobModifiers(e);
               if (mod != null) {
                  InfernalMobsCore.instance().sendPacketToPlayer(new MobModsPacket(mod.getLinkedModNameUntranslated(), m.entID, (byte)1), p);
                  InfernalMobsCore.instance().sendHealthPacket(e);
               }
            }
         }
      });
   }

   /** HealthPacket.ScheduledCode */
   private static void health(HealthPacket m, IPayloadContext ctx) {
      ctx.enqueueWork(() -> {
         if (m.maxhealth > 0.0F) {
            InfernalMobsCore.proxy.onHealthPacketForClient(m.entID, m.health, m.maxhealth);
         } else if (ctx.player() instanceof ServerPlayer p) {
            Entity ent = p.level().getEntity(m.entID);
            if (ent instanceof LivingEntity e) {
               MobModifier mod = InfernalMobsCore.getMobModifiers(e);
               if (mod != null) {
                  InfernalMobsCore.instance().sendPacketToPlayer(new HealthPacket(m.stringData, m.entID, e.getHealth(), e.getMaxHealth()), p);
               }
            }
         }
      });
   }
}
