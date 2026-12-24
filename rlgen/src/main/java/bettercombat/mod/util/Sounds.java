package bettercombat.mod.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 1.12 Sounds: bettercombatmod:player.swordslash and player.criticalstrike */
public class Sounds {
   public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, BetterCombatMod.MODID);
   public static final DeferredHolder<SoundEvent, SoundEvent> SWORD_SLASH = registerSound("player.swordslash");
   public static final DeferredHolder<SoundEvent, SoundEvent> CRITICAL_STRIKE = registerSound("player.criticalstrike");

   private static DeferredHolder<SoundEvent, SoundEvent> registerSound(String soundName) {
      return SOUNDS.register(soundName, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(BetterCombatMod.MODID, soundName)));
   }
}
