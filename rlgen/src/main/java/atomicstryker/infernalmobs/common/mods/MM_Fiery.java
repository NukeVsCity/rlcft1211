package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** 1.12 MM_Fiery */
public class MM_Fiery extends MobModifier {
   private static String[] suffix = new String[]{"ofConflagration", "thePhoenix", "ofCrispyness"};
   private static String[] prefix = new String[]{"burning", "toasting"};

   public MM_Fiery() {
   }

   public MM_Fiery(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "Fiery";
   }

   @Override
   public float onHurt(LivingEntity mob, DamageSource source, float damage) {
      if (source.getEntity() instanceof LivingEntity && !LegacyHelper.isIndirect(source)) {
         source.getEntity().igniteForSeconds(3);
      }
      mob.clearFire();
      return super.onHurt(mob, source, damage);
   }

   @Override
   public float onAttack(LivingEntity entity, DamageSource source, float damage) {
      if (entity != null) {
         entity.igniteForSeconds(3);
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
