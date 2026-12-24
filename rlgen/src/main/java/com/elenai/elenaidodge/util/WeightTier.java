package com.elenai.elenaidodge.util;

/** 1.12 WeightTier */
public class WeightTier {
   private double entryWeight;
   private double force;
   private int cooldown;

   public WeightTier(double entryWeight, int cooldown, double force) {
      this.entryWeight = entryWeight;
      this.force = force;
      this.cooldown = cooldown;
   }

   public double getEntryWeight() {
      return this.entryWeight;
   }

   public double getForce() {
      return this.force;
   }

   public int getCooldown() {
      return this.cooldown;
   }
}
