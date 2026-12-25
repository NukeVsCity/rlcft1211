package c4.champions.common.capability;

import c4.champions.common.rank.Rank;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;

/** 1.12 IChampionship */
public interface IChampionship {
   Rank getRank();

   void setRank(Rank rank);

   ImmutableSet<String> getAffixes();

   void setAffixData(String identifier, CompoundTag compound);

   void setAffixes(Set<String> affixes);

   ImmutableMap<String, CompoundTag> getAffixData();

   void setAffixData(Map<String, CompoundTag> affixes);

   @Nullable
   CompoundTag getAffixData(String identifier);

   void setName(String name);

   String getName();
}
