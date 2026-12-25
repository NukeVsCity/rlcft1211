package c4.champions.network;

import c4.champions.Champions;
import c4.champions.common.capability.CapabilityChampionship;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.rank.RankManager;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 1.12 PacketSyncAffix (NetworkHandler channel "champions", message 0): tier, affix data and name of a champion for its trackers */
public record PacketSyncAffix(int entityId, int tier, Map<String, CompoundTag> affixData, String name) implements CustomPacketPayload {
   public static final Type<PacketSyncAffix> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Champions.MODID, "sync_affix"));
   public static final StreamCodec<FriendlyByteBuf, PacketSyncAffix> CODEC = StreamCodec.of((buf, m) -> {
      buf.writeInt(m.entityId);
      buf.writeInt(m.tier);
      buf.writeInt(m.affixData.size());
      for (Entry<String, CompoundTag> entry : m.affixData.entrySet()) {
         buf.writeUtf(entry.getKey());
         buf.writeNbt(entry.getValue());
      }
      buf.writeUtf(m.name == null ? "" : m.name);
   }, buf -> {
      int entityId = buf.readInt();
      int tier = buf.readInt();
      int num = buf.readInt();
      Map<String, CompoundTag> data = Maps.newHashMap();
      for (int i = 0; i < num; i++) {
         data.putIfAbsent(buf.readUtf(), buf.readNbt());
      }
      return new PacketSyncAffix(entityId, tier, data, buf.readUtf());
   });

   @Override
   public Type<PacketSyncAffix> type() {
      return TYPE;
   }

   public static void register(RegisterPayloadHandlersEvent event) {
      event.registrar(Champions.MODID).versioned("1").playToClient(TYPE, CODEC, PacketSyncAffix::handle);
   }

   /** PacketSyncHandler */
   private static void handle(PacketSyncAffix message, IPayloadContext ctx) {
      ctx.enqueueWork(() -> {
         Entity entity = ctx.player().level().getEntity(message.entityId);
         if (entity instanceof Mob mob) {
            IChampionship chp = CapabilityChampionship.getChampionship(mob);
            if (chp != null) {
               chp.setRank(RankManager.getRankForTier(message.tier));
               chp.setAffixData(Maps.newHashMap(message.affixData));
               chp.setName(message.name);
            }
         }
      });
   }
}
