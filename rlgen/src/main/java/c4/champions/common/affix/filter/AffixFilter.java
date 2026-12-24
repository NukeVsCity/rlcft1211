package c4.champions.common.affix.filter;

/** 1.12 AffixFilter (an entry of champions/affixes.json) */
public class AffixFilter {
   private final String identifier;
   private final boolean enabled;
   private final String[] entityBlacklist;
   private final String[] alwaysOnEntity;
   private final int tier;

   public AffixFilter(String identifier, boolean enabled, String[] entityBlacklist, String[] alwaysOnEntity, int tier) {
      this.identifier = identifier;
      this.enabled = enabled;
      this.entityBlacklist = entityBlacklist;
      this.alwaysOnEntity = alwaysOnEntity;
      this.tier = tier;
   }

   public String getIdentifier() {
      return this.identifier;
   }

   public String[] getEntityBlacklist() {
      return this.entityBlacklist == null ? new String[0] : this.entityBlacklist;
   }

   public String[] getAlwaysOnEntity() {
      return this.alwaysOnEntity == null ? new String[0] : this.alwaysOnEntity;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public int getTier() {
      return this.tier;
   }
}
