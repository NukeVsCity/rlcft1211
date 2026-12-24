package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;

/** 1.12 MM_Lifesteal */
public class MM_Lifesteal extends MobModifier {
   private static String[] suffix = new String[]{"theVampire", "ofTransfusion", "theBloodsucker"};
   private static String[] prefix = new String[]{"vampiric", "transfusing", "bloodsucking"};

   public MM_Lifesteal() {
   }

   public MM_Lifesteal(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "LifeSteal";
   }

   private static Class<?>[] disallowed = new Class[]{Creeper.class};

   @Override
   public float onAttack(LivingEntity entity, DamageSource source, float damage) {
      LivingEntity mob = (LivingEntity)source.getEntity();
      if (entity != null && mob.getHealth() < this.getActualMaxHealth(mob)) {
         InfernalMobsCore.instance().setEntityHealthPastMax(mob, mob.getHealth() + damage);
      }
      return super.onAttack(entity, source, damage);
   }

   @Override
   public Class<?>[] getBlackListMobClasses() {
      return disallowed;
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
