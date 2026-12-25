package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** 1.12 MM_Bulwark */
public class MM_Bulwark extends MobModifier {
   private static String[] suffix = new String[]{"ofTurtling", "theDefender", "ofeffingArmor"};
   private static String[] prefix = new String[]{"turtling", "defensive", "armoured"};

   public MM_Bulwark() {
   }

   public MM_Bulwark(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "Bulwark";
   }

   @Override
   public float onHurt(LivingEntity mob, DamageSource source, float damage) {
      return super.onHurt(mob, source, Math.max(damage / 2.0F, 1.0F));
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
