package c4.champions.common.affix.filter;

import c4.champions.Champions;
import c4.champions.common.affix.AffixRegistry;
import c4.champions.common.affix.core.AffixBase;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/** 1.12 AffixFilterManager; the filters are RLCraft's config/champions/affixes.json (a jar resource). */
public class AffixFilterManager {
   private static final Map<String, AffixFilter> FILTERS = Maps.newHashMap();
   private static final Map<String, Set<String>> ENTITY_AFFIX_MAP = Maps.newHashMap();

   @Nullable
   public static AffixFilter getAffixFilter(String identifier) {
      return FILTERS.get(identifier);
   }

   public static boolean hasAffixFilter(String identifier) {
      return getAffixFilter(identifier) != null;
   }

   public static boolean isValidAffix(AffixBase affix, Mob entityLiving, int tier) {
      AffixFilter filter = getAffixFilter(affix.getIdentifier());
      boolean hasTier = affix.getTier() <= tier;
      if (filter != null) {
         hasTier = filter.getTier() <= tier;
         return filter.isEnabled() && hasTier && !isEntityBlacklisted(filter, entityLiving);
      }
      return hasTier;
   }

   public static boolean isEntityBlacklisted(@Nonnull AffixFilter filter, Entity entity) {
      ResourceLocation rl = EntityType.getKey(entity.getType());
      for (String key : filter.getEntityBlacklist()) {
         if (key.equals(rl.toString())) {
            return true;
         }
      }
      return false;
   }

   @Nonnull
   public static Set<String> getPresetAffixesForEntity(Entity entity) {
      ResourceLocation rl = EntityType.getKey(entity.getType());
      return ENTITY_AFFIX_MAP.getOrDefault(rl.toString(), Sets.newHashSet());
   }

   public static void readAffixFiltersFromJson() {
      AffixFilter[] filters;
      try (Reader r = new InputStreamReader(AffixFilterManager.class.getResourceAsStream("/champions/config/affixes.json"), StandardCharsets.UTF_8)) {
         filters = new Gson().fromJson(r, AffixFilter[].class);
      } catch (Exception e) {
         Champions.logger.error("Could not read champions/affixes.json, using defaults", e);
         filters = buildDefaultAffixFilters();
      }
      for (AffixFilter filter : filters) {
         FILTERS.put(filter.getIdentifier(), filter);
         for (String entityName : filter.getAlwaysOnEntity()) {
            Set<String> affixes = ENTITY_AFFIX_MAP.getOrDefault(entityName, Sets.newHashSet());
            affixes.add(filter.getIdentifier());
            ENTITY_AFFIX_MAP.putIfAbsent(entityName, affixes);
         }
      }
   }

   private static AffixFilter[] buildDefaultAffixFilters() {
      List<AffixFilter> filters = Lists.newArrayList();
      for (AffixBase aff : AffixRegistry.getAllAffixes()) {
         filters.add(new AffixFilter(aff.getIdentifier(), true, new String[0], new String[0], aff.getTier()));
      }
      return filters.toArray(new AffixFilter[0]);
   }
}
