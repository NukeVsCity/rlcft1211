package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.world.entity.LivingEntity;

/** 1.12 MM_Regen */
public class MM_Regen extends MobModifier {
   private static String[] suffix = new String[]{"ofWTFIMBA", "theCancerous", "ofFirstAid"};
   private static String[] prefix = new String[]{"regenerating", "healing", "nighunkillable"};

   public MM_Regen() {
   }

   public MM_Regen(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "Regen";
   }

   private long nextAbilityUse = 0L;
   private static final long coolDown = 500L;

   @Override
   public boolean onUpdate(LivingEntity mob) {
      if (mob.getHealth() < this.getActualMaxHealth(mob)) {
         long time = System.currentTimeMillis();
         if (time > this.nextAbilityUse) {
            this.nextAbilityUse = time + coolDown;
            InfernalMobsCore.instance().setEntityHealthPastMax(mob, mob.getHealth() + 1.0F);
         }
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
