package c4.champions.common.loot;

import c4.champions.common.capability.CapabilityChampionship;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.init.ChampionsRegistry;
import c4.champions.common.util.ChampionHelper;
import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

/**
 * 1.12 EntityIsChampion, the loot entity property {@code champions:is_champion} (tier, min_tier, max_tier). 1.21 has no custom entity
 * properties, so it is a loot condition of its own that tests the "this" entity.
 */
public record EntityIsChampion(int tier, int minTier, int maxTier) implements LootItemCondition {
   public static final MapCodec<EntityIsChampion> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
      Codec.INT.optionalFieldOf("tier", 0).forGetter(EntityIsChampion::tier),
      Codec.INT.optionalFieldOf("min_tier", 0).forGetter(EntityIsChampion::minTier),
      Codec.INT.optionalFieldOf("max_tier", 0).forGetter(EntityIsChampion::maxTier)).apply(i, EntityIsChampion::new));

   @Override
   public LootItemConditionType getType() {
      return ChampionsRegistry.IS_CHAMPION.get();
   }

   @Override
   public Set<LootContextParam<?>> getReferencedContextParams() {
      return ImmutableSet.of(LootContextParams.THIS_ENTITY);
   }

   @Override
   public boolean test(LootContext ctx) {
      Entity entityIn = ctx.getParamOrNull(LootContextParams.THIS_ENTITY);
      if (entityIn != null && ChampionHelper.isValidChampion(entityIn)) {
         IChampionship chp = CapabilityChampionship.getChampionship((Mob)entityIn);
         if (chp != null && ChampionHelper.isElite(chp.getRank())) {
            int t = chp.getRank().getTier();
            if (this.tier != 0) {
               return this.tier == t;
            }
            return (this.minTier == 0 || t >= this.minTier) && (this.maxTier == 0 || t <= this.maxTier);
         }
      }
      return false;
   }
}
