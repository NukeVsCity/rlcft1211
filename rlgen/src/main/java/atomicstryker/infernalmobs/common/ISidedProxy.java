package atomicstryker.infernalmobs.common;

import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.LivingEntity;

/**
 * 1.12 ISidedProxy. As in 1.12 the client proxy owns the one rare-mob map of a client JVM, so the integrated server and the client
 * world share it (single player); a dedicated server uses {@link InfernalMobsServer}.
 */
public interface ISidedProxy {
   void preInit();

   void load();

   ConcurrentHashMap<LivingEntity, MobModifier> getRareMobs();

   void onHealthPacketForClient(int entID, float health, float maxhealth);

   void onKnockBackPacket(float xv, float zv);

   void onMobModsPacketToClient(String stringData, int entID);

   void onVelocityPacket(float xv, float yv, float zv);

   void onAirPacket(int air);
}
