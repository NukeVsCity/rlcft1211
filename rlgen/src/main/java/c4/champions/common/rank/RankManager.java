package c4.champions.common.rank;

import c4.champions.Champions;
import com.google.common.collect.ImmutableSortedMap;
import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeMap;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import net.minecraft.world.effect.MobEffect;

/** 1.12 RankManager; the ranks are RLCraft's config/champions/ranks.json (a jar resource). */
public class RankManager {
   private static final Rank[] DEFAULT_RANKS = new Rank[]{
      new Rank(1, 1, 1, 0.05F, 16776960, new String[0]),
      new Rank(2, 2, 4, 0.2F, 16750848, new String[0]),
      new Rank(3, 3, 9, 0.2F, 6750207, new String[0]),
      new Rank(4, 4, 16, 0.2F, 13382655, new String[0])
   };
   private static final Rank EMPTY_RANK = new Rank();
   private static final TreeMap<Integer, Rank> RANKS = new TreeMap<>();
   private static final TreeMap<Integer, List<Tuple<Holder<MobEffect>, Integer>>> RANK_POTIONS = new TreeMap<>();

   public static ImmutableSortedMap<Integer, Rank> getRanks() {
      return ImmutableSortedMap.copyOf(RANKS);
   }

   @Nonnull
   public static Rank getRankForTier(int tier) {
      Rank rank = tier > 0 ? RANKS.get(tier) : EMPTY_RANK;
      if (rank == null) {
         Champions.logger.error("Tried getting rank from tier " + tier + " but rank does not exist! Returning empty rank.");
         return EMPTY_RANK;
      }
      return rank;
   }

   @Nullable
   public static List<Tuple<Holder<MobEffect>, Integer>> getPotionsForTier(int tier) {
      List<Tuple<Holder<MobEffect>, Integer>> potions = RANK_POTIONS.get(tier);
      return potions == null ? null : Collections.unmodifiableList(potions);
   }

   public static Rank getEmptyRank() {
      return EMPTY_RANK;
   }

   public static void readRanksFromJson() {
      Rank[] ranks = DEFAULT_RANKS;
      try (Reader r = new InputStreamReader(RankManager.class.getResourceAsStream("/champions/config/ranks.json"), StandardCharsets.UTF_8)) {
         ranks = new Gson().fromJson(r, Rank[].class);
      } catch (Exception e) {
         Champions.logger.error("Could not read champions/ranks.json, using defaults", e);
      }
      for (Rank rank : ranks) {
         RANKS.put(rank.getTier(), rank);
         if (rank.getPotions().length > 0) {
            List<Tuple<Holder<MobEffect>, Integer>> potions = new ArrayList<>();
            for (String s : rank.getPotions()) {
               String[] args = s.split(";");
               int amplifier = args.length > 1 ? Math.max(Integer.parseInt(args[1]), 0) : 0;
               BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse(args[0])).ifPresent(p -> potions.add(new Tuple<>(p, amplifier)));
            }
            if (!potions.isEmpty()) {
               RANK_POTIONS.put(rank.getTier(), potions);
            }
         }
      }
   }
}
