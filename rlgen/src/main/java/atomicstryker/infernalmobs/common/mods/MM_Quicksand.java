package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/** 1.12 MM_Quicksand */
public class MM_Quicksand extends MobModifier {
   private static String[] suffix = new String[]{"ofYouCantRun", "theSlowingB"};
   private static String[] prefix = new String[]{"slowing", "Quicksand"};

   public MM_Quicksand() {
   }

   public MM_Quicksand(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "Quicksand";
   }

   int ticker = 0;

   @Override
   public boolean onUpdate(LivingEntity mob) {
      if (this.hasSteadyTarget()
         && InfernalMobsCore.instance().getIsEntityAllowedTarget(this.getMobTarget())
         && LegacyHelper.canEntityBeSeen(mob, this.getMobTarget())
         && ++this.ticker == 50) {
         this.ticker = 0;
         this.getMobTarget().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 0));
      }
      return super.onUpdate(mob);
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
