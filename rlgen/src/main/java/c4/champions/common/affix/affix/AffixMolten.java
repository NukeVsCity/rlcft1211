package c4.champions.common.affix.affix;

import c4.champions.common.affix.core.AffixBase;
import c4.champions.common.affix.core.AffixCategory;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.config.ConfigHandler;
import c4.champions.common.affix.ChampionsFireImmune;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.ai.goal.RestrictSunGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * 1.12 AffixMolten: fire immune, walks through lava and fire, hurt by water, sets its targets on fire for 10 s. 1.12 also flagged the
 * attack's damage source as magic (only witches resist that); 1.21 damage sources are immutable, so that flag is dropped.
 */
public class AffixMolten extends AffixBase {
   public AffixMolten() {
      super("molten", AffixCategory.OFFENSE);
   }

   @Override
   public void onSpawn(Mob entity, IChampionship cap) {
      entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, true, false));
      entity.setPathfindingMalus(PathType.WATER, -1.0F);
      entity.setPathfindingMalus(PathType.LAVA, 8.0F);
      entity.setPathfindingMalus(PathType.DANGER_FIRE, 0.0F);
      entity.setPathfindingMalus(PathType.DAMAGE_FIRE, 0.0F);
      entity.goalSelector.getAvailableGoals().removeIf(g -> g.getGoal() instanceof FleeSunGoal || g.getGoal() instanceof RestrictSunGoal);
      if (entity.getNavigation() instanceof GroundPathNavigation nav) {
         nav.setAvoidSun(false);
      }
   }

   @Override
   public void onUpdate(Mob entity, IChampionship cap) {
      if (!entity.level().isClientSide) {
         if (entity.tickCount % 20 == 0) {
            entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, true, false));
         }
         if (!ConfigHandler.affix.molten.waterResistant && entity.isInWaterRainOrBubble()) {
            entity.hurt(entity.damageSources().drown(), 1.0F);
         }
      }
      if (!entity.fireImmune()) {
         ((ChampionsFireImmune)entity).champions$setFireImmune(true);
      }
   }

   @Override
   public void onAttack(Mob entity, IChampionship cap, LivingEntity target, DamageSource source, float amount, LivingIncomingDamageEvent evt) {
      target.igniteForSeconds(10);
   }
}
