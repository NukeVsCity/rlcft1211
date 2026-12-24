package net.silentchaos512.scalinghealth.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

/** 1.12 MobPotionMap ("Mob Potions": potion, minimum difficulty, level). */
public class MobPotionMap {
   List<MobPotionMap.PotionEntry> list = new ArrayList<>();
   List<MobPotionMap.PotionEntry> temp = new ArrayList<>();

   public void put(Holder<MobEffect> potion, int weight, int amplifier) {
      this.list.add(new MobPotionMap.PotionEntry(potion, weight, amplifier));
   }

   public void clear() {
      this.list.clear();
   }

   public MobPotionMap.PotionEntry getRandom(Random rand, int maxWeight) {
      this.temp.clear();
      for (MobPotionMap.PotionEntry pot : this.list) {
         if (pot.cost <= maxWeight) {
            this.temp.add(pot);
         }
      }
      return this.temp.isEmpty() ? null : this.temp.get(rand.nextInt(this.temp.size()));
   }

   public static class PotionEntry {
      public final Holder<MobEffect> potion;
      public final int cost;
      public final int amplifier;

      public PotionEntry(Holder<MobEffect> potion, int cost, int amplifier) {
         this.potion = potion;
         this.cost = cost;
         this.amplifier = amplifier;
      }
   }
}
