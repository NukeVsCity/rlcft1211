package c4.champions.common.affix.affix;

import c4.champions.common.affix.core.AffixBase;
import c4.champions.common.affix.core.AffixCategory;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.config.ConfigHandler;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;

/** 1.12 AffixDampening: indirect damage (EntityDamageSourceIndirect: arrows, potions, ...) reduced by 80% */
public class AffixDampening extends AffixBase {
   public AffixDampening() {
      super("dampening", AffixCategory.DEFENSE);
   }

   @Override
   public float onHurt(Mob entity, IChampionship cap, DamageSource source, float amount, float newAmount) {
      return source.getDirectEntity() != source.getEntity() ? newAmount * (float)(1.0 - ConfigHandler.affix.dampening.damageReduction) : newAmount;
   }
}
