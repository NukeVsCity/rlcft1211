package c4.champions.common.potion;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** 1.12 PotionInjured (heals 40% less and takes 40% more damage: EventHandlerCommon) */
public class PotionInjured extends MobEffect {
   public PotionInjured() {
      super(MobEffectCategory.HARMFUL, 9240631);
   }
}
