package net.silentchaos512.scalinghealth.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.scalinghealth.ScalingHealth;

/** 1.12 ModSounds */
public final class ModSounds {
   public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, ScalingHealth.MOD_ID_LOWER);
   public static final DeferredHolder<SoundEvent, SoundEvent> CURSED_HEART_USE = create("cursed_heart_use");
   public static final DeferredHolder<SoundEvent, SoundEvent> ENCHANTED_HEART_USE = create("enchanted_heart_use");
   public static final DeferredHolder<SoundEvent, SoundEvent> HEART_CONTAINER_USE = create("heart_container_use");
   public static final DeferredHolder<SoundEvent, SoundEvent> PLAYER_DIED = create("player_died");

   private ModSounds() {
   }

   private static DeferredHolder<SoundEvent, SoundEvent> create(String soundId) {
      return SOUNDS.register(soundId, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ScalingHealth.MOD_ID_LOWER, soundId)));
   }
}
