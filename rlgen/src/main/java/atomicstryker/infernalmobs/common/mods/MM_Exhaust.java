package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** 1.12 MM_Exhaust */
public class MM_Exhaust extends MobModifier {
   private static String[] suffix = new String[]{"ofFatigue", "theDrainer"};
   private static String[] prefix = new String[]{"exhausting", "draining"};

   public MM_Exhaust() {
   }

   public MM_Exhaust(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "Exhaust";
   }

   @Override
   public float onHurt(LivingEntity mob, DamageSource source, float damage) {
      if (source.getEntity() instanceof Player p) {
         p.causeFoodExhaustion(1.0F);
      }
      return super.onHurt(mob, source, damage);
   }

   @Override
   public float onAttack(LivingEntity entity, DamageSource source, float damage) {
      if (entity instanceof Player p) {
         p.causeFoodExhaustion(1.0F);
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
