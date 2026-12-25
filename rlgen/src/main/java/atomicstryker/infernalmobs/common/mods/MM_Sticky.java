package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;

/** 1.12 MM_Sticky */
public class MM_Sticky extends MobModifier {
   private static String[] suffix = new String[]{"ofSnagging", "theQuickFingered", "ofPettyTheft", "yoink"};
   private static String[] prefix = new String[]{"thieving", "snagging", "quickfingered"};

   public MM_Sticky() {
   }

   public MM_Sticky(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "Sticky";
   }

   private long nextAbilityUse = 0L;
   private static final long coolDown = 15000L;
   private Class<?>[] disallowed = new Class[]{Creeper.class};

   @Override
   public float onHurt(LivingEntity mob, DamageSource source, float damage) {
      if (source.getEntity() instanceof Player p) {
         long time = System.currentTimeMillis();
         if (time > this.nextAbilityUse && !LegacyHelper.isIndirect(source)) {
            this.nextAbilityUse = time + coolDown;
            ItemEntity drop = p.drop(p.getInventory().removeItem(p.getInventory().selected, 1), false);
            if (drop != null) {
               drop.setPickUpDelay(50);
               LegacyHelper.playSound(mob, SoundEvents.SLIME_ATTACK, 1.0F + mob.getRandom().nextFloat(), mob.getRandom().nextFloat() * 0.7F + 0.3F);
            }
         }
      }
      return super.onHurt(mob, source, damage);
   }

   @Override
   public Class<?>[] getBlackListMobClasses() {
      return this.disallowed;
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
