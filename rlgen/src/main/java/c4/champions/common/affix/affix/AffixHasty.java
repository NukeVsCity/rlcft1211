package c4.champions.common.affix.affix;

import c4.champions.common.affix.core.AffixBase;
import c4.champions.common.affix.core.AffixCategory;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.config.ConfigHandler;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** 1.12 AffixHasty: +0.25 base movement speed */
public class AffixHasty extends AffixBase {
   public AffixHasty() {
      super("hasty", AffixCategory.OFFENSE);
   }

   @Override
   public void onInitialSpawn(Mob entity, IChampionship cap) {
      AttributeInstance speed = entity.getAttribute(Attributes.MOVEMENT_SPEED);
      speed.setBaseValue(speed.getBaseValue() + ConfigHandler.affix.hasty.movementBonus);
   }

   @Override
   public boolean canApply(Mob entity) {
      return entity.getAttribute(Attributes.MOVEMENT_SPEED) != null;
   }
}
