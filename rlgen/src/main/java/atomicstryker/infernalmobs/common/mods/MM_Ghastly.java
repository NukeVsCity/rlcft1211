package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.phys.Vec3;

/** 1.12 MM_Ghastly */
public class MM_Ghastly extends MobModifier {
   private static String[] suffix = new String[]{"OMFGFIREBALLS", "theBomber", "ofBallsofFire"};
   private static String[] prefix = new String[]{"bombing", "fireballsy"};

   public MM_Ghastly() {
   }

   public MM_Ghastly(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "Ghastly";
   }

   private long nextAbilityUse = 0L;
   private static final long coolDown = 6000L;
   private static final float MIN_DISTANCE = 3.0F;

   @Override
   public boolean onUpdate(LivingEntity mob) {
      if (this.hasSteadyTarget()) {
         long time = System.currentTimeMillis();
         if (time > this.nextAbilityUse) {
            this.nextAbilityUse = time + coolDown;
            this.tryAbility(mob, LegacyHelper.getClosestPlayerToEntity(mob, 12.0));
         }
      }
      return super.onUpdate(mob);
   }

   private void tryAbility(LivingEntity mob, LivingEntity target) {
      if (target != null && LegacyHelper.canEntityBeSeen(mob, target)) {
         if (mob.distanceTo(target) > MIN_DISTANCE) {
            double diffX = target.getX() - mob.getX();
            double diffY = target.getBoundingBox().minY + (double)(target.getBbHeight() / 2.0F) - (mob.getY() + (double)(mob.getBbHeight() / 2.0F));
            double diffZ = target.getZ() - mob.getZ();
            float yaw = -((float)Math.atan2(diffX, diffZ)) * 180.0F / (float)Math.PI;
            mob.setYRot(yaw);
            mob.setYBodyRot(yaw);
            mob.level().levelEvent(null, LevelEvent.SOUND_GHAST_FIREBALL, new BlockPos((int)mob.getX(), (int)mob.getY(), (int)mob.getZ()), 0);
            // 1.12 EntityFireball(world, shooter, accel): random gaussian * 0.4 added to the acceleration before normalizing
            RandomSource r = mob.getRandom();
            Vec3 accel = new Vec3(diffX + r.nextGaussian() * 0.4, diffY + r.nextGaussian() * 0.4, diffZ + r.nextGaussian() * 0.4);
            LargeFireball entFB = new LargeFireball(mob.level(), mob, accel, 1);
            double spawnOffset = 2.0;
            Vec3 mobLook = mob.getViewVector(1.0F);
            entFB.setPos(mob.getX() + mobLook.x * spawnOffset, mob.getY() + (double)(mob.getBbHeight() / 2.0F) + 0.5, mob.getZ() + mobLook.z * spawnOffset);
            mob.level().addFreshEntity(entFB);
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
