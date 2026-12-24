package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** 1.12 MM_Gravity */
public class MM_Gravity extends MobModifier {
   private static String[] suffix = new String[]{"ofRepulsion", "theFlipper"};
   private static String[] prefix = new String[]{"repulsing", "sproing"};

   public MM_Gravity() {
   }

   public MM_Gravity(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "Gravity";
   }

   private long nextAbilityUse = 0L;
   private static final long coolDown = 5000L;
   private static Class<?>[] modBans = new Class[]{MM_Webber.class};

   @Override
   public boolean onUpdate(LivingEntity mob) {
      if (this.hasSteadyTarget() && this.getMobTarget() instanceof Player) {
         this.tryAbility(mob, this.getMobTarget());
      }
      return super.onUpdate(mob);
   }

   private void tryAbility(LivingEntity mob, LivingEntity target) {
      if (target != null && LegacyHelper.canEntityBeSeen(mob, target)) {
         long time = System.currentTimeMillis();
         if (time > this.nextAbilityUse) {
            this.nextAbilityUse = time + coolDown;
            double diffX = target.getX() - mob.getX();
            double diffZ;
            for (diffZ = target.getZ() - mob.getZ(); diffX * diffX + diffZ * diffZ < 1.0E-4; diffZ = (Math.random() - Math.random()) * 0.01) {
               diffX = (Math.random() - Math.random()) * 0.01;
            }
            LegacyHelper.playSound(mob, SoundEvents.IRON_GOLEM_ATTACK, 1.0F + mob.getRandom().nextFloat(), mob.getRandom().nextFloat() * 0.7F + 0.3F);
            if (!mob.level().isClientSide && target instanceof ServerPlayer sp) {
               InfernalMobsCore.instance().sendKnockBackPacket(sp, (float)diffX, (float)diffZ);
            } else {
               knockBack(target, diffX, diffZ);
            }
         }
      }
   }

   public static void knockBack(LivingEntity target, double x, double z) {
      target.hasImpulse = true;
      float normalizedPower = (float)Math.sqrt(x * x + z * z);
      float knockPower = 0.8F;
      Vec3 m = target.getDeltaMovement();
      double mx = m.x / 2.0;
      double my = m.y / 2.0;
      double mz = m.z / 2.0;
      mx -= x / (double)normalizedPower * (double)knockPower;
      my += (double)knockPower;
      mz -= z / (double)normalizedPower * (double)knockPower;
      if (my > 0.4F) {
         my = 0.4F;
      }
      target.setDeltaMovement(mx, my, mz);
   }

   @Override
   public Class<?>[] getModsNotToMixWith() {
      return modBans;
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
