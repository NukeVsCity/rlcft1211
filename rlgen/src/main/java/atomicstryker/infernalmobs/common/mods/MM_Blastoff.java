package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** 1.12 MM_Blastoff */
public class MM_Blastoff extends MobModifier {
   private static String[] suffix = new String[]{"ofMissionControl", "theNASA", "ofWEE"};
   private static String[] prefix = new String[]{"thumping", "trolling", "byebye"};

   public MM_Blastoff() {
   }

   public MM_Blastoff(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "Blastoff";
   }

   private long nextAbilityUse = 0L;
   private static final long coolDown = 15000L;
   private static Class<?>[] modBans = new Class[]{MM_Webber.class};

   @Override
   public boolean onUpdate(LivingEntity mob) {
      if (this.hasSteadyTarget() && this.getMobTarget() instanceof Player) {
         this.tryAbility(mob, this.getMobTarget());
      }
      return super.onUpdate(mob);
   }

   @Override
   public float onHurt(LivingEntity mob, DamageSource source, float damage) {
      if (source.getEntity() instanceof LivingEntity attacker) {
         this.tryAbility(mob, attacker);
      }
      return super.onHurt(mob, source, damage);
   }

   private void tryAbility(LivingEntity mob, LivingEntity target) {
      if (target != null && LegacyHelper.canEntityBeSeen(mob, target)) {
         long time = System.currentTimeMillis();
         if (time > this.nextAbilityUse) {
            this.nextAbilityUse = time + coolDown;
            LegacyHelper.playSound(mob, SoundEvents.SLIME_JUMP, 1.0F + mob.getRandom().nextFloat(), mob.getRandom().nextFloat() * 0.7F + 0.3F);
            if (!target.level().isClientSide && target instanceof ServerPlayer sp) {
               InfernalMobsCore.instance().sendVelocityPacket(sp, 0.0F, 1.1F, 0.0F);
            } else {
               LegacyHelper.addVelocity(target, 0.0, 1.1, 0.0);
            }
         }
      }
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
