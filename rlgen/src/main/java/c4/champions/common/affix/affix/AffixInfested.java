package c4.champions.common.affix.affix;

import c4.champions.common.affix.core.AffixBase;
import c4.champions.common.affix.core.AffixCategory;
import c4.champions.common.affix.core.AffixNBT;
import c4.champions.common.capability.CapabilityChampionship;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.config.ConfigHandler;
import c4.champions.common.rank.RankManager;
import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/** 1.12 AffixInfested: houses silverfish (endermites for ender mobs), releases some while fighting and all on death */
public class AffixInfested extends AffixBase {
   public AffixInfested() {
      super("infested", AffixCategory.OFFENSE);
   }

   @Override
   public void onInitialSpawn(Mob entity, IChampionship cap) {
      AffixNBT.Integer buffer = AffixNBT.getData(cap, this.getIdentifier(), AffixNBT.Integer::new);
      buffer.num = Math.min(ConfigHandler.affix.infested.silverfishTotal,
         Math.max(1, (int)((double)entity.getMaxHealth() * ConfigHandler.affix.infested.silverfishPerHealth)));
      buffer.saveData(entity);
   }

   @Override
   public void onSpawn(Mob entity, IChampionship cap) {
      ChampionAI.addTask(entity, 0, new AISpawnParasite(entity));
   }

   @Override
   public float onHealed(Mob entity, IChampionship cap, float amount, float newAmount) {
      if (newAmount > 0.0F && rand.nextFloat() < 0.5F) {
         AffixNBT.Integer buffer = AffixNBT.getData(cap, this.getIdentifier(), AffixNBT.Integer::new);
         buffer.num = Math.min(ConfigHandler.affix.infested.silverfishTotal, buffer.num + 2);
         buffer.saveData(entity);
         return 0.0F;
      }
      return newAmount;
   }

   @Override
   public void onDeath(Mob entity, IChampionship cap, DamageSource source, LivingDeathEvent evt) {
      if (!entity.level().isClientSide) {
         AffixNBT.Integer buffer = AffixNBT.getData(cap, this.getIdentifier(), AffixNBT.Integer::new);
         LivingEntity target = source.getEntity() instanceof LivingEntity l ? l : null;
         boolean isEnder = entity instanceof EnderMan || entity instanceof Shulker || entity instanceof Endermite || entity instanceof EnderDragon;
         for (Mob en : this.spawnParasites(entity.level(), entity.blockPosition(), buffer.num, isEnder)) {
            en.setLastHurtByMob(target);
         }
      }
   }

   private List<Mob> spawnParasites(Level world, BlockPos pos, int amount, boolean isEnder) {
      List<Mob> parasites = Lists.newArrayList();
      for (int i = 0; i < amount; i++) {
         Mob para = isEnder ? EntityType.ENDERMITE.create(world) : EntityType.SILVERFISH.create(world);
         para.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
         IChampionship chp = CapabilityChampionship.getChampionship(para);
         if (chp != null) {
            chp.setRank(RankManager.getEmptyRank());
         }
         world.addFreshEntity(para);
         para.spawnAnim();
         parasites.add(para);
      }
      return parasites;
   }

   @Override
   public boolean canApply(Mob entity) {
      return !(entity instanceof Silverfish) && !(entity instanceof Endermite);
   }

   class AISpawnParasite extends ChampionAI {
      private final Mob entity;
      private int attackTime;

      AISpawnParasite(Mob entityLiving) {
         this.entity = entityLiving;
      }

      @Override
      public boolean shouldExecute() {
         LivingEntity entitylivingbase = this.entity.getTarget();
         return AffixBase.isValidAffixTarget(this.entity, entitylivingbase, true) && entitylivingbase.level().getDifficulty() != Difficulty.PEACEFUL;
      }

      @Override
      public void startExecuting() {
         this.attackTime = ConfigHandler.affix.infested.silverfishInterval;
      }

      @Override
      public void updateTask() {
         if (this.entity.level().getDifficulty() != Difficulty.PEACEFUL) {
            this.attackTime--;
            LivingEntity entitylivingbase = this.entity.getTarget();
            IChampionship chp = CapabilityChampionship.getChampionship(this.entity);
            if (entitylivingbase != null && chp != null) {
               this.entity.getLookControl().setLookAt(entitylivingbase, 180.0F, 180.0F);
               AffixNBT.Integer buffer = AffixNBT.getData(chp, AffixInfested.this.getIdentifier(), AffixNBT.Integer::new);
               if (this.attackTime <= 0 && buffer.num > 0) {
                  // 1.12 resets the timer with the Desecrator interval
                  this.attackTime = ConfigHandler.affix.desecrator.attackInterval + this.entity.getRandom().nextInt(5) * 10;
                  boolean isEnder = this.entity instanceof EnderMan || this.entity instanceof Shulker || this.entity instanceof Endermite
                     || this.entity instanceof EnderDragon;
                  List<Mob> parasites = AffixInfested.this.spawnParasites(this.entity.level(), this.entity.blockPosition(),
                     ConfigHandler.affix.infested.silverfishAmount, isEnder);
                  for (Mob en : parasites) {
                     en.setTarget(entitylivingbase);
                  }
                  buffer.num = Math.max(0, buffer.num - parasites.size());
                  buffer.saveData(this.entity);
               }
            }
         }
      }
   }
}
