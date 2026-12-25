package c4.champions.common.affix.affix;

import c4.champions.common.affix.core.AffixBase;
import c4.champions.common.affix.core.AffixCategory;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.config.ConfigHandler;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** 1.12 AffixDesecrator: harming II clouds under the target; the champion ignores its own clouds */
public class AffixDesecrator extends AffixBase {
   public AffixDesecrator() {
      super("desecrator", AffixCategory.OFFENSE);
   }

   @Override
   public void onSpawn(Mob entity, IChampionship cap) {
      ChampionAI.addTask(entity, 0, new AIAttack(entity));
   }

   @Override
   public void onAttacked(Mob entity, IChampionship cap, DamageSource source, float amount, LivingIncomingDamageEvent evt) {
      if (source.getDirectEntity() instanceof AreaEffectCloud && source.getEntity() == entity) {
         evt.setCanceled(true);
      }
   }

   class AIAttack extends ChampionAI {
      private final Mob entity;
      private int attackTime;

      AIAttack(Mob entityLiving) {
         this.entity = entityLiving;
      }

      @Override
      public boolean shouldExecute() {
         LivingEntity entitylivingbase = this.entity.getTarget();
         return AffixBase.isValidAffixTarget(this.entity, entitylivingbase, true) && entitylivingbase.level().getDifficulty() != Difficulty.PEACEFUL;
      }

      @Override
      public void startExecuting() {
         this.attackTime = ConfigHandler.affix.desecrator.attackInterval;
      }

      @Override
      public void updateTask() {
         if (this.entity.level().getDifficulty() != Difficulty.PEACEFUL) {
            this.attackTime--;
            LivingEntity entitylivingbase = this.entity.getTarget();
            if (entitylivingbase != null) {
               this.entity.getLookControl().setLookAt(entitylivingbase, 180.0F, 180.0F);
               if (this.attackTime <= 0) {
                  this.attackTime = ConfigHandler.affix.desecrator.attackInterval + this.entity.getRandom().nextInt(5) * 10;
                  AreaEffectCloud cloud = new AreaEffectCloud(entitylivingbase.level(), entitylivingbase.getX(), entitylivingbase.getY(), entitylivingbase.getZ());
                  cloud.setOwner(this.entity);
                  cloud.setRadius((float)ConfigHandler.affix.desecrator.cloudRadius);
                  cloud.setDuration(ConfigHandler.affix.desecrator.cloudDuration);
                  cloud.setRadiusOnUse(-0.5F);
                  cloud.setWaitTime(ConfigHandler.affix.desecrator.activationTicks);
                  cloud.setRadiusPerTick(-cloud.getRadius() / (float)cloud.getDuration());
                  cloud.addEffect(new MobEffectInstance(MobEffects.HARM, 1, 1));
                  this.entity.level().addFreshEntity(cloud);
               }
            }
         }
      }
   }
}
