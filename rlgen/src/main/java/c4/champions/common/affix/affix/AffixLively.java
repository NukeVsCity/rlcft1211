package c4.champions.common.affix.affix;

import c4.champions.common.affix.core.AffixBase;
import c4.champions.common.affix.core.AffixCategory;
import c4.champions.common.affix.core.AffixNBT;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.config.ConfigHandler;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;

/** 1.12 AffixLively: heals 1/s (5/s without a target) unless hit in the last 3 s */
public class AffixLively extends AffixBase {
   public AffixLively() {
      super("lively", AffixCategory.DEFENSE);
   }

   @Override
   public void onUpdate(Mob entity, IChampionship cap) {
      if (!entity.level().isClientSide) {
         AffixNBT.Integer lastAttackTime = AffixNBT.getData(cap, this.getIdentifier(), AffixNBT.Integer::new);
         if ((long)(lastAttackTime.num + ConfigHandler.affix.lively.cooldown * 20) < entity.level().getGameTime() && entity.tickCount % 20 == 0) {
            double healAmount = ConfigHandler.affix.lively.healAmount;
            if (entity.getTarget() == null) {
               healAmount *= ConfigHandler.affix.lively.passiveMultiplier;
            }
            entity.heal((float)healAmount);
         }
      }
   }

   @Override
   public float onDamaged(Mob entity, IChampionship cap, DamageSource source, float amount, float newAmount) {
      AffixNBT.Integer lastAttackTime = AffixNBT.getData(cap, this.getIdentifier(), AffixNBT.Integer::new);
      lastAttackTime.num = (int)entity.level().getGameTime();
      lastAttackTime.saveData(entity);
      return super.onDamaged(entity, cap, source, amount, newAmount);
   }
}
