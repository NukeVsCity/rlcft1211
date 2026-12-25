package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/** 1.12 MM_Weakness */
public class MM_Weakness extends MobModifier {
   private static String[] suffix = new String[]{"ofApathy", "theDeceiver"};
   private static String[] prefix = new String[]{"apathetic", "deceiving"};

   public MM_Weakness() {
   }

   public MM_Weakness(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "Weakness";
   }

   @Override
   public float onHurt(LivingEntity mob, DamageSource source, float damage) {
      if (source.getEntity() instanceof LivingEntity ent && InfernalMobsCore.instance().getIsEntityAllowedTarget(ent)) {
         ent.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0));
      }
      return super.onHurt(mob, source, damage);
   }

   @Override
   public float onAttack(LivingEntity entity, DamageSource source, float damage) {
      if (entity != null && InfernalMobsCore.instance().getIsEntityAllowedTarget(entity)) {
         entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0));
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
