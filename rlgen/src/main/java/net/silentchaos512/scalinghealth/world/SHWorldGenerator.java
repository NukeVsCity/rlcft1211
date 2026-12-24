package net.silentchaos512.scalinghealth.world;

import com.nukevscity.rlgen.deco.DWorld;
import com.nukevscity.rlgen.deco.Gen;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.silentchaos512.scalinghealth.config.Config;
import net.silentchaos512.scalinghealth.init.ModBlocks;

/**
 * 1.12 SHWorldGenerator (IWorldGenerator weight 0, SilentLib WorldGeneratorSL: surface = overworld): heart crystal ore. RLCraft: 0.5
 * veins per chunk plus 0.5 per chunk of distance from spawn, capped at 3 extra, size 4, Y 10..34. Quirk kept: the fractional chance is
 * computed from the base vein count minus the whole extra count, so beyond 6 chunks from spawn every chunk has exactly 3 veins.
 */
public class SHWorldGenerator {
   public static void generate(DWorld w, ChunkPos cp) {
      long seed = w.seed();
      Random fml = new Random(seed);
      long xSeed = fml.nextLong() >> 2 + 1L;
      long zSeed = fml.nextLong() >> 2 + 1L;
      Random random = new Random(xSeed * (long)cp.x + zSeed * (long)cp.z ^ seed);
      generateSurface(w, random, cp.x * 16, cp.z * 16);
   }

   public static void generateSurface(DWorld world, Random random, int posX, int posZ) {
      BlockState state = ModBlocks.crystalOre.get().defaultBlockState();
      float trueVeinCount = Config.HEART_CRYSTAL_ORE_VEIN_COUNT;
      BlockPos spawn = world.level.getLevelData().getSpawnPos();
      int spawnX = spawn.getX() / 16;
      int spawnZ = spawn.getZ() / 16;
      int chunkX = posX / 16;
      int chunkZ = posZ / 16;
      int deltaX = chunkX - spawnX;
      int deltaZ = chunkZ - spawnZ;
      float distance = (float)Math.sqrt((double)(deltaX * deltaX + deltaZ * deltaZ));
      trueVeinCount += Math.min(distance * Config.HEART_CRYSTAL_ORE_EXTRA_VEIN_RATE, Config.HEART_CRYSTAL_ORE_EXTRA_VEIN_CAP);
      int veinCount = (int)trueVeinCount;
      if (random.nextFloat() < Config.HEART_CRYSTAL_ORE_VEIN_COUNT - (float)veinCount) {
         veinCount++;
      }
      int veinSize = Config.HEART_CRYSTAL_ORE_VEIN_SIZE;
      int minHeight = Config.HEART_CRYSTAL_ORE_MIN_HEIGHT;
      int maxHeight = Config.HEART_CRYSTAL_ORE_MAX_HEIGHT;
      for (int i = 0; i < veinCount; i++) {
         int x = posX + random.nextInt(16);
         int y = random.nextInt(maxHeight - minHeight) + minHeight;
         int z = posZ + random.nextInt(16);
         Gen.minable(world, random, new BlockPos(x, y, z), state, veinSize, Gen.NATURAL_STONE);
      }
   }
}
