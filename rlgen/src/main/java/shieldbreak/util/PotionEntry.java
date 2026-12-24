package shieldbreak.util;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

/** 1.12 PotionEntry */
public record PotionEntry(Holder<MobEffect> potion, int duration, int amplifier) {
}
