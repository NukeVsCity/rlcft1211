package atomicstryker.infernalmobs.common;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

/**
 * 1.12 SaveEventHandler. ChunkEvent.Unload dropped the rare mobs of an unloading chunk; 1.21 unloads entities on their own, so this
 * listens to EntityLeaveLevelEvent. The ChunkEvent.Load half (re-reading the saved modifier tag) is the EntityJoinLevelEvent path of
 * {@link EntityEventHandler}, which 1.21 fires for entities loaded from disk.
 */
public class SaveEventHandler {
   @SubscribeEvent
   public void onChunkUnload(EntityLeaveLevelEvent event) {
      if (event.getEntity() instanceof LivingEntity living && InfernalMobsCore.getIsRareEntity(living)) {
         InfernalMobsCore.removeEntFromElites(living);
      }
   }
}
