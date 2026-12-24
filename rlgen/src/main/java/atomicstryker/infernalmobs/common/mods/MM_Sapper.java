package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/** 1.12 MM_Sapper */
public class MM_Sapper extends MobModifier {
   private static String[] suffix = new String[]{"ofHunger", "thePaleRider"};
   private static String[] prefix = new String[]{"hungering", "starving"};

   public MM_Sapper() {
   }

   public MM_Sapper(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "Sapper";
   }

   @Override
   public float onHurt(LivingEntity mob, DamageSource source, float damage) {
      if (source.getEntity() instanceof LivingEntity ent && InfernalMobsCore.instance().getIsEntityAllowedTarget(ent)) {
         if (!ent.hasEffect(MobEffects.HUNGER)) ent.addEffect(new MobEffectInstance(MobEffects.HUNGER, 120, 0));
      }
      return super.onHurt(mob, source, damage);
   }

   @Override
   public float onAttack(LivingEntity entity, DamageSource source, float damage) {
      if (entity != null && InfernalMobsCore.instance().getIsEntityAllowedTarget(entity) && !entity.hasEffect(MobEffects.POISON)) {
         entity.addEffect(new MobEffectInstance(MobEffects.HUNGER, 120, 0));
      }
      return super.onAttack(entity, source, damage);
   }

   @Override
   protected String[] getModNameSuffix() {
      return suffix;
   }

   @Override
   protected String[] getModNamePrefix() {
      return prefix;
   }
}
