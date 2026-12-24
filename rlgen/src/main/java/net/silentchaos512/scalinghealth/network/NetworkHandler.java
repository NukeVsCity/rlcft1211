package net.silentchaos512.scalinghealth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.silentchaos512.scalinghealth.ScalingHealth;
import net.silentchaos512.scalinghealth.config.Config;
import net.silentchaos512.scalinghealth.event.BlightHandler;
import net.silentchaos512.scalinghealth.utils.ModifierHandler;
import net.silentchaos512.scalinghealth.utils.SHPlayerDataHandler;
import net.silentchaos512.scalinghealth.world.ScalingHealthSavedData;

/**
 * 1.12 NetworkHandler (SimpleNetworkWrapper "scalinghealth") and its messages as payloads: MessageDataSync, MessageWorldDataSync,
 * MessageMarkBlight, MessagePlaySound. (MessageDebugData only served the debug overlay, which RLCraft has off.)
 */
public final class NetworkHandler {
   private NetworkHandler() {
   }

   public static void register(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar r = event.registrar(ScalingHealth.MOD_ID_LOWER).versioned("1");
      r.playToClient(MessageDataSync.TYPE, MessageDataSync.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> msg.handle(ctx)));
      r.playToClient(MessageWorldDataSync.TYPE, MessageWorldDataSync.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> msg.handle(ctx)));
      r.playToClient(MessageMarkBlight.TYPE, MessageMarkBlight.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> msg.handle(ctx)));
      r.playToClient(MessagePlaySound.TYPE, MessagePlaySound.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> msg.handle(ctx)));
   }

   public static void sendTo(CustomPacketPayload message, ServerPlayer player) {
      if (player.connection != null) {
         PacketDistributor.sendToPlayer(player, message);
      }
   }

   /** sendToAllAround(message, TargetPoint(dimension, x, y, z, range)) */
   public static void sendToAllAround(CustomPacketPayload message, Entity at, double range) {
      if (at.level() instanceof ServerLevel level) {
         PacketDistributor.sendToPlayersNear(level, null, at.getX(), at.getY(), at.getZ(), range, message);
      }
   }

   public static MessageDataSync dataSync(SHPlayerDataHandler.PlayerData data, Player player) {
      CompoundTag tags = new CompoundTag();
      data.writeToNBT(tags);
      return new MessageDataSync(tags, player.getName().getString(), player.experienceLevel);
   }

   public static MessageWorldDataSync worldDataSync(ScalingHealthSavedData data) {
      return new MessageWorldDataSync(data.writeToNBT(new CompoundTag()));
   }

   private static ResourceLocation id(String s) {
      return ResourceLocation.fromNamespaceAndPath(ScalingHealth.MOD_ID_LOWER, s);
   }

   public record MessageDataSync(CompoundTag tags, String playerName, int experienceLevel) implements CustomPacketPayload {
      public static final Type<MessageDataSync> TYPE = new Type<>(id("data_sync"));
      public static final StreamCodec<ByteBuf, MessageDataSync> CODEC = StreamCodec.composite(
         ByteBufCodecs.COMPOUND_TAG, MessageDataSync::tags, ByteBufCodecs.STRING_UTF8, MessageDataSync::playerName, ByteBufCodecs.VAR_INT,
         MessageDataSync::experienceLevel, MessageDataSync::new);

      void handle(IPayloadContext ctx) {
         Player local = ctx.player();
         if (local == null || local.level() == null) {
            return;
         }
         Player player = null;
         for (Player p : local.level().players()) {
            if (p.getName().getString().equals(this.playerName)) {
               player = p;
               break;
            }
         }
         if (player != null) {
            SHPlayerDataHandler.PlayerData data = SHPlayerDataHandler.get(player);
            if (data != null) {
               data.readFromNBT(this.tags);
               if (Config.Player.Health.allowModify) {
                  ModifierHandler.setMaxHealth(player, (double)data.getMaxHealth(), 0);
                  if (data.getHealth() > 0.0F) {
                     player.setHealth(data.getHealth());
                  }
               }
            }
            player.experienceLevel = this.experienceLevel;
         }
      }

      @Override
      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record MessageWorldDataSync(CompoundTag tags) implements CustomPacketPayload {
      public static final Type<MessageWorldDataSync> TYPE = new Type<>(id("world_data_sync"));
      public static final StreamCodec<ByteBuf, MessageWorldDataSync> CODEC = ByteBufCodecs.COMPOUND_TAG.map(MessageWorldDataSync::new, MessageWorldDataSync::tags);

      void handle(IPayloadContext ctx) {
         ScalingHealthSavedData.CLIENT.readFromNBT(this.tags);
      }

      @Override
      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record MessageMarkBlight(int entityId, boolean isBlight) implements CustomPacketPayload {
      public static final Type<MessageMarkBlight> TYPE = new Type<>(id("mark_blight"));
      public static final StreamCodec<ByteBuf, MessageMarkBlight> CODEC = StreamCodec.composite(
         ByteBufCodecs.VAR_INT, MessageMarkBlight::entityId, ByteBufCodecs.BOOL, MessageMarkBlight::isBlight, MessageMarkBlight::new);

      public MessageMarkBlight(LivingEntity entity, boolean isBlight) {
         this(entity.getId(), isBlight);
      }

      void handle(IPayloadContext ctx) {
         Player local = ctx.player();
         if (local != null && local.level() != null) {
            Entity entity = local.level().getEntity(this.entityId);
            if (entity instanceof LivingEntity living) {
               BlightHandler.markBlight(living, this.isBlight);
            }
         }
      }

      @Override
      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record MessagePlaySound(String soundId, float volume, float pitch) implements CustomPacketPayload {
      public static final Type<MessagePlaySound> TYPE = new Type<>(id("play_sound"));
      public static final StreamCodec<ByteBuf, MessagePlaySound> CODEC = StreamCodec.composite(
         ByteBufCodecs.STRING_UTF8, MessagePlaySound::soundId, ByteBufCodecs.FLOAT, MessagePlaySound::volume, ByteBufCodecs.FLOAT,
         MessagePlaySound::pitch, MessagePlaySound::new);

      public MessagePlaySound(SoundEvent sound, float volume, float pitch) {
         this(sound.getLocation().toString(), volume, pitch);
      }

      void handle(IPayloadContext ctx) {
         Player player = ctx.player();
         if (player != null) {
            SoundEvent sound = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse(this.soundId));
            if (sound != null) {
               player.playSound(sound, this.volume, this.pitch);
            }
         }
      }

      @Override
      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }
}
