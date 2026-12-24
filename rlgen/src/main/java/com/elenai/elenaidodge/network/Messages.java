package com.elenai.elenaidodge.network;

import com.elenai.elenaidodge.ElenaiDodge;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** The 1.12 messages (network.message.*) as payloads. CPatronMessage is not ported. */
public final class Messages {
   private Messages() {
   }

   private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> mk(String n) {
      return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(ElenaiDodge.MODID, n));
   }

   public record SDodge(String dir, int cooldown) implements CustomPacketPayload {
      public static final Type<SDodge> TYPE = mk("s_dodge");
      public static final StreamCodec<FriendlyByteBuf, SDodge> CODEC = StreamCodec.of((b, m) -> {
         b.writeUtf(m.dir);
         b.writeInt(m.cooldown);
      }, b -> new SDodge(b.readUtf(), b.readInt()));

      @Override
      public Type<SDodge> type() {
         return TYPE;
      }
   }

   public record SWeight(double weight) implements CustomPacketPayload {
      public static final Type<SWeight> TYPE = mk("s_weight");
      public static final StreamCodec<FriendlyByteBuf, SWeight> CODEC = StreamCodec.of((b, m) -> b.writeDouble(m.weight), b -> new SWeight(b.readDouble()));

      @Override
      public Type<SWeight> type() {
         return TYPE;
      }
   }

   public record SWallJump() implements CustomPacketPayload {
      public static final Type<SWallJump> TYPE = mk("s_wall_jump");
      public static final StreamCodec<FriendlyByteBuf, SWallJump> CODEC = StreamCodec.unit(new SWallJump());

      @Override
      public Type<SWallJump> type() {
         return TYPE;
      }
   }

   public record CVelocity(double motionX, double motionY, double motionZ, boolean addVelocity) implements CustomPacketPayload {
      public static final Type<CVelocity> TYPE = mk("c_velocity");
      public static final StreamCodec<FriendlyByteBuf, CVelocity> CODEC = StreamCodec.of((b, m) -> {
         b.writeDouble(m.motionX);
         b.writeDouble(m.motionY);
         b.writeDouble(m.motionZ);
         b.writeBoolean(m.addVelocity);
      }, b -> new CVelocity(b.readDouble(), b.readDouble(), b.readDouble(), b.readBoolean()));

      @Override
      public Type<CVelocity> type() {
         return TYPE;
      }
   }

   public record CDodgeEffects() implements CustomPacketPayload {
      public static final Type<CDodgeEffects> TYPE = mk("c_dodge_effects");
      public static final StreamCodec<FriendlyByteBuf, CDodgeEffects> CODEC = StreamCodec.unit(new CDodgeEffects());

      @Override
      public Type<CDodgeEffects> type() {
         return TYPE;
      }
   }

   public record CUpdateConfig(int regenRate, String weights, boolean weightsEnabled) implements CustomPacketPayload {
      public static final Type<CUpdateConfig> TYPE = mk("c_update_config");
      public static final StreamCodec<FriendlyByteBuf, CUpdateConfig> CODEC = StreamCodec.of((b, m) -> {
         b.writeInt(m.regenRate);
         b.writeUtf(m.weights, 262144);
         b.writeBoolean(m.weightsEnabled);
      }, b -> new CUpdateConfig(b.readInt(), b.readUtf(262144), b.readBoolean()));

      @Override
      public Type<CUpdateConfig> type() {
         return TYPE;
      }
   }

   public record CInitPlayer() implements CustomPacketPayload {
      public static final Type<CInitPlayer> TYPE = mk("c_init_player");
      public static final StreamCodec<FriendlyByteBuf, CInitPlayer> CODEC = StreamCodec.unit(new CInitPlayer());

      @Override
      public Type<CInitPlayer> type() {
         return TYPE;
      }
   }

   /** 1.12 wrote a double and read an int (so the client got garbage); the double is read back here */
   public record CUpdateWeight(double weight) implements CustomPacketPayload {
      public static final Type<CUpdateWeight> TYPE = mk("c_update_weight");
      public static final StreamCodec<FriendlyByteBuf, CUpdateWeight> CODEC = StreamCodec.of((b, m) -> b.writeDouble(m.weight),
         b -> new CUpdateWeight(b.readDouble()));

      @Override
      public Type<CUpdateWeight> type() {
         return TYPE;
      }
   }

   public record CUpdateDodge(int dodges) implements CustomPacketPayload {
      public static final Type<CUpdateDodge> TYPE = mk("c_update_dodge");
      public static final StreamCodec<FriendlyByteBuf, CUpdateDodge> CODEC = StreamCodec.of((b, m) -> b.writeInt(m.dodges), b -> new CUpdateDodge(b.readInt()));

      @Override
      public Type<CUpdateDodge> type() {
         return TYPE;
      }
   }

   public record CParticle(int level, double x, double y, double z) implements CustomPacketPayload {
      public static final Type<CParticle> TYPE = mk("c_particle");
      public static final StreamCodec<FriendlyByteBuf, CParticle> CODEC = StreamCodec.of((b, m) -> {
         b.writeInt(m.level);
         b.writeDouble(m.x);
         b.writeDouble(m.y);
         b.writeDouble(m.z);
      }, b -> new CParticle(b.readInt(), b.readDouble(), b.readDouble(), b.readDouble()));

      @Override
      public Type<CParticle> type() {
         return TYPE;
      }
   }

   public record CUpdateRegen(int regen) implements CustomPacketPayload {
      public static final Type<CUpdateRegen> TYPE = mk("c_update_regen");
      public static final StreamCodec<FriendlyByteBuf, CUpdateRegen> CODEC = StreamCodec.of((b, m) -> b.writeInt(m.regen), b -> new CUpdateRegen(b.readInt()));

      @Override
      public Type<CUpdateRegen> type() {
         return TYPE;
      }
   }

   public record CUpdateCooldown(int regenRate) implements CustomPacketPayload {
      public static final Type<CUpdateCooldown> TYPE = mk("c_update_cooldown");
      public static final StreamCodec<FriendlyByteBuf, CUpdateCooldown> CODEC = StreamCodec.of((b, m) -> b.writeInt(m.regenRate),
         b -> new CUpdateCooldown(b.readInt()));

      @Override
      public Type<CUpdateCooldown> type() {
         return TYPE;
      }
   }
}
