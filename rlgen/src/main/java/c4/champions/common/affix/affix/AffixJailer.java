package c4.champions.common.affix.affix;

import c4.champions.common.affix.core.AffixBase;
import c4.champions.common.affix.core.AffixCategory;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.config.ConfigHandler;
import c4.champions.common.entity.EntityJail;
import c4.champions.common.init.ChampionsRegistry;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** 1.12 AffixJailer: 20% of attacks jail the target (Jailed effect + a jail entity for 3 s) */
public class AffixJailer extends AffixBase {
   public AffixJailer() {
      super("jailer", AffixCategory.CC);
   }

   @Override
   public void onAttack(Mob entity, IChampionship cap, LivingEntity target, DamageSource source, float amount, LivingIncomingDamageEvent evt) {
      if (!entity.level().isClientSide && (double)entity.getRandom().nextFloat() < ConfigHandler.affix.jailer.chance
         && !target.hasEffect(ChampionsRegistry.JAILED)) {
         target.addEffect(new MobEffectInstance(ChampionsRegistry.JAILED, 5, 0, false, false));
         EntityJail jail = new EntityJail(entity.level(), target.getX(), target.getY(), target.getZ());
         jail.setPrisoner(target);
         entity.level().addFreshEntity(jail);
      }
   }

   @Override
   public boolean canApply(Mob entity) {
      return !(entity instanceof Creeper);
   }
}
