package com.nukevscity.rlgen.deco;

import com.nukevscity.rlgen.legacy.LegacyGenerator;
import com.nukevscity.rlgen.legacy.biome.Biome;
import com.nukevscity.rlgen.rc.RcGenerator;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 1.12 ChunkGeneratorOverworld.populate + BiomeDecorator, split over three 1.21 decoration steps so Dynamic Trees still plants
 * its trees where 1.12 did (after ores and patches, before flowers). One java.util.Random runs through all three, like 1.12's.
 */
public final class LegacyPopulator {
   private static final int GRANITE_DIORITE_ANDESITE = 0; // Quark's "Revamp stone gen" denied these in RLCraft

   private record State(long chunk, Random random, Biome biome, BiomeDeco deco, BiomeDeco.Counts counts) {
   }

   private static final ThreadLocal<State> STATE = new ThreadLocal<>();

   /** Chunk (as a long) whose populate area a village reached, for the lake check; set before the decoration steps run. */
   private static final ThreadLocal<Long> VILLAGE = new ThreadLocal<>();
   /** Whether that village is a zombie village (Charm's erosion and undead horses). */
   private static final ThreadLocal<Boolean> ZOMBIE = new ThreadLocal<>();
   /** Chunk whose first FLOWERS decorate event already ran Charm's village decorations (VillageDecorations then forgot the chunk). */
   private static final ThreadLocal<Long> CHARM_DONE = new ThreadLocal<>();

   private LegacyPopulator() {
   }

   public static void setVillage(ChunkPos cp, boolean village, boolean zombie) {
      VILLAGE.set(village ? cp.toLong() : null);
      ZOMBIE.set(zombie);
   }

   private static boolean village(ChunkPos cp) {
      Long v = VILLAGE.get();
      return v != null && v == cp.toLong();
   }

   private static BlockPos origin(ChunkPos cp) {
      return new BlockPos(cp.getMinBlockX(), 0, cp.getMinBlockZ());
   }

   private static State state(DWorld w, ChunkPos cp) {
      State s = STATE.get();
      if (s != null && s.chunk == cp.toLong()) {
         return s;
      }
      // a step ran without the earlier ones (should not happen): start a fresh random for this chunk
      Random r = new Random(w.seed ^ cp.toLong());
      Biome biome = w.biome(origin(cp).offset(16, 0, 16));
      BiomeDeco deco = BiomeDeco.of(biome);
      s = new State(cp.toLong(), r, biome, deco, deco.counts());
      STATE.set(s);
      return s;
   }

   /** Step LAKES: the populate random, Recurrent Complex's draws (PopulateChunkEvent.Pre), lakes, lava lakes, dungeons. */
   public static void lakes(DWorld w, ChunkPos cp, LegacyGenerator legacy) {
      BlockPos pos = origin(cp);
      Biome biome = w.biome(pos.offset(16, 0, 16));
      Random rand = new Random(w.seed);
      long i1 = rand.nextLong() / 2L * 2L + 1L;
      long j1 = rand.nextLong() / 2L * 2L + 1L;
      rand.setSeed((long)cp.x * i1 + (long)cp.z * j1 ^ w.seed);
      RcGenerator.consumeSelection(rand, cp.x, cp.z, legacy);
      CHARM_DONE.remove();
      LegacyStructures.generate(w, rand, cp, legacy);
      BiomeDeco deco = BiomeDeco.of(biome);
      STATE.set(new State(cp.toLong(), rand, biome, deco, deco.counts()));
      String name = biome.getRegistryName();
      boolean flag = village(cp);
      if (!name.equals("desert") && !name.equals("desert_hills") && !flag && rand.nextInt(4) == 0) {
         int k1 = rand.nextInt(16) + 8;
         int l1 = rand.nextInt(256);
         int i2 = rand.nextInt(16) + 8;
         Gen.lake(w, rand, pos.offset(k1, l1, i2), false);
      }
      if (!flag && rand.nextInt(80 / 10) == 0) {
         int k2 = rand.nextInt(16) + 8;
         int j3 = rand.nextInt(rand.nextInt(248) + 8);
         int i4 = rand.nextInt(16) + 8;
         if (j3 < 63 || rand.nextInt(80 / 8) == 0) {
            Gen.lake(w, rand, pos.offset(k2, j3, i4), true);
         }
      }
      // PopulateChunkEvent DUNGEON: Quark's varied dungeons draw from the populate random first
      com.nukevscity.rlgen.quark.QuarkGen.variedDungeons(w, rand, pos, cp.x, cp.z);
      for (int l2 = 0; l2 < 8; l2++) {
         int k3 = rand.nextInt(16) + 8;
         int j4 = rand.nextInt(256);
         int j2 = rand.nextInt(16) + 8;
         Gen.dungeon(w, rand, pos.offset(k3, j4, j2));
      }
   }

   /** Step UNDERGROUND_ORES: Biome.decorate up to the trees (biome extras that run first, ores, sand/clay/gravel). */
   public static void ores(DWorld w, ChunkPos cp) {
      State s = state(w, cp);
      Random r = s.random;
      BlockPos pos = origin(cp);
      BiomeDeco d = s.deco;
      BiomeDeco.Counts c = s.counts;
      d.pre(w, r, pos, c);
      // generateOres (ChunkGeneratorSettings defaults); Quark's revamped stones ran from the DIRT ore event
      com.nukevscity.rlgen.quark.RevampStoneGen.generate(w, cp);
      com.nukevscity.rlgen.quark.UndergroundBiomes.generate(w, cp.x, cp.z);
      ore(w, r, pos, 10, Blocks.DIRT.defaultBlockState(), 33, 0, 256);
      ore(w, r, pos, 8, Blocks.GRAVEL.defaultBlockState(), 33, 0, 256);
      ore(w, r, pos, GRANITE_DIORITE_ANDESITE, Blocks.DIORITE.defaultBlockState(), 33, 0, 80);
      ore(w, r, pos, GRANITE_DIORITE_ANDESITE, Blocks.GRANITE.defaultBlockState(), 33, 0, 80);
      ore(w, r, pos, GRANITE_DIORITE_ANDESITE, Blocks.ANDESITE.defaultBlockState(), 33, 0, 80);
      ore(w, r, pos, 20, Blocks.COAL_ORE.defaultBlockState(), 17, 0, 128);
      ore(w, r, pos, 20, Blocks.IRON_ORE.defaultBlockState(), 9, 0, 64);
      ore(w, r, pos, 2, Blocks.GOLD_ORE.defaultBlockState(), 9, 0, 32);
      ore(w, r, pos, 8, Blocks.REDSTONE_ORE.defaultBlockState(), 8, 0, 16);
      ore(w, r, pos, 1, Blocks.DIAMOND_ORE.defaultBlockState(), 8, 0, 16);
      for (int l = 0; l < 1; l++) {
         BlockPos b = pos.offset(r.nextInt(16), r.nextInt(16) + r.nextInt(16) + 16 - 16, r.nextInt(16));
         Gen.minable(w, r, b, Blocks.LAPIS_ORE.defaultBlockState(), 7, Gen.NATURAL_STONE);
      }
      if (d.mesaGold) {
         ore(w, r, pos, 20, Blocks.GOLD_ORE.defaultBlockState(), 9, 32, 80);
      }
      for (int i = 0; i < c.sandPatchesPerChunk; i++) {
         int j = r.nextInt(16) + 8;
         int k = r.nextInt(16) + 8;
         Gen.sandDisc(w, r, w.topSolidOrLiquid(pos.offset(j, 0, k)), Blocks.SAND.defaultBlockState(), 7);
      }
      for (int i1 = 0; i1 < c.clayPerChunk; i1++) {
         int l1 = r.nextInt(16) + 8;
         int i6 = r.nextInt(16) + 8;
         Gen.clay(w, r, w.topSolidOrLiquid(pos.offset(l1, 0, i6)), 4);
      }
      for (int j1 = 0; j1 < c.gravelPatchesPerChunk; j1++) {
         int i2 = r.nextInt(16) + 8;
         int j6 = r.nextInt(16) + 8;
         Gen.sandDisc(w, r, w.topSolidOrLiquid(pos.offset(i2, 0, j6)), Blocks.GRAVEL.defaultBlockState(), 6);
      }
   }

   /**
    * A FLOWERS decorate event: Charm VillageDecorations runs its outer decorators at the first one of a chunk a village generated in
    * (forests, taigas and sunflower plains fire one before the decorator's), with the decoration random.
    */
   static void flowersEvent(DWorld w, Random r, BlockPos pos) {
      ChunkPos cp = new ChunkPos(pos);
      Long done = CHARM_DONE.get();
      if (!village(cp) || done != null && done == cp.toLong()) {
         return;
      }
      CHARM_DONE.set(cp.toLong());
      com.nukevscity.rlgen.world.LegacyChunkGenerator gen = com.nukevscity.rlgen.quark.QuarkGen.gen(w);
      if (gen != null) {
         com.nukevscity.rlgen.charm.Outer.decorate(w, pos, r, com.nukevscity.rlgen.charm.Charm.villageSeed(gen.legacyGenerator(), w.seed(), pos),
            Boolean.TRUE.equals(ZOMBIE.get()));
      }
   }

   /** BiomeDecorator.genStandardOre1 */
   static void ore(DWorld w, Random r, BlockPos pos, int count, BlockState ore, int size, int min, int max) {
      if (max < min) {
         int t = min;
         min = max;
         max = t;
      } else if (max == min) {
         if (min < 255) {
            max++;
         } else {
            min--;
         }
      }
      for (int i = 0; i < count; i++) {
         BlockPos b = pos.offset(r.nextInt(16), r.nextInt(max - min) + min, r.nextInt(16));
         Gen.minable(w, r, b, ore, size, Gen.NATURAL_STONE);
      }
   }

   /** Step VEGETAL_DECORATION, before the Dynamic Trees feature: the rest of Biome.decorate, the snow and ice pass, then the
    * IWorldGenerators below Dynamic Trees' weight 20 (in 1.12 DT grew its trees after all of population). */
   public static void plants(DWorld w, ChunkPos cp) {
      State s = state(w, cp);
      STATE.remove();
      Random r = s.random;
      BlockPos pos = origin(cp);
      BiomeDeco d = s.deco;
      BiomeDeco.Counts c = s.counts;
      // trees: the extra-tree roll still happened, then the TREE event (Recurrent Complex's draw; Dynamic Trees denied it)
      if (r.nextFloat() < c.extraTreeChance) {
         c.treesPerChunk++;
      }
      DecorateEvents.tree(w, r, pos);
      // BIG_SHROOM (no placement position, so Quark's swamp mushrooms don't take it): Dynamic Trees denies it in vanilla/Traverse
      // corners, then Recurrent Complex's handler (registered after DT's) lets its mushroom structures replace some
      int bigMushrooms = DecorateEvents.bigShroom(w, r, cp, s.biome, pos, c.bigMushroomsPerChunk);
      for (int k2 = 0; k2 < bigMushrooms; k2++) {
         int x = r.nextInt(16) + 8;
         int z = r.nextInt(16) + 8;
         Gen.bigMushroom(w, r, w.height(pos.offset(x, 0, z)), null);
      }
      flowersEvent(w, r, pos);
      for (int l2 = 0; l2 < c.flowersPerChunk; l2++) {
         int x = r.nextInt(16) + 8;
         int z = r.nextInt(16) + 8;
         int h = w.height(pos.getX() + x, pos.getZ() + z) + 32;
         if (h > 0) {
            BlockPos b = pos.offset(x, r.nextInt(h), z);
            Gen.bushes(w, r, b, d.flower(r, b));
         }
      }
      for (int i3 = 0; i3 < c.grassPerChunk; i3++) {
         int x = r.nextInt(16) + 8;
         int z = r.nextInt(16) + 8;
         int h = w.height(pos.getX() + x, pos.getZ() + z) * 2;
         if (h > 0) {
            int y = r.nextInt(h);
            Gen.tallGrass(w, r, pos.offset(x, y, z), d.grass(r));
         }
      }
      for (int j3 = 0; j3 < c.deadBushPerChunk; j3++) {
         int x = r.nextInt(16) + 8;
         int z = r.nextInt(16) + 8;
         int h = w.height(pos.getX() + x, pos.getZ() + z) * 2;
         if (h > 0) {
            Gen.deadBush(w, r, pos.offset(x, r.nextInt(h), z));
         }
      }
      for (int k3 = 0; k3 < c.waterlilyPerChunk; k3++) {
         int x = r.nextInt(16) + 8;
         int z = r.nextInt(16) + 8;
         int h = w.height(pos.getX() + x, pos.getZ() + z) * 2;
         if (h > 0) {
            BlockPos b = pos.offset(x, r.nextInt(h), z);
            while (b.getY() > 0 && w.isAir(b.below())) {
               b = b.below();
            }
            Gen.waterlily(w, r, b);
         }
      }
      BlockState brown = Blocks.BROWN_MUSHROOM.defaultBlockState();
      BlockState red = Blocks.RED_MUSHROOM.defaultBlockState();
      for (int l3 = 0; l3 < c.mushroomsPerChunk; l3++) {
         if (r.nextInt(4) == 0) {
            int x = r.nextInt(16) + 8;
            int z = r.nextInt(16) + 8;
            Gen.bushes(w, r, w.height(pos.offset(x, 0, z)), brown);
         }
         if (r.nextInt(8) == 0) {
            int x = r.nextInt(16) + 8;
            int z = r.nextInt(16) + 8;
            int h = w.height(pos.getX() + x, pos.getZ() + z) * 2;
            if (h > 0) {
               Gen.bushes(w, r, pos.offset(x, r.nextInt(h), z), red);
            }
         }
      }
      if (r.nextInt(4) == 0) {
         int x = r.nextInt(16) + 8;
         int z = r.nextInt(16) + 8;
         int h = w.height(pos.getX() + x, pos.getZ() + z) * 2;
         if (h > 0) {
            Gen.bushes(w, r, pos.offset(x, r.nextInt(h), z), brown);
         }
      }
      if (r.nextInt(8) == 0) {
         int x = r.nextInt(16) + 8;
         int z = r.nextInt(16) + 8;
         int h = w.height(pos.getX() + x, pos.getZ() + z) * 2;
         if (h > 0) {
            Gen.bushes(w, r, pos.offset(x, r.nextInt(h), z), red);
         }
      }
      for (int k4 = 0; k4 < c.reedsPerChunk; k4++) {
         int x = r.nextInt(16) + 8;
         int z = r.nextInt(16) + 8;
         int h = w.height(pos.getX() + x, pos.getZ() + z) * 2;
         if (h > 0) {
            Gen.reeds(w, r, pos.offset(x, r.nextInt(h), z));
         }
      }
      for (int l4 = 0; l4 < 10; l4++) {
         int x = r.nextInt(16) + 8;
         int z = r.nextInt(16) + 8;
         int h = w.height(pos.getX() + x, pos.getZ() + z) * 2;
         if (h > 0) {
            Gen.reeds(w, r, pos.offset(x, r.nextInt(h), z));
         }
      }
      if (r.nextInt(32) == 0) {
         int x = r.nextInt(16) + 8;
         int z = r.nextInt(16) + 8;
         int h = w.height(pos.getX() + x, pos.getZ() + z) * 2;
         if (h > 0) {
            Gen.pumpkin(w, r, pos.offset(x, r.nextInt(h), z));
         }
      }
      // CACTUS: denied by Dynamic Trees (vanillaCactusWorldGen=false) in vanilla/Traverse corners
      for (int j5 = 0; DecorateEvents.bigShroomOrCactus(w, pos) && j5 < c.cactiPerChunk; j5++) {
         int x = r.nextInt(16) + 8;
         int z = r.nextInt(16) + 8;
         int h = w.height(pos.getX() + x, pos.getZ() + z) * 2;
         if (h > 0) {
            Gen.cactus(w, r, pos.offset(x, r.nextInt(h), z));
         }
      }
      if (d.generateFalls) {
         for (int k5 = 0; k5 < 50; k5++) {
            int x = r.nextInt(16) + 8;
            int z = r.nextInt(16) + 8;
            int i17 = r.nextInt(248) + 8;
            Gen.liquids(w, r, pos.offset(x, r.nextInt(i17), z), true);
         }
         for (int l5 = 0; l5 < 20; l5++) {
            int x = r.nextInt(16) + 8;
            int z = r.nextInt(16) + 8;
            int y = r.nextInt(r.nextInt(r.nextInt(240) + 8) + 8);
            Gen.liquids(w, r, pos.offset(x, y, z), false);
         }
      }
      d.post(w, r, pos);
      freeze(w, pos.offset(8, 0, 8));
      // IWorldGenerators that ran after populate, by weight: Ice and Fire 0 (with Quark's pirate ships 0 and crystal caves 1, planned),
      // Quark clay and blossom trees 0, Lycanites fluid lakes 0, Waystones 0, Rustic herbs/berries 0, Coral Reef 1, No Tree Punching 3, Quark fairy rings 5, (Dynamic Trees 20: its feature runs next), monster boxes 200, speleothems 1000, Charm abandoned crates 1000,
      // cave roots 2000, archaeologist houses 3000
      com.nukevscity.rlgen.iaf.IafGen.apply(w, cp);
      com.nukevscity.rlgen.quark.QuarkGen.weight0(w, cp.x, cp.z);
      com.nukevscity.rlgen.lyc.FluidLakes.generate(w, cp.x, cp.z);
      com.nukevscity.rlgen.waystones.WildWaystones.generate(w, cp.x, cp.z);
      com.nukevscity.rlgen.rustic.RusticGen.generate(w, cp.x, cp.z);
      net.silentchaos512.scalinghealth.world.SHWorldGenerator.generate(w, cp); // Scaling Health heart crystal ore, weight 0
      com.nukevscity.rlgen.coral.CoralReefs.generate(w, cp);
      com.nukevscity.rlgen.ntp.LooseRocks.generate(w, cp);
      com.nukevscity.rlgen.quark.FairyRings.generate(w, cp);
   }

   /**
    * Step LATE (TOP_LAYER_MODIFICATION, after the Dynamic Trees feature in VEGETAL_DECORATION): the IWorldGenerators that ran after
    * Dynamic Trees' own (weight 20) in 1.12.
    */
   public static void late(DWorld w, ChunkPos cp) {
      com.nukevscity.rlgen.quark.QuarkGen.monsterBoxes(w, cp.x, cp.z);
      com.nukevscity.rlgen.quark.QuarkGen.speleothems(w, cp.x, cp.z);
      com.nukevscity.rlgen.charm.AbandonedCrates.generate(w, cp.x, cp.z);
      com.nukevscity.rlgen.quark.QuarkGen.caveRoots(w, cp.x, cp.z);
      com.nukevscity.rlgen.quark.QuarkGen.archaeologist(w, cp.x, cp.z);
   }

   /** The populate snow/ice pass over the decorated 16x16 (offset by 8, like population). */
   static void freeze(DWorld w, BlockPos from) {
      for (int x = 0; x < 16; x++) {
         for (int z = 0; z < 16; z++) {
            BlockPos top = w.precipitationHeight(from.offset(x, 0, z));
            BlockPos below = top.below();
            if (w.canBlockFreezeWater(below)) {
               w.set(below, Blocks.ICE.defaultBlockState());
            }
            if (w.canSnowAt(top)) {
               w.set(top, Blocks.SNOW.defaultBlockState());
            } else if (snowInPlant(w, top)) {
               // Snow! Real Magic (ReplaceSnowWorldGen): the snow layer goes into small plants too (the plant isn't kept)
               w.set(top, Blocks.SNOW.defaultBlockState());
            }
         }
      }
   }

   private static boolean snowInPlant(DWorld w, BlockPos p) {
      if (w.temperature(p) >= 0.15F || p.getY() < 0 || p.getY() > 255) {
         return false;
      }
      BlockState s = w.get(p);
      boolean plant = s.is(Blocks.SHORT_GRASS) || s.is(Blocks.FERN) || s.is(Blocks.DEAD_BUSH) || s.is(net.minecraft.tags.BlockTags.SMALL_FLOWERS)
         || s.is(net.minecraft.tags.BlockTags.SAPLINGS) || s.getBlock() instanceof com.nukevscity.rlgen.block.LegacyPlantBlock;
      return plant && Blocks.SNOW.defaultBlockState().canSurvive(w.level, p);
   }
}
