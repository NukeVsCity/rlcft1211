package c4.champions.common.affix.affix;

import c4.champions.common.affix.core.AffixBase;
import c4.champions.common.affix.core.AffixCategory;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.config.ConfigHandler;
import c4.champions.common.init.ChampionsRegistry;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** 1.12 AffixScrapper: 40% of attacks give Injured for 10 s */
public class AffixScrapper extends AffixBase {
   public AffixScrapper() {
      super("scrapper", AffixCategory.OFFENSE);
   }

   @Override
   public void onAttack(Mob entity, IChampionship cap, LivingEntity target, DamageSource source, float amount, LivingIncomingDamageEvent evt) {
      if (!entity.level().isClientSide && (double)entity.getRandom().nextFloat() < ConfigHandler.affix.scrapper.chance) {
         target.addEffect(new MobEffectInstance(ChampionsRegistry.INJURED, 200, 0));
      }
   }

   @Override
   public boolean canApply(Mob entity) {
      return !(entity instanceof Creeper);
   }
}
