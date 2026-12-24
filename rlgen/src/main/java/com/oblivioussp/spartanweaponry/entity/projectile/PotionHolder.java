package com.oblivioussp.spartanweaponry.entity.projectile;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.util.RandomSource;

/** The 1.12 tipped projectile potion (PotionType + custom effects) as 1.21 PotionContents, with the 1.12 particle code. */
final class PotionHolder {
   PotionContents contents = PotionContents.EMPTY;

   boolean isEmpty() {
      return this.contents.potion().isEmpty() && this.contents.customEffects().isEmpty();
   }

   void set(ItemStack stack) {
      this.contents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
   }

   void clear() {
      this.contents = PotionContents.EMPTY;
   }

   void add(MobEffectInstance effect) {
      List<MobEffectInstance> l = new ArrayList<>(this.contents.customEffects());
      l.add(effect);
      this.contents = new PotionContents(this.contents.potion(), this.contents.customColor(), l);
   }

   int color() {
      return this.isEmpty() ? 0 : this.contents.getColor();
   }

   void applyTo(ItemStack stack) {
      if (!this.isEmpty()) {
         stack.set(DataComponents.POTION_CONTENTS, this.contents);
      }
   }

   void save(CompoundTag tag) {
      if (!this.isEmpty()) {
         PotionContents.CODEC.encodeStart(NbtOps.INSTANCE, this.contents).result().ifPresent(t -> tag.put("potion_contents", t));
      }
   }

   void load(CompoundTag tag) {
      if (tag.contains("potion_contents")) {
         PotionContents.CODEC.parse(NbtOps.INSTANCE, tag.get("potion_contents")).result().ifPresent(c -> this.contents = c);
      }
   }

   /** spawnPotionParticles: SPELL_MOB in the colour */
   static void particles(Entity e, int color, int count) {
      if (color != 0 && count > 0) {
         RandomSource rand = e.getRandom();
         for (int j = 0; j < count; j++) {
            e.level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, color), e.getX() + (rand.nextDouble() - 0.5) * e.getBbWidth(),
               e.getY() + rand.nextDouble() * e.getBbHeight(), e.getZ() + (rand.nextDouble() - 0.5) * e.getBbWidth(), 0.0, 0.0, 0.0);
         }
      }
   }
}
