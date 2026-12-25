package c4.champions.common.capability;

import c4.champions.common.affix.filter.AffixFilter;
import c4.champions.common.affix.filter.AffixFilterManager;
import c4.champions.common.rank.Rank;
import c4.champions.common.rank.RankManager;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.common.util.INBTSerializable;

/**
 * 1.12 Championship, stored as the attachment champions:championship (1.12 capability champions:championship with the same NBT:
 * tier, affixes [{identifier, data}], name).
 */
public class Championship implements IChampionship, INBTSerializable<CompoundTag> {
   private Map<String, CompoundTag> affixData = Maps.newHashMap();
   private Rank rank = null;
   private String name;

   @Override
   public Rank getRank() {
      return this.rank;
   }

   @Override
   public void setRank(Rank rank) {
      this.rank = rank;
   }

   @Override
   public ImmutableSet<String> getAffixes() {
      return ImmutableSet.copyOf(this.affixData.keySet());
   }

   @Override
   public void setAffixData(String identifier, CompoundTag compound) {
      this.affixData.replace(identifier, compound);
   }

   @Override
   public void setAffixes(Set<String> affixes) {
      Map<String, CompoundTag> newData = Maps.newHashMap();
      for (String s : affixes) {
         newData.put(s, new CompoundTag());
      }
      this.affixData = newData;
   }

   @Override
   public ImmutableMap<String, CompoundTag> getAffixData() {
      return ImmutableMap.copyOf(this.affixData);
   }

   @Override
   public void setAffixData(Map<String, CompoundTag> affixes) {
      this.affixData = affixes;
   }

   @Nullable
   @Override
   public CompoundTag getAffixData(String identifier) {
      return this.affixData.get(identifier);
   }

   @Override
   public void setName(String name) {
      this.name = name;
   }

   @Override
   public String getName() {
      return this.name;
   }

   /** 1.12 CapabilityChampionship storage writeNBT */
   @Override
   public CompoundTag serializeNBT(HolderLookup.Provider provider) {
      CompoundTag compound = new CompoundTag();
      if (this.rank != null) {
         if (this.rank.getTier() > 0) {
            ListTag list = new ListTag();
            for (String id : this.getAffixes()) {
               CompoundTag tag = new CompoundTag();
               tag.putString("identifier", id);
               tag.put("data", this.getAffixData(id));
               list.add(tag);
            }
            compound.put("affixes", list);
            compound.putString("name", this.name == null ? "" : this.name);
         }
         compound.putInt("tier", this.rank.getTier());
      }
      return compound;
   }

   /** 1.12 readNBT */
   @Override
   public void deserializeNBT(HolderLookup.Provider provider, CompoundTag compound) {
      if (compound.contains("tier")) {
         int tier = compound.getInt("tier");
         this.setRank(RankManager.getRankForTier(tier));
         if (tier > 0) {
            ListTag list = compound.getList("affixes", Tag.TAG_COMPOUND);
            Map<String, CompoundTag> affixes = Maps.newHashMap();
            for (int i = 0; i < list.size(); i++) {
               CompoundTag tag = list.getCompound(i);
               String id = tag.getString("identifier");
               AffixFilter filter = AffixFilterManager.getAffixFilter(id);
               if (filter != null && filter.isEnabled()) {
                  affixes.put(id, tag.getCompound("data"));
               }
            }
            this.setAffixData(affixes);
            this.setName(compound.getString("name"));
         }
      }
   }
}
