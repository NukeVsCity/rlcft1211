package atomicstryker.infernalmobs.common;

import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.LivingEntity;

/** 1.12 InfernalMobsServer */
public class InfernalMobsServer implements ISidedProxy {
   private final ConcurrentHashMap<LivingEntity, MobModifier> rareMobsServer = new ConcurrentHashMap<>();

   @Override
   public void preInit() {
   }

   @Override
   public void load() {
   }

   @Override
   public ConcurrentHashMap<LivingEntity, MobModifier> getRareMobs() {
      return this.rareMobsServer;
   }

   @Override
   public void onHealthPacketForClient(int entID, float health, float maxhealth) {
   }

   @Override
   public void onKnockBackPacket(float xv, float zv) {
   }

   @Override
   public void onMobModsPacketToClient(String stringData, int entID) {
   }

   @Override
   public void onVelocityPacket(float xv, float yv, float zv) {
   }

   @Override
   public void onAirPacket(int air) {
   }
}
