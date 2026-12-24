package com.oblivioussp.spartanweaponry.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 1.12 SoundRegistry */
public final class SoundRegistry {
   public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, "spartanweaponry");
   public static final DeferredHolder<SoundEvent, SoundEvent> CROSSBOW_LOAD = reg("crossbow_load");
   public static final DeferredHolder<SoundEvent, SoundEvent> CROSSBOW_FIRE = reg("crossbow_fire");
   public static final DeferredHolder<SoundEvent, SoundEvent> THROWING_WEAPON_THROW = reg("throwing_weapon_throw");
   public static final DeferredHolder<SoundEvent, SoundEvent> THROWING_WEAPON_HIT = reg("throwing_weapon_hit");
   public static final DeferredHolder<SoundEvent, SoundEvent> THROWING_WEAPON_RETURN = reg("throwing_weapon_return");
   public static final DeferredHolder<SoundEvent, SoundEvent> BOOMERANG_THROW = reg("boomerang_throw");
   public static final DeferredHolder<SoundEvent, SoundEvent> BOOMERANG_FLIGHT = reg("boomerang_flight");

   private SoundRegistry() {
   }

   private static DeferredHolder<SoundEvent, SoundEvent> reg(String name) {
      return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("spartanweaponry", name)));
   }
}
