package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;

/** 1.12 MM_1UP */
public class MM_1UP extends MobModifier {
   private static String[] suffix = new String[]{"ofRecurrence", "theUndying", "oftwinLives"};
   private static String[] prefix = new String[]{"recurring", "undying", "twinlived"};

   public MM_1UP() {
   }

   public MM_1UP(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "1UP";
   }

   private boolean healed;
   private static Class<?>[] disallowed = new Class[]{Creeper.class};

   @Override
   public boolean onUpdate(LivingEntity mob) {
      if (!this.healed && (double)mob.getHealth() < (double)this.getActualMaxHealth(mob) * 0.25) {
         InfernalMobsCore.instance().setEntityHealthPastMax(mob, this.getActualMaxHealth(mob));
         LegacyHelper.playSound(mob, SoundEvents.PLAYER_LEVELUP, 1.0F + mob.getRandom().nextFloat(), mob.getRandom().nextFloat() * 0.7F + 0.3F);
         this.healed = true;
      }
      return super.onUpdate(mob);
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
