package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** 1.12 MM_Ender */
public class MM_Ender extends MobModifier {
   private static String[] suffix = new String[]{"theEnderborn", "theTrickster"};
   private static String[] prefix = new String[]{"enderborn", "tricky"};

   public MM_Ender() {
   }

   public MM_Ender(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "Ender";
   }

   private long nextAbilityUse = 0L;
   private static final long coolDown = 15000L;

   @Override
   public float onHurt(LivingEntity mob, DamageSource source, float damage) {
      long time = System.currentTimeMillis();
      if (time > this.nextAbilityUse
         && source.getEntity() != null
         && source.getEntity() != mob
         && !InfernalMobsCore.instance().isInfiniteLoop(mob, source.getEntity())
         && this.teleportToEntity(mob, source.getEntity())) {
         this.nextAbilityUse = time + coolDown;
         source.getEntity().hurt(mob.damageSources().mobAttack(mob), InfernalMobsCore.instance().getLimitedDamage(damage));
         return super.onHurt(mob, source, 0.0F);
      }
      return super.onHurt(mob, source, damage);
   }

   private boolean teleportToEntity(LivingEntity mob, Entity par1Entity) {
      Vec3 vector = new Vec3(
         mob.getX() - par1Entity.getX(),
         mob.getBoundingBox().minY + (double)(mob.getBbHeight() / 2.0F) - par1Entity.getY() + (double)par1Entity.getEyeHeight(),
         mob.getZ() - par1Entity.getZ()
      ).normalize();
      double telDist = 16.0;
      double destX = mob.getX() + (mob.level().random.nextDouble() - 0.5) * 8.0 - vector.x * telDist;
      double destY = mob.getY() + (double)(mob.level().random.nextInt(16) - 8) - vector.y * telDist;
      double destZ = mob.getZ() + (mob.level().random.nextDouble() - 0.5) * 8.0 - vector.z * telDist;
      return this.teleportTo(mob, destX, destY, destZ);
   }

   private boolean teleportTo(LivingEntity mob, double destX, double destY, double destZ) {
      double oldX = mob.getX();
      double oldY = mob.getY();
      double oldZ = mob.getZ();
      boolean success = false;
      double posY = destY;
      int x = Mth.floor(destX);
      int y = Mth.floor(destY);
      int z = Mth.floor(destZ);
      boolean hitGround = false;
      while (!hitGround && y < 96 && y > 0) {
         BlockState bs = mob.level().getBlockState(new BlockPos(x, y - 1, z));
         if (bs.blocksMotion()) {
            hitGround = true;
         } else {
            posY--;
            y--;
         }
      }

      if (!hitGround) {
         return false;
      }
      mob.setPos(destX, posY, destZ);
      if (mob.level().noCollision(mob, mob.getBoundingBox()) && !mob.level().containsAnyLiquid(mob.getBoundingBox())) {
         success = true;
      }
      if (!success) {
         mob.setPos(oldX, oldY, oldZ);
         return false;
      }
      // 1.12 spawned 128 PORTAL particles here with World.spawnParticle on the server world, which sends nothing to clients
      LegacyHelper.playSound(oldX, oldY, oldZ, mob, SoundEvents.ENDERMAN_TELEPORT, 1.0F + mob.getRandom().nextFloat(), mob.getRandom().nextFloat() * 0.7F + 0.3F);
      LegacyHelper.playSound(mob, SoundEvents.ENDERMAN_TELEPORT, 1.0F + mob.getRandom().nextFloat(), mob.getRandom().nextFloat() * 0.7F + 0.3F);
      return true;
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
