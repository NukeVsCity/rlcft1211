package shieldbreak.handlers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import shieldbreak.core.ShieldBreak;
import shieldbreak.util.PotionEntry;

/**
 * 1.12 ModConfig with RLCraft 2.9.3 config/shieldbreak.cfg hard coded. Effects are looked up when first needed; a missing one is skipped
 * with a warning like in 1.12 (potioncore:vulnerable until Potion Core is ported; 1.12 "slowness" is 1.21 "slowness").
 */
public class ModConfig {
   public static final ServerConfig server = new ServerConfig();

   public static class ServerConfig {
      private List<PotionEntry> attackerParry = null;
      private List<PotionEntry> defenderParry = null;
      private List<PotionEntry> attackerBreak = null;
      private List<PotionEntry> defenderBreak = null;
      public float damageMinimumThreshold = 1.0F;
      public float damageMaximumThreshold = 20.0F;
      public float damageDurabilityScaling = 100.0F;
      public int cooldownTicksMinimum = 5;
      public int cooldownTicksMaximum = 60;
      public float cooldownTicksScaling = 10.0F;
      public int parryTickRange = 10;
      public int unbreakableShieldDurability = 3000;
      public int shieldRaiseTickDelay = 2;
      public float shieldBypassChance = 0.25F;
      public int shieldBypassCooldown = 100;
      public boolean alwaysResetActiveHand = true;
      public String[] potionEffectAttackerParry = new String[]{"minecraft:slowness,40,2", "potioncore:vulnerable,40,1"};
      public String[] potionEffectDefenderParry = new String[0];
      public String[] potionEffectAttackerBreak = new String[0];
      public String[] potionEffectDefenderBreak = new String[]{"lycanitesmobs:instability,10,0", "potioncore:vulnerable,40,1", "minecraft:slowness,40,2"};
      public float knockbackParry = 1.0F;
      public float knockbackNormal = 0.5F;
      public float knockbackBreak = 0.25F;

      @Nullable
      public List<PotionEntry> getEffectAttackerParry() {
         if (this.attackerParry == null && this.potionEffectAttackerParry.length > 0) {
            this.attackerParry = this.getPotionEffectFromString(this.potionEffectAttackerParry);
         }
         return this.attackerParry;
      }

      @Nullable
      public List<PotionEntry> getEffectDefenderParry() {
         if (this.defenderParry == null && this.potionEffectDefenderParry.length > 0) {
            this.defenderParry = this.getPotionEffectFromString(this.potionEffectDefenderParry);
         }
         return this.defenderParry;
      }

      @Nullable
      public List<PotionEntry> getEffectAttackerBreak() {
         if (this.attackerBreak == null && this.potionEffectAttackerBreak.length > 0) {
            this.attackerBreak = this.getPotionEffectFromString(this.potionEffectAttackerBreak);
         }
         return this.attackerBreak;
      }

      @Nullable
      public List<PotionEntry> getEffectDefenderBreak() {
         if (this.defenderBreak == null && this.potionEffectDefenderBreak.length > 0) {
            this.defenderBreak = this.getPotionEffectFromString(this.potionEffectDefenderBreak);
         }
         return this.defenderBreak;
      }

      @Nullable
      private List<PotionEntry> getPotionEffectFromString(String[] entryList) {
         try {
            List<PotionEntry> returnable = new ArrayList<>();
            for (String entryUnclean : entryList) {
               if (!entryUnclean.isEmpty()) {
                  String[] entry = Arrays.stream(entryUnclean.split(",")).map(String::trim).toArray(String[]::new);
                  ResourceLocation id = ResourceLocation.tryParse(entry[0]);
                  Optional<Holder.Reference<MobEffect>> potion = id == null ? Optional.empty() : BuiltInRegistries.MOB_EFFECT.getHolder(id);
                  if (potion.isEmpty()) {
                     ShieldBreak.logger.warn("Invalid potion name: " + entry[0]);
                  } else {
                     returnable.add(new PotionEntry(potion.get(), Integer.parseInt(entry[1]), Integer.parseInt(entry[2])));
                  }
               }
            }
            return returnable.isEmpty() ? null : returnable;
         } catch (Exception e) {
            ShieldBreak.logger.warn("Failed to parse config entry: " + e);
            return null;
         }
      }
   }
}
