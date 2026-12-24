package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** 1.12 MM_Choke */
public class MM_Choke extends MobModifier {
   private static String[] suffix = new String[]{"ofBreathlessness", "theAnaerobic", "ofDeprivation"};
   private static String[] prefix = new String[]{"Sith Lord", "Dark Lord", "Darth"};

   public MM_Choke() {
   }

   public MM_Choke(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "Choke";
   }

   private static final int RESET_AIR_VALUE = -999;
   private LivingEntity lastTarget;
   private int lastAir;

   @Override
   public boolean onUpdate(LivingEntity mob) {
      if (!this.hasSteadyTarget()) {
         return super.onUpdate(mob);
      }
      if (this.getMobTarget() != this.lastTarget) {
         this.lastAir = RESET_AIR_VALUE;
         if (this.lastTarget != null) {
            this.updateAir();
         }
         this.lastTarget = this.getMobTarget();
      }
      if (this.lastTarget != null && LegacyHelper.canEntityBeSeen(mob, this.lastTarget)) {
         if (this.lastAir == RESET_AIR_VALUE) {
            this.lastAir = this.lastTarget.getAirSupply();
         } else {
            this.lastAir = Math.min(this.lastAir, this.lastTarget.getAirSupply());
         }
         if (!(this.lastTarget instanceof Player p) || !p.getAbilities().invulnerable) {
            this.lastAir--;
            if (this.lastAir < -19) {
               this.lastAir = 0;
               this.lastTarget.hurt(this.lastTarget.damageSources().drown(), 2.0F);
            }
            this.updateAir();
         }
      }
      return super.onUpdate(mob);
   }

   /** 1.12 returns the damage without calling the rest of the chain */
   @Override
   public float onHurt(LivingEntity mob, DamageSource source, float damage) {
      if (this.lastTarget != null && source.getEntity() == this.lastTarget && this.lastAir != RESET_AIR_VALUE) {
         this.lastAir += 60;
         this.updateAir();
      }
      return damage;
   }

   /** 1.12 returns false without calling the rest of the chain */
   @Override
   public boolean onDeath() {
      this.lastAir = RESET_AIR_VALUE;
      if (this.lastTarget != null) {
         this.updateAir();
         this.lastTarget = null;
      }
      return false;
   }

   private void updateAir() {
      this.lastTarget.setAirSupply(this.lastAir);
      if (this.lastTarget instanceof ServerPlayer sp) {
         InfernalMobsCore.instance().sendAirPacket(sp, this.lastAir);
         InfernalMobsCore.instance().getModifiedPlayerTimes().put(sp.getName().getString(), System.currentTimeMillis());
      }
   }

   /**
    * 1.12 setAir(-999). Out of water 1.12 refilled the air to 300 on the next tick (1.21 refills 4 per tick, which would leave the
    * player without air for ~16 s), so the refill is done here; in water -999 stays, like 1.12.
    */
   @Override
   public void resetModifiedVictim(Player victim) {
      victim.setAirSupply(victim.isEyeInFluid(FluidTags.WATER) ? RESET_AIR_VALUE : victim.getMaxAirSupply());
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
