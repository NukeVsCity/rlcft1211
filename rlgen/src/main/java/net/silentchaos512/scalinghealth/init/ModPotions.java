package net.silentchaos512.scalinghealth.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.scalinghealth.ScalingHealth;
import net.silentchaos512.scalinghealth.potion.PotionBandaged;

/** 1.12 ModPotions */
public class ModPotions {
   public static final DeferredRegister<MobEffect> POTIONS = DeferredRegister.create(Registries.MOB_EFFECT, ScalingHealth.MOD_ID_LOWER);
   public static final DeferredHolder<MobEffect, PotionBandaged> bandaged = POTIONS.register("bandaged", PotionBandaged::new);
}
