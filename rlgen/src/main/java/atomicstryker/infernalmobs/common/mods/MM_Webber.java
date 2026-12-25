package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;

/** 1.12 MM_Webber */
public class MM_Webber extends MobModifier {
   private static String[] suffix = new String[]{"ofTraps", "theMutated", "theSpider"};
   private static String[] prefix = new String[]{"ensnaring", "webbing"};

   public MM_Webber() {
   }

   public MM_Webber(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "Webber";
   }

   private long lastAbilityUse = 0L;
   private static final long coolDown = 15000L;
   private static Class<?>[] modBans = new Class[]{MM_Gravity.class, MM_Blastoff.class};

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
         int x = Mth.floor(target.getX());
         int y = Mth.floor(target.getY());
         int z = Mth.floor(target.getZ());
         long time = System.currentTimeMillis();
         if (time > this.lastAbilityUse + coolDown) {
            int offset;
            if (target.level().getBlockState(new BlockPos(x, y - 1, z)).isAir()) {
               offset = -1;
            } else {
               if (!target.level().getBlockState(new BlockPos(x, y, z)).isAir()) {
                  return;
               }
               offset = 0;
            }
            this.lastAbilityUse = time;
            target.level().setBlockAndUpdate(new BlockPos(x, y + offset, z), Blocks.COBWEB.defaultBlockState());
            LegacyHelper.playSound(mob, SoundEvents.SPIDER_AMBIENT, 1.0F + mob.getRandom().nextFloat(), mob.getRandom().nextFloat() * 0.7F + 0.3F);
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
