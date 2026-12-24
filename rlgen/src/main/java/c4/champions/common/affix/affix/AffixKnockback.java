package c4.champions.common.affix.affix;

import c4.champions.common.affix.core.AffixBase;
import c4.champions.common.affix.core.AffixCategory;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.config.ConfigHandler;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;

/** 1.12 AffixKnockback: 5x knockback and slowness III for 5 s on whatever the champion knocks back */
public class AffixKnockback extends AffixBase {
   public AffixKnockback() {
      super("knockback", AffixCategory.CC);
   }

   @Override
   public void onKnockback(Mob entity, IChampionship cap, LivingKnockBackEvent evt) {
      evt.setStrength(evt.getStrength() * (float)ConfigHandler.affix.knockback.multiplier);
      evt.getEntity().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
   }
}
