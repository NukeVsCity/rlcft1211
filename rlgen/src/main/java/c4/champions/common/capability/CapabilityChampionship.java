package c4.champions.common.capability;

import c4.champions.common.affix.AffixRegistry;
import c4.champions.common.affix.IAffix;
import c4.champions.common.config.ConfigHandler;
import c4.champions.common.init.ChampionsRegistry;
import c4.champions.common.rank.Rank;
import c4.champions.common.rank.RankManager;
import c4.champions.common.util.ChampionHelper;
import c4.champions.network.PacketSyncAffix;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 1.12 CapabilityChampionship. 1.12 attached the capability to every valid champion (EntityLiving + IMob, permitted mob and dimension)
 * when it was constructed; 1.21 stores it as the attachment champions:championship, created on first use for valid champions.
 * LivingSpawnEvent.SpecialSpawn (natural spawns and spawners, before onInitialSpawn) is FinalizeSpawnEvent.
 */
public final class CapabilityChampionship {
   @Nullable
   public static IChampionship getChampionship(Mob entityIn) {
      if (entityIn == null || !ChampionHelper.isValidChampion(entityIn) || !ChampionHelper.isValidDimension(entityIn.level())) {
         return null;
      }
      return entityIn.getData(ChampionsRegistry.CHAMPIONSHIP);
   }

   private static void makeChampion(Mob living, IChampionship chp) {
      Rank rank = ChampionHelper.generateRank(living);
      chp.setRank(rank);
      if (rank.getTier() > 0) {
         Set<String> affixes = ChampionHelper.generateAffixes(rank, living);
         chp.setAffixes(affixes);
         chp.setName(ChampionHelper.generateRandomName());
         chp.getRank().applyGrowth(living);
         for (String s : chp.getAffixes()) {
            IAffix affix = AffixRegistry.getAffix(s);
            if (affix != null) {
               affix.onInitialSpawn(living, chp);
            }
         }
      }
   }

   public static class EventHandler {
      @SubscribeEvent
      public void entityJoin(EntityJoinLevelEvent evt) {
         Entity entity = evt.getEntity();
         if (!entity.level().isClientSide && ChampionHelper.isValidChampion(entity)) {
            Mob living = (Mob)entity;
            IChampionship chp = getChampionship(living);
            if (chp != null && chp.getRank() == null) {
               makeChampion(living, chp);
            }
         }
      }

      @SubscribeEvent
      public void entitySpawn(FinalizeSpawnEvent evt) {
         Mob entity = evt.getEntity();
         if (!entity.level().isClientSide && ChampionHelper.isValidChampion(entity)) {
            IChampionship chp = getChampionship(entity);
            if (chp != null) {
               boolean fromSpawner = evt.getSpawner() != null || evt.getSpawnType() == MobSpawnType.SPAWNER || evt.getSpawnType() == MobSpawnType.TRIAL_SPAWNER;
               if (fromSpawner && !ConfigHandler.championSpawners) {
                  chp.setRank(RankManager.getEmptyRank());
                  return;
               }
               if (chp.getRank() == null) {
                  makeChampion(entity, chp);
               }
            }
         }
      }

      @SubscribeEvent
      public void startTracking(PlayerEvent.StartTracking evt) {
         Entity entity = evt.getTarget();
         if (evt.getEntity() instanceof ServerPlayer playerMP && ChampionHelper.isValidChampion(entity)) {
            IChampionship chp = getChampionship((Mob)entity);
            if (chp != null && ChampionHelper.isElite(chp.getRank())) {
               PacketDistributor.sendToPlayer(playerMP, new PacketSyncAffix(entity.getId(), chp.getRank().getTier(), chp.getAffixData(), chp.getName()));
            }
         }
      }
   }
}
