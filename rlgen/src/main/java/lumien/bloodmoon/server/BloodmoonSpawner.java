package lumien.bloodmoon.server;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import lumien.bloodmoon.config.BloodmoonConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.EventHooks;

/**
 * 1.12 BloodmoonSpawner (a copy of 1.12 WorldEntitySpawner.findChunksForSpawning for monsters only): chunks within 8 of each player,
 * monster cap 70 * chunks / 289 times "SpawnLimitMultiplier" (RLCraft 3), only where the block sees the sky, no closer than
 * "SpawnRange" (2) to a player and "WorldSpawnDistance" (24) to world spawn. Quirks kept: the pack-size test compares the chunk
 * position's z coordinate with the max pack size, the group size is ceil(Math.random() * 4), and the special-spawn event gets the
 * group size as y.
 */
public final class BloodmoonSpawner {
   private static final int MOB_COUNT_DIV = (int)Math.pow(17.0, 2.0);
   /** EnumCreatureType.MONSTER.getMaxNumberOfCreature() */
   private static final int MONSTER_MAX = 70;
   private final Set<ChunkPos> eligibleChunksForSpawning = Sets.newHashSet();

   public int findChunksForSpawning(ServerLevel worldServerIn, boolean spawnHostileMobs, boolean spawnPeacefulMobs, boolean spawnOnSetTickRate) {
      if (!spawnHostileMobs && !spawnPeacefulMobs) {
         return 0;
      }
      this.eligibleChunksForSpawning.clear();
      int i = 0;
      for (Player entityplayer : worldServerIn.players()) {
         if (!entityplayer.isSpectator()) {
            int j = Mth.floor(entityplayer.getX() / 16.0);
            int k = Mth.floor(entityplayer.getZ() / 16.0);
            int l = 8;
            for (int i1 = -l; i1 <= l; i1++) {
               for (int j1 = -l; j1 <= l; j1++) {
                  boolean flag = i1 == -l || i1 == l || j1 == -l || j1 == l;
                  ChunkPos chunkpos = new ChunkPos(i1 + j, j1 + k);
                  if (!this.eligibleChunksForSpawning.contains(chunkpos)) {
                     i++;
                     // PlayerChunkMapEntry.isSentToPlayers: the chunk is loaded and ticking entities
                     if (!flag && worldServerIn.getWorldBorder().isWithinBounds(chunkpos) && worldServerIn.isNaturalSpawningAllowed(chunkpos)) {
                        this.eligibleChunksForSpawning.add(chunkpos);
                     }
                  }
               }
            }
         }
      }
      int j4 = 0;
      BlockPos blockpos1 = worldServerIn.getSharedSpawnPos();
      // EnumCreatureType.values(): with (hostile, !peaceful, !animal) only MONSTER passes
      if (!spawnHostileMobs) {
         return j4;
      }
      int k4 = countEntities(worldServerIn);
      int spawnLimit = MONSTER_MAX * i / MOB_COUNT_DIV;
      spawnLimit *= BloodmoonConfig.SPAWNING.SPAWN_LIMIT_MULT;
      if (k4 <= spawnLimit) {
         ArrayList<ChunkPos> shuffled = Lists.newArrayList(this.eligibleChunksForSpawning);
         Collections.shuffle(shuffled);
         BlockPos.MutableBlockPos blockpos$mutableblockpos = new BlockPos.MutableBlockPos();
         label145:
         for (ChunkPos chunkcoordintpair1 : shuffled) {
            BlockPos blockpos = getRandomChunkPosition(worldServerIn, chunkcoordintpair1.x, chunkcoordintpair1.z);
            int k1 = blockpos.getX();
            int l1 = blockpos.getY();
            int i2 = blockpos.getZ();
            BlockState iblockstate = worldServerIn.getBlockState(blockpos);
            if (!iblockstate.isRedstoneConductor(worldServerIn, blockpos)) {
               int j2 = 0;
               for (int k2 = 0; k2 < 3; k2++) {
                  int l2 = k1;
                  int i3 = l1;
                  int j3 = i2;
                  int k3 = 6;
                  MobSpawnSettings.SpawnerData biomegenbase$spawnlistentry = null;
                  SpawnGroupData ientitylivingdata = null;
                  int l3 = Mth.ceil(Math.random() * 4.0);
                  for (int i4 = 0; i4 < l3; i4++) {
                     l2 += worldServerIn.random.nextInt(k3) - worldServerIn.random.nextInt(k3);
                     i3 += worldServerIn.random.nextInt(1) - worldServerIn.random.nextInt(1);
                     j3 += worldServerIn.random.nextInt(k3) - worldServerIn.random.nextInt(k3);
                     blockpos$mutableblockpos.set(l2, i3, j3);
                     float f = (float)l2 + 0.5F;
                     float f1 = (float)j3 + 0.5F;
                     double dx = (double)blockpos1.getX() - (double)f;
                     double dy = (double)blockpos1.getY() - (double)i3;
                     double dz = (double)blockpos1.getZ() - (double)f1;
                     if (worldServerIn.canSeeSky(blockpos$mutableblockpos)
                        && !worldServerIn.hasNearbyAlivePlayer((double)f, (double)i3, (double)f1, (double)BloodmoonConfig.SPAWNING.SPAWN_RANGE)
                        && dx * dx + dy * dy + dz * dz >= (double)(BloodmoonConfig.SPAWNING.SPAWN_DISTANCE * BloodmoonConfig.SPAWNING.SPAWN_DISTANCE)) {
                        if (biomegenbase$spawnlistentry == null) {
                           biomegenbase$spawnlistentry = getSpawnListEntryForTypeAt(worldServerIn, blockpos$mutableblockpos);
                           if (biomegenbase$spawnlistentry == null || !BloodmoonConfig.canSpawn(biomegenbase$spawnlistentry.type)) {
                              biomegenbase$spawnlistentry = null;
                              break;
                           }
                        }
                        if (canCreatureTypeSpawnHere(worldServerIn, biomegenbase$spawnlistentry, blockpos$mutableblockpos)
                           && canCreatureTypeSpawnAtLocation(biomegenbase$spawnlistentry.type, worldServerIn, blockpos$mutableblockpos)) {
                           Entity created = biomegenbase$spawnlistentry.type.create(worldServerIn);
                           if (!(created instanceof Mob entityliving)) {
                              return j4;
                           }
                           entityliving.moveTo((double)f, (double)i3, (double)f1, worldServerIn.random.nextFloat() * 360.0F, 0.0F);
                           // ForgeEventFactory.canEntitySpawn: DEFAULT = getCanSpawnHere && isNotColliding
                           if (EventHooks.checkSpawnPosition(entityliving, worldServerIn, MobSpawnType.NATURAL)) {
                              // ForgeEventFactory.doSpecialSpawn (canceled = no onInitialSpawn), else onInitialSpawn
                              ientitylivingdata = EventHooks.finalizeMobSpawn(entityliving, worldServerIn,
                                 worldServerIn.getCurrentDifficultyAt(entityliving.blockPosition()), MobSpawnType.NATURAL, ientitylivingdata);
                              if (entityliving.checkSpawnObstruction(worldServerIn)) {
                                 j2++;
                                 entityliving.getPersistentData().putBoolean("bloodmoonSpawned", true);
                                 worldServerIn.addFreshEntityWithPassengers(entityliving);
                              } else {
                                 entityliving.discard();
                              }
                              if (i2 >= EventHooks.getMaxSpawnClusterSize(entityliving)) {
                                 continue label145;
                              }
                           }
                           j4 += j2;
                        }
                     }
                  }
               }
            }
         }
      }
      return j4;
   }

   /** WorldServer.countEntities(MONSTER, true): loaded IMob entities that may despawn. */
   private static int countEntities(ServerLevel level) {
      int count = 0;
      for (Entity e : level.getAllEntities()) {
         if (e instanceof Enemy && (!(e instanceof Mob mob) || !mob.isPersistenceRequired())) {
            count++;
         }
      }
      return count;
   }

   private static WeightedRandomList<MobSpawnSettings.SpawnerData> possibleCreatures(ServerLevel level, BlockPos pos) {
      Holder<Biome> biome = level.getBiome(pos);
      WeightedRandomList<MobSpawnSettings.SpawnerData> list = level.getChunkSource().getGenerator()
         .getMobsAt(biome, level.structureManager(), MobCategory.MONSTER, pos);
      return EventHooks.getPotentialSpawns(level, MobCategory.MONSTER, pos, list);
   }

   /** WorldServer.getSpawnListEntryForTypeAt */
   private static MobSpawnSettings.SpawnerData getSpawnListEntryForTypeAt(ServerLevel level, BlockPos pos) {
      return possibleCreatures(level, pos).getRandom(level.random).orElse(null);
   }

   /** WorldServer.canCreatureTypeSpawnHere */
   private static boolean canCreatureTypeSpawnHere(ServerLevel level, MobSpawnSettings.SpawnerData entry, BlockPos pos) {
      return possibleCreatures(level, pos).unwrap().contains(entry);
   }

   protected static BlockPos getRandomChunkPosition(ServerLevel worldIn, int x, int z) {
      ChunkAccess chunk = worldIn.getChunk(x, z);
      int i = x * 16 + worldIn.random.nextInt(16);
      int j = z * 16 + worldIn.random.nextInt(16);
      // 1.12 Chunk.getHeight is one above the top block
      int k = Mth.roundToward(chunk.getHeight(Heightmap.Types.WORLD_SURFACE, i & 15, j & 15) + 1 + 1, 16);
      int l = worldIn.random.nextInt(k > 0 ? k : chunk.getHighestSectionPosition() + 16 - 1);
      return new BlockPos(i, l, j);
   }

   public static boolean isValidEmptySpawnBlock(ServerLevel level, BlockPos pos, BlockState state) {
      if (state.isCollisionShapeFullBlock(level, pos)) {
         return false;
      } else if (state.isSignalSource()) {
         return false;
      } else if (!state.getFluidState().isEmpty()) {
         return false;
      }
      return !state.is(BlockTags.RAILS);
   }

   /** 1.12 WorldEntitySpawner.canCreatureTypeSpawnAtLocation, copied by Bloodmoon */
   public static boolean canCreatureTypeSpawnAtLocation(EntityType<?> type, ServerLevel worldIn, BlockPos pos) {
      if (!worldIn.getWorldBorder().isWithinBounds(pos)) {
         return false;
      }
      BlockState iblockstate = worldIn.getBlockState(pos);
      if (SpawnPlacements.getPlacementType(type) == SpawnPlacementTypes.IN_WATER) {
         return !iblockstate.getFluidState().isEmpty()
            && !worldIn.getBlockState(pos.below()).getFluidState().isEmpty()
            && !worldIn.getBlockState(pos.above()).isRedstoneConductor(worldIn, pos.above());
      }
      BlockPos blockpos = pos.below();
      BlockState state = worldIn.getBlockState(blockpos);
      if (!state.isValidSpawn(worldIn, blockpos, type)) {
         return false;
      }
      boolean flag = !state.is(Blocks.BEDROCK) && !state.is(Blocks.BARRIER);
      return flag && isValidEmptySpawnBlock(worldIn, pos, iblockstate) && isValidEmptySpawnBlock(worldIn, pos.above(), worldIn.getBlockState(pos.above()));
   }
}
