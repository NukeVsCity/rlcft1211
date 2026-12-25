package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/** 1.12 MM_Wither */
public class MM_Wither extends MobModifier {
   private static String[] suffix = new String[]{"ofDarkSkulls", "Doomskull"};
   private static String[] prefix = new String[]{"withering"};

   public MM_Wither() {
   }

   public MM_Wither(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "Wither";
   }

   @Override
   public float onHurt(LivingEntity mob, DamageSource source, float damage) {
      if (source.getEntity() instanceof LivingEntity ent && InfernalMobsCore.instance().getIsEntityAllowedTarget(ent) && !LegacyHelper.isIndirect(source)) {
         ent.addEffect(new MobEffectInstance(MobEffects.WITHER, 120, 0));
      }
      return super.onHurt(mob, source, damage);
   }

   @Override
   public float onAttack(LivingEntity entity, DamageSource source, float damage) {
      if (entity != null && InfernalMobsCore.instance().getIsEntityAllowedTarget(entity)) {
         entity.addEffect(new MobEffectInstance(MobEffects.WITHER, 120, 0));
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
