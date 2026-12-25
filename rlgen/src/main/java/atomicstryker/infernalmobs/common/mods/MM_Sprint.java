package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** 1.12 MM_Sprint */
public class MM_Sprint extends MobModifier {
   private static String[] suffix = new String[]{"ofBolting", "theSwiftOne", "ofbeinginyourFace"};
   private static String[] prefix = new String[]{"sprinting", "swift", "charging"};

   public MM_Sprint() {
   }

   public MM_Sprint(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "Sprint";
   }

   private long nextAbilityUse = 0L;
   private static final long coolDown = 5000L;
   private boolean sprinting;
   private double modMotionX;
   private double modMotionZ;

   @Override
   public boolean onUpdate(LivingEntity mob) {
      if (this.hasSteadyTarget()) {
         long time = System.currentTimeMillis();
         if (time > this.nextAbilityUse) {
            this.nextAbilityUse = time + coolDown;
            this.sprinting = !this.sprinting;
         }
         if (this.sprinting) {
            this.doSprint(mob);
         }
      }
      return super.onUpdate(mob);
   }

   private void doSprint(LivingEntity mob) {
      Vec3 m = mob.getDeltaMovement();
      float rotationMovement = (float)(Math.atan2(m.x, m.z) * 180.0 / 3.1415);
      float rotationLook = mob.getYRot();
      if (rotationLook > 360.0F) {
         rotationLook -= rotationLook % 360.0F * 360.0F;
      } else if (rotationLook < 0.0F) {
         rotationLook += rotationLook * -1.0F % 360.0F * 360.0F;
      }
      if (Math.abs(rotationMovement + rotationLook) > 10.0F) {
         rotationLook -= 360.0F;
      }
      double entspeed = Math.sqrt(m.x * m.x + m.z * m.z);
      if (Math.abs(rotationMovement + rotationLook) > 10.0F) {
         this.modMotionX = m.x;
         this.modMotionZ = m.z;
      }
      if (entspeed < 0.3) {
         if (Math.sqrt(this.modMotionX * this.modMotionX + this.modMotionZ * this.modMotionZ) > 0.6 || !mob.onGround()) {
            this.modMotionX /= 1.55;
            this.modMotionZ /= 1.55;
         }
         this.modMotionX *= 1.5;
         this.modMotionZ *= 1.5;
         mob.setDeltaMovement(this.modMotionX, m.y, this.modMotionZ);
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
