package com.elenai.elenaidodge.init;

import com.elenai.elenaidodge.ElenaiDodge;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 1.12 PotionInit: the seven effects (BasePotion: name, bad, colour, icon index) and the potion types with their brewing mixes. */
public class PotionInit {
   public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, ElenaiDodge.MODID);
   public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(Registries.POTION, ElenaiDodge.MODID);

   public static final DeferredHolder<MobEffect, MobEffect> FORCEFUL_EFFECT = effect("forceful", false, 5883132);
   public static final DeferredHolder<MobEffect, MobEffect> FEEBLE_EFFECT = effect("feeble", true, 8714579);
   public static final DeferredHolder<MobEffect, MobEffect> CAN_DODGE_EFFECT = effect("can_dodge", false, 197223223);
   public static final DeferredHolder<MobEffect, MobEffect> SLUGGISH_EFFECT = effect("sluggish", true, 1222513);
   public static final DeferredHolder<MobEffect, MobEffect> SKYSTRIDE_EFFECT = effect("skystride", false, 25324595);
   public static final DeferredHolder<MobEffect, MobEffect> NIMBLE_EFFECT = effect("nimble", false, 197223223);
   public static final DeferredHolder<MobEffect, MobEffect> CLIMBER_EFFECT = effect("climber", false, 8714579);

   public static final DeferredHolder<Potion, Potion> FORCEFUL = potion("forceful", "forceful", FORCEFUL_EFFECT, 3600, 0);
   public static final DeferredHolder<Potion, Potion> LONG_FORCEFUL = potion("long_forceful", "forceful", FORCEFUL_EFFECT, 9600, 0);
   public static final DeferredHolder<Potion, Potion> STRONG_FORCEFUL = potion("strong_forceful", "forceful", FORCEFUL_EFFECT, 1800, 1);
   public static final DeferredHolder<Potion, Potion> FEEBLE = potion("feeble", "feeble", FEEBLE_EFFECT, 3600, 0);
   public static final DeferredHolder<Potion, Potion> LONG_FEEBLE = potion("long_feeble", "feeble", FEEBLE_EFFECT, 9600, 0);
   public static final DeferredHolder<Potion, Potion> STRONG_FEEBLE = potion("strong_feeble", "feeble", FEEBLE_EFFECT, 1800, 1);
   public static final DeferredHolder<Potion, Potion> SLUGGISH = potion("sluggish", "sluggish", SLUGGISH_EFFECT, 3600, 0);
   public static final DeferredHolder<Potion, Potion> LONG_SLUGGISH = potion("long_sluggish", "sluggish", SLUGGISH_EFFECT, 9600, 0);
   public static final DeferredHolder<Potion, Potion> SKYSTRIDE = potion("skystride", "skystride", SKYSTRIDE_EFFECT, 3600, 0);
   public static final DeferredHolder<Potion, Potion> LONG_SKYSTRIDE = potion("long_skystride", "skystride", SKYSTRIDE_EFFECT, 9600, 0);

   private static DeferredHolder<MobEffect, MobEffect> effect(String name, boolean bad, int colour) {
      return EFFECTS.register(name, () -> new MobEffect(bad ? MobEffectCategory.HARMFUL : MobEffectCategory.BENEFICIAL, colour) {
      });
   }

   private static DeferredHolder<Potion, Potion> potion(String id, String name, DeferredHolder<MobEffect, MobEffect> effect, int duration, int amp) {
      return POTIONS.register(id, () -> new Potion(name, new MobEffectInstance(effect, duration, amp)));
   }

   /** 1.12 registerPotionMixes */
   public static void registerPotionMixes(RegisterBrewingRecipesEvent event) {
      PotionBrewing.Builder b = event.getBuilder();
      b.addMix(Potions.SWIFTNESS, Items.FEATHER, FORCEFUL);
      b.addMix(Potions.LONG_SWIFTNESS, ItemInit.IRON_FEATHER.get(), LONG_FORCEFUL);
      b.addMix(Potions.STRONG_SWIFTNESS, ItemInit.IRON_FEATHER.get(), STRONG_FORCEFUL);
      b.addMix(FORCEFUL, Items.REDSTONE, LONG_FORCEFUL);
      b.addMix(FORCEFUL, Items.GLOWSTONE_DUST, STRONG_FORCEFUL);
      b.addMix(Potions.SLOWNESS, ItemInit.IRON_FEATHER.get(), FEEBLE);
      b.addMix(Potions.LONG_SLOWNESS, ItemInit.IRON_FEATHER.get(), LONG_FEEBLE);
      b.addMix(FEEBLE, Items.REDSTONE, LONG_FEEBLE);
      b.addMix(FEEBLE, Items.GLOWSTONE_DUST, STRONG_FEEBLE);
   }
}
