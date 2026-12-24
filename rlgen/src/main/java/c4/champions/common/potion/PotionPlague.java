package c4.champions.common.potion;

import c4.champions.common.config.ConfigHandler;
import javax.annotation.Nonnull;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** 1.12 PotionPlague: every tick, gives the infection potion (RLCraft: poison 200 ticks) when missing, plus a little exhaustion */
public class PotionPlague extends MobEffect {
   private static Holder<MobEffect> INFECTION = MobEffects.WITHER;

   public PotionPlague() {
      super(MobEffectCategory.HARMFUL, 2046740);
   }

   public static void setInfectionPotion(Holder<MobEffect> potion) {
      INFECTION = potion;
   }

   public static Holder<MobEffect> getInfectionPotion() {
      return INFECTION;
   }

   @Override
   public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
      return true;
   }

   @Override
   public boolean applyEffectTick(@Nonnull LivingEntity entityLivingBaseIn, int amplifier) {
      if (!entityLivingBaseIn.level().isClientSide) {
         if (!entityLivingBaseIn.hasEffect(INFECTION)) {
            entityLivingBaseIn.addEffect(new MobEffectInstance(INFECTION, ConfigHandler.affix.plagued.infectDuration, ConfigHandler.affix.plagued.infectPower - 1));
         }
         if (entityLivingBaseIn instanceof Player p) {
            p.causeFoodExhaustion(0.0025F);
         }
      }
      return true;
   }
}
