package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** 1.12 MM_Vengeance */
public class MM_Vengeance extends MobModifier {
   private static String[] suffix = new String[]{"ofRetribution", "theThorned", "ofStrikingBack"};
   private static String[] prefix = new String[]{"thorned", "thorny", "spiky"};

   public MM_Vengeance() {
   }

   public MM_Vengeance(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "Vengeance";
   }

   @Override
   public float onHurt(LivingEntity mob, DamageSource source, float damage) {
      if (source.getEntity() != null && source.getEntity() != mob && !InfernalMobsCore.instance().isInfiniteLoop(mob, source.getEntity())) {
         source.getEntity().hurt(mob.damageSources().mobAttack(mob), InfernalMobsCore.instance().getLimitedDamage(Math.max(damage / 2.0F, 1.0F)));
      }
      return super.onHurt(mob, source, damage);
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
