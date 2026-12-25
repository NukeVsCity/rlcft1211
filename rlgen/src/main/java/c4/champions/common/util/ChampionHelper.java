package c4.champions.common.util;

import c4.champions.Champions;
import c4.champions.common.affix.AffixRegistry;
import c4.champions.common.affix.core.AffixBase;
import c4.champions.common.affix.core.AffixCategory;
import c4.champions.common.affix.filter.AffixFilterManager;
import c4.champions.common.config.ConfigHandler;
import c4.champions.common.rank.Rank;
import c4.champions.common.rank.RankManager;
import com.google.common.collect.ImmutableSortedMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

/** 1.12 ChampionHelper */
public class ChampionHelper {
   public static Random rand = new Random();
   private static final Set<String> dimensions = Sets.newHashSet();
   private static final Set<ResourceLocation> mobs = Sets.newHashSet();
   private static final Map<Integer, List<LootData>> drops = Maps.newHashMap();
   private static final Map<ResourceLocation, Tuple<Integer, Integer>> champions = Maps.newHashMap();
   private static JsonObject serverLang;

   /** 1.12: EntityLiving && IMob && a registered, permitted entity */
   public static boolean isValidChampion(Entity entity) {
      return entity instanceof Mob && entity instanceof Enemy && isValidEntity(entity);
   }

   public static Rank generateRank(Mob entityLivingIn) {
      ImmutableSortedMap<Integer, Rank> ranks = RankManager.getRanks();
      int finalTier = 0;
      int firstTier = ranks.firstKey();
      float chance = ranks.get(firstTier).getChance();
      // Scaling Health integration: RLCraft's "Tier Spawn Modifiers" list is empty, so every modifier is 0 and the chance is unchanged
      ResourceLocation entityKey = EntityType.getKey(entityLivingIn.getType());
      Tuple<Integer, Integer> curated = champions.get(entityKey);
      if (curated != null) {
         if (curated.getA() > 0) {
            finalTier = curated.getA();
            if (curated.getB() == 0) {
               return ranks.get(finalTier);
            }
         } else {
            finalTier = firstTier;
         }
      } else if (rand.nextFloat() < chance) {
         if (nearActiveBeacon(entityLivingIn)) {
            return RankManager.getEmptyRank();
         }
         finalTier = firstTier;
      }

      if (finalTier > 0) {
         for (Integer tier : ranks.keySet().tailSet(finalTier, false)) {
            chance = ranks.get(tier).getChance();
            if (!(rand.nextFloat() < chance)) {
               break;
            }
            finalTier = tier;
         }
      }

      if (finalTier == 0) {
         return RankManager.getEmptyRank();
      }
      if (curated != null && curated.getB() > 0) {
         finalTier = Math.min(finalTier, curated.getB());
      }
      return ranks.get(finalTier);
   }

   /** 1.12 translated the lang keys on the server (Forge injected mod lang files there); 1.21 servers have no mod lang, so read it here */
   private static String translate(String key) {
      if (serverLang == null) {
         try (Reader r = new InputStreamReader(ChampionHelper.class.getResourceAsStream("/assets/champions/lang/en_us.json"), StandardCharsets.UTF_8)) {
            serverLang = new Gson().fromJson(r, JsonObject.class);
         } catch (Exception e) {
            serverLang = new JsonObject();
         }
      }
      return serverLang.has(key) ? serverLang.get(key).getAsString() : key;
   }

   public static String generateRandomName() {
      int langSize = 24;
      int randomPrefix = rand.nextInt(langSize + ConfigHandler.championNames.length);
      int randomSuffix = rand.nextInt(langSize + ConfigHandler.championNameSuffixes.length);
      String header = "champions.%s.%d";
      String prefix;
      if (randomPrefix < langSize) {
         prefix = translate(String.format(header, "prefix", randomPrefix));
      } else {
         prefix = ConfigHandler.championNames[randomPrefix - langSize];
      }
      String suffix;
      if (randomSuffix < langSize) {
         suffix = translate(String.format(header, "suffix", randomSuffix));
      } else {
         String configSuffix = ConfigHandler.championNameSuffixes[randomSuffix - langSize];
         if (!configSuffix.isEmpty()) {
            suffix = configSuffix.charAt(0) == ',' ? configSuffix : " " + configSuffix;
         } else {
            suffix = "";
         }
      }
      return prefix + suffix;
   }

   public static Set<String> generateAffixes(Rank rank, Mob entityLivingIn, String... presets) {
      int size = rank.getAffixes();
      int tier = rank.getTier();
      Set<String> affixList = Sets.newHashSet();
      Map<AffixCategory, Set<String>> categoryMap = AffixRegistry.getCategoryMap().entrySet().stream()
         .collect(Collectors.toMap(Entry::getKey, e -> Sets.newHashSet(e.getValue())));
      Set<String> curatedPresets = Sets.newHashSet(presets);
      curatedPresets.addAll(AffixFilterManager.getPresetAffixesForEntity(entityLivingIn));
      if (curatedPresets.size() > 0) {
         for (String s : curatedPresets) {
            AffixBase aff = AffixRegistry.getAffix(s);
            if (aff != null) {
               AffixCategory cat = aff.getCategory();
               Set<String> availableAffixes = categoryMap.get(cat);
               if (availableAffixes != null && availableAffixes.contains(s)) {
                  availableAffixes.remove(s);
                  boolean added = false;
                  boolean flag = true;
                  for (String s1 : affixList) {
                     if (!aff.isCompatibleWith(AffixRegistry.getAffix(s1))) {
                        flag = false;
                        break;
                     }
                  }
                  if (flag) {
                     affixList.add(s);
                     added = true;
                  }
                  if (added && (availableAffixes.isEmpty() || cat != AffixCategory.OFFENSE)) {
                     categoryMap.remove(cat);
                  }
               }
            }
         }
      }

      while (!categoryMap.isEmpty() && affixList.size() < size) {
         AffixCategory[] categories = categoryMap.keySet().toArray(new AffixCategory[0]);
         AffixCategory randomCategory = categories[rand.nextInt(categories.length)];
         Set<String> affixes = categoryMap.get(randomCategory);
         if (!affixes.isEmpty()) {
            int element = rand.nextInt(affixes.size());
            Iterator<String> iter = affixes.iterator();
            for (int i = 0; i < element; i++) {
               iter.next();
            }
            String id = iter.next();
            boolean added = false;
            AffixBase affix = AffixRegistry.getAffix(id);
            if (affix != null && affix.canApply(entityLivingIn) && AffixFilterManager.isValidAffix(affix, entityLivingIn, tier)) {
               boolean flag = true;
               for (String sx : affixList) {
                  if (!affix.isCompatibleWith(AffixRegistry.getAffix(sx))) {
                     flag = false;
                     break;
                  }
               }
               if (flag) {
                  affixList.add(id);
                  added = true;
               }
            }
            if (added && randomCategory != AffixCategory.OFFENSE) {
               categoryMap.remove(randomCategory);
            } else {
               affixes.remove(id);
               if (affixes.isEmpty()) {
                  categoryMap.remove(randomCategory);
               }
            }
         }
      }
      return affixList;
   }

   public static boolean isElite(Rank rank) {
      return rank != null && rank.getTier() > 0;
   }

   /** 1.12 scanned world.tickableTileEntities for a complete beacon (beam reaching the sky) within range */
   private static boolean nearActiveBeacon(Mob entityLivingIn) {
      int range = ConfigHandler.beaconRange;
      if (range <= 0) {
         return false;
      }
      Level level = entityLivingIn.level();
      BlockPos p = entityLivingIn.blockPosition();
      int r = (range >> 4) + 1;
      for (int cx = (p.getX() >> 4) - r; cx <= (p.getX() >> 4) + r; cx++) {
         for (int cz = (p.getZ() >> 4) - r; cz <= (p.getZ() >> 4) + r; cz++) {
            LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
            if (chunk == null) {
               continue;
            }
            for (BlockEntity te : chunk.getBlockEntities().values()) {
               BlockPos pos = te.getBlockPos();
               if (te instanceof BeaconBlockEntity beacon
                  && Math.sqrt(entityLivingIn.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)) <= (double)range
                  && !beacon.getBeamSections().isEmpty()) {
                  return true;
               }
            }
         }
      }
      return false;
   }

   public static boolean isValidEntity(Entity entity) {
      ResourceLocation rl = EntityType.getKey(entity.getType());
      if (rl == null) {
         return false;
      }
      if (mobs.isEmpty()) {
         return true;
      }
      return ConfigHandler.mobPermission == ConfigHandler.PermissionMode.BLACKLIST ? !mobs.contains(rl) : mobs.contains(rl);
   }

   /** 1.12 dimension ids are numbers: 0, -1, 1 are the vanilla dimensions */
   public static boolean isValidDimension(Level level) {
      if (dimensions.isEmpty()) {
         return true;
      }
      String key = level.dimension().location().toString();
      return ConfigHandler.dimensionPermission == ConfigHandler.PermissionMode.BLACKLIST ? !dimensions.contains(key) : dimensions.contains(key);
   }

   public static void parseConfigs() {
      // Plagued "Infection Potion" (RLCraft: minecraft:poison)
      BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse(ConfigHandler.affix.plagued.infectPotion))
         .ifPresent(c4.champions.common.potion.PotionPlague::setInfectionPotion);

      for (String s : ConfigHandler.dimensionList) {
         try {
            int id = Integer.parseInt(s);
            dimensions.add(id == 0 ? "minecraft:overworld" : id == -1 ? "minecraft:the_nether" : id == 1 ? "minecraft:the_end" : s);
         } catch (NumberFormatException e) {
            Champions.logger.error("Non-integer found in dimension config! " + s);
         }
      }
      for (String s : ConfigHandler.mobList) {
         ResourceLocation rl = ResourceLocation.parse(s);
         if (BuiltInRegistries.ENTITY_TYPE.containsKey(rl)) {
            mobs.add(rl);
         } else {
            Champions.logger.error("Invalid entity found in mob config! " + s);
         }
      }
      for (String sx : ConfigHandler.championsList) {
         String[] args = sx.split(";");
         ResourceLocation rl = ResourceLocation.parse(args[0]);
         int minTier = args.length > 1 ? Integer.parseInt(args[1]) : 0;
         int maxTier = args.length > 2 ? Integer.parseInt(args[2]) : 0;
         if (BuiltInRegistries.ENTITY_TYPE.containsKey(rl)) {
            champions.put(rl, new Tuple<>(minTier, maxTier));
         } else {
            Champions.logger.error("Invalid entity found in champions list config! " + sx);
         }
      }
      for (String sxx : ConfigHandler.lootDrops) {
         String[] parsed = sxx.split(";");
         if (parsed.length < 2) {
            Champions.logger.error(sxx + " needs at least a tier and an item name");
            continue;
         }
         int tier;
         try {
            tier = Integer.parseInt(parsed[0]);
         } catch (NumberFormatException e) {
            Champions.logger.error(parsed[0] + " is not a valid tier");
            continue;
         }
         Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(parsed[1]));
         if (item == Items.AIR) {
            Champions.logger.error("Item not found!" + parsed[1]);
            continue;
         }
         int stackSize = parsed.length > 3 ? Integer.parseInt(parsed[3]) : 1;
         boolean enchant = parsed.length > 4 && parsed[4].equalsIgnoreCase("true");
         int weight = parsed.length > 5 ? Integer.parseInt(parsed[5]) : 1;
         drops.computeIfAbsent(tier, list -> Lists.newArrayList()).add(new LootData(new ItemStack(item, stackSize), enchant, weight));
      }
   }

   public static List<ItemStack> getLootDrops(Level level, int tier) {
      List<LootData> data = Lists.newArrayList(drops.getOrDefault(tier, Lists.newArrayList()));
      List<ItemStack> result = new ArrayList<>();
      if (data.isEmpty()) {
         return result;
      }
      int amount = ConfigHandler.lootScaling ? tier : 1;
      for (int i = 0; i < amount; i++) {
         double totalWeight = 0.0;
         for (LootData loot : data) {
            totalWeight += loot.weight;
         }
         double random = rand.nextDouble() * totalWeight;
         double countWeight = 0.0;
         for (LootData loot : data) {
            countWeight += loot.weight;
            if (countWeight >= random) {
               result.add(loot.getLootStack(level));
               break;
            }
         }
      }
      return result;
   }

   private static class LootData {
      private final ItemStack stack;
      private final boolean enchant;
      private final int weight;

      LootData(ItemStack stack, boolean enchant, int weight) {
         this.stack = stack;
         this.enchant = enchant;
         this.weight = weight;
      }

      public ItemStack getLootStack(Level level) {
         ItemStack loot = this.stack.copy();
         if (this.enchant) {
            loot = EnchantmentHelper.enchantItem(net.minecraft.util.RandomSource.create(rand.nextLong()), loot, 30, level.registryAccess(),
               java.util.Optional.empty());
         }
         return loot;
      }
   }
}
