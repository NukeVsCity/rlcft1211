package c4.champions.common.affix.affix;

import c4.champions.common.affix.core.AffixBase;
import c4.champions.common.affix.core.AffixCategory;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.config.ConfigHandler;
import c4.champions.common.entity.EntityArcticSpark;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** 1.12 AffixArctic: a task (priority 0) that shoots a homing arctic spark at the attack target every interval */
public class AffixArctic extends AffixBase {
   public AffixArctic() {
      super("arctic", AffixCategory.CC);
   }

   @Override
   public void onSpawn(Mob entity, IChampionship cap) {
      ChampionAI.addTask(entity, 0, new AIAttack(entity));
   }

   static class AIAttack extends ChampionAI {
      private final Mob entity;
      private int attackTime;

      AIAttack(Mob entity) {
         this.entity = entity;
      }

      @Override
      public boolean shouldExecute() {
         LivingEntity entitylivingbase = this.entity.getTarget();
         return AffixBase.isValidAffixTarget(this.entity, entitylivingbase, false) && entitylivingbase.level().getDifficulty() != Difficulty.PEACEFUL;
      }

      @Override
      public void startExecuting() {
         this.attackTime = ConfigHandler.affix.arctic.attackInterval;
      }

      @Override
      public void updateTask() {
         if (this.entity.level().getDifficulty() != Difficulty.PEACEFUL) {
            this.attackTime--;
            LivingEntity entitylivingbase = this.entity.getTarget();
            if (entitylivingbase != null) {
               this.entity.getLookControl().setLookAt(entitylivingbase, 180.0F, 180.0F);
               if (this.attackTime <= 0) {
                  this.attackTime = ConfigHandler.affix.arctic.attackInterval + this.entity.getRandom().nextInt(5) * 10;
                  EntityArcticSpark spark = new EntityArcticSpark(this.entity.level(), this.entity, entitylivingbase, this.entity.getDirection().getAxis());
                  this.entity.level().addFreshEntity(spark);
                  this.entity.playSound(SoundEvents.SHULKER_SHOOT, 2.0F, (this.entity.getRandom().nextFloat() - this.entity.getRandom().nextFloat()) * 0.2F + 1.0F);
               }
            }
         }
      }
   }
}
