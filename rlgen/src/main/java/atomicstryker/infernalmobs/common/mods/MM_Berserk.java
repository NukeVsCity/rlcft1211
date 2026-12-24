package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;

/** 1.12 MM_Berserk */
public class MM_Berserk extends MobModifier {
   private static String[] suffix = new String[]{"ofRecklessness", "theRaging", "ofSmashing"};
   private static String[] prefix = new String[]{"reckless", "raging", "smashing"};

   public MM_Berserk() {
   }

   public MM_Berserk(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "Berserk";
   }

   private static Class<?>[] disallowed = new Class[]{Creeper.class};

   @Override
   public float onAttack(LivingEntity entity, DamageSource source, float damage) {
      if (entity != null) {
         source.getEntity().hurt(source.getEntity().damageSources().generic(), damage);
         damage *= 2.0F;
         damage = InfernalMobsCore.instance().getLimitedDamage(damage);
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
