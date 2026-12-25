package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** 1.12 MM_Storm */
public class MM_Storm extends MobModifier {
   private static String[] suffix = new String[]{"ofLightning", "theRaiden"};
   private static String[] prefix = new String[]{"striking", "thundering", "electrified"};

   public MM_Storm() {
   }

   public MM_Storm(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "Storm";
   }

   private long nextAbilityUse = 0L;
   private static final long coolDown = 15000L;
   private static final float MIN_DISTANCE = 3.0F;

   @Override
   public boolean onUpdate(LivingEntity mob) {
      if (this.hasSteadyTarget() && this.getMobTarget() instanceof Player) {
         this.tryAbility(mob, this.getMobTarget());
      }
      return super.onUpdate(mob);
   }

   private void tryAbility(LivingEntity mob, LivingEntity target) {
      if (target != null && target.getVehicle() == null && LegacyHelper.canEntityBeSeen(mob, target)) {
         long time = System.currentTimeMillis();
         if (time > this.nextAbilityUse
            && mob.distanceTo(target) > MIN_DISTANCE
            && target.level().canSeeSky(BlockPos.containing(target.getX(), target.getY(), target.getZ()))) {
            this.nextAbilityUse = time + coolDown;
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(mob.level());
            if (bolt != null) {
               bolt.moveTo(target.getX(), target.getY() - 1.0, target.getZ());
               mob.level().addFreshEntity(bolt);
            }
         }
      }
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
