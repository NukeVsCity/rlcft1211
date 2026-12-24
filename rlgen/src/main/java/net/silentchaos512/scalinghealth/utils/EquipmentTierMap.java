package net.silentchaos512.scalinghealth.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.scalinghealth.ScalingHealth;

/** 1.12 EquipmentTierMap (blight equipment per tier). */
public class EquipmentTierMap {
   public final int tierCount;
   public final EquipmentSlot slot;
   List<List<ItemStack>> sets;

   public EquipmentTierMap(int tierCount, EquipmentSlot slot) {
      this.tierCount = tierCount;
      this.slot = slot;
      this.sets = new ArrayList<>();
      for (int i = 0; i < tierCount; i++) {
         this.sets.add(new ArrayList<>());
      }
   }

   public void put(ItemStack stack, int tier) {
      if (tier >= 0 && tier < this.tierCount) {
         this.sets.get(tier).add(stack);
      } else {
         throw new IllegalArgumentException("tier must be between 0 and " + this.tierCount);
      }
   }

   public ItemStack getRandom(int tier) {
      if (tier >= 0 && tier < this.tierCount) {
         List<ItemStack> list = this.sets.get(tier);
         if (list.isEmpty()) {
            return ItemStack.EMPTY;
         }
         Random rand = ScalingHealth.random;
         // StackProducer.get: a copy of the stack
         return list.get(rand.nextInt(list.size())).copy();
      } else {
         throw new IllegalArgumentException("tier must be between 0 and " + this.tierCount);
      }
   }
}
