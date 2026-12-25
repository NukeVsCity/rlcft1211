package c4.champions.common.affix;

import c4.champions.Champions;
import c4.champions.common.affix.core.AffixBase;
import c4.champions.common.capability.CapabilityChampionship;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.config.ConfigHandler;
import c4.champions.common.rank.Rank;
import c4.champions.common.rank.RankManager;
import c4.champions.common.util.ChampionHelper;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.util.Tuple;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * 1.12 AffixEvents. LivingAttackEvent -> LivingIncomingDamageEvent at HIGH priority (both fire before the hurt cooldown check),
 * LivingHurtEvent -> LivingIncomingDamageEvent at NORMAL priority, skipped when the hurt cooldown swallows the hit (1.12 checked the
 * cooldown before LivingHurtEvent), LivingDamageEvent -> LivingDamageEvent.Pre, LivingUpdateEvent -> EntityTickEvent.Pre,
 * LivingKnockBackEvent's original attacker -> {@link KnockbackContext}.
 */
public class AffixEvents {
   @SubscribeEvent
   public void onLivingJoinWorld(EntityJoinLevelEvent evt) {
      if (ChampionHelper.isValidChampion(evt.getEntity())) {
         Mob living = (Mob)evt.getEntity();
         IChampionship chp = CapabilityChampionship.getChampionship(living);
         if (chp != null) {
            for (String aff : chp.getAffixes()) {
               AffixBase affix = AffixRegistry.getAffix(aff);
               if (affix != null) {
                  affix.onSpawn(living, chp);
               }
            }
            Rank rankx = chp.getRank();
            if (!living.level().isClientSide && ChampionHelper.isElite(rankx)) {
               List<Tuple<Holder<MobEffect>, Integer>> potions = RankManager.getPotionsForTier(rankx.getTier());
               if (potions != null) {
                  for (Tuple<Holder<MobEffect>, Integer> potion : potions) {
                     living.addEffect(new MobEffectInstance(potion.getA(), 200, potion.getB()));
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void onLivingUpdate(EntityTickEvent.Pre evt) {
      if (ChampionHelper.isValidChampion(evt.getEntity())) {
         Mob living = (Mob)evt.getEntity();
         IChampionship chp = CapabilityChampionship.getChampionship(living);
         if (chp != null) {
            for (String aff : chp.getAffixes()) {
               AffixBase affix = AffixRegistry.getAffix(aff);
               if (affix != null) {
                  affix.onUpdate(living, chp);
               }
            }
            Rank rankx = chp.getRank();
            if (ChampionHelper.isElite(rankx)) {
               if (living.level().isClientSide && !ConfigHandler.hideEffects) {
                  Champions.proxy.generateRankParticle(living, rankx.getColor());
               } else if (!living.level().isClientSide && living.tickCount % 100 == 0) {
                  List<Tuple<Holder<MobEffect>, Integer>> potions = RankManager.getPotionsForTier(rankx.getTier());
                  if (potions != null) {
                     for (Tuple<Holder<MobEffect>, Integer> potion : potions) {
                        living.addEffect(new MobEffectInstance(potion.getA(), 200, potion.getB()));
                     }
                  }
               }
            }
         }
      }
   }

   /** 1.12 onLivingAttacked + onLivingAttack (LivingAttackEvent) */
   @SubscribeEvent(priority = EventPriority.HIGH)
   public void onLivingAttacked(LivingIncomingDamageEvent evt) {
      if (ChampionHelper.isValidChampion(evt.getEntity())) {
         Mob living = (Mob)evt.getEntity();
         IChampionship chp = CapabilityChampionship.getChampionship(living);
         if (chp != null) {
            for (String aff : chp.getAffixes()) {
               AffixBase affix = AffixRegistry.getAffix(aff);
               if (affix != null) {
                  affix.onAttacked(living, chp, evt.getSource(), evt.getAmount(), evt);
               }
            }
         }
      }
      if (evt.isCanceled()) {
         return;
      }
      if (evt.getSource().getEntity() instanceof LivingEntity attacker && ChampionHelper.isValidChampion(attacker)) {
         Mob living = (Mob)attacker;
         IChampionship chp = CapabilityChampionship.getChampionship(living);
         if (chp != null) {
            for (String aff : chp.getAffixes()) {
               AffixBase affix = AffixRegistry.getAffix(aff);
               if (affix != null) {
                  affix.onAttack(living, chp, evt.getEntity(), evt.getSource(), evt.getAmount(), evt);
               }
            }
         }
      }
   }

   /** 1.12 LivingHurtEvent */
   @SubscribeEvent
   public void onLivingWasHurt(LivingIncomingDamageEvent evt) {
      if (ChampionHelper.isValidChampion(evt.getEntity()) && Champions.reachesHurt(evt.getEntity(), evt.getSource(), evt.getAmount())) {
         float amount = evt.getAmount();
         float newAmount = amount;
         Mob living = (Mob)evt.getEntity();
         IChampionship chp = CapabilityChampionship.getChampionship(living);
         if (chp != null) {
            for (String aff : chp.getAffixes()) {
               AffixBase affix = AffixRegistry.getAffix(aff);
               if (affix != null) {
                  newAmount = affix.onHurt(living, chp, evt.getSource(), amount, newAmount);
               }
            }
            evt.setAmount(newAmount);
         }
      }
   }

   @SubscribeEvent
   public void onLivingDamaged(LivingDamageEvent.Pre evt) {
      if (ChampionHelper.isValidChampion(evt.getEntity())) {
         float amount = evt.getNewDamage();
         float newAmount = amount;
         Mob living = (Mob)evt.getEntity();
         IChampionship chp = CapabilityChampionship.getChampionship(living);
         if (chp != null) {
            for (String aff : chp.getAffixes()) {
               AffixBase affix = AffixRegistry.getAffix(aff);
               if (affix != null) {
                  newAmount = affix.onDamaged(living, chp, evt.getSource(), amount, newAmount);
               }
            }
            evt.setNewDamage(newAmount);
         }
      }
   }

   @SubscribeEvent
   public void onLivingKnockback(LivingKnockBackEvent evt) {
      LivingEntity originalAttacker = KnockbackContext.current();
      if (ChampionHelper.isValidChampion(originalAttacker)) {
         Mob living = (Mob)originalAttacker;
         IChampionship chp = CapabilityChampionship.getChampionship(living);
         if (chp != null) {
            for (String aff : chp.getAffixes()) {
               AffixBase affix = AffixRegistry.getAffix(aff);
               if (affix != null) {
                  affix.onKnockback(living, chp, evt);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void onLivingDeath(LivingDeathEvent evt) {
      if (ChampionHelper.isValidChampion(evt.getEntity())) {
         Mob living = (Mob)evt.getEntity();
         IChampionship chp = CapabilityChampionship.getChampionship(living);
         if (chp != null) {
            for (String aff : chp.getAffixes()) {
               AffixBase affix = AffixRegistry.getAffix(aff);
               if (affix != null) {
                  affix.onDeath(living, chp, evt.getSource(), evt);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void onLivingHeal(LivingHealEvent evt) {
      if (ChampionHelper.isValidChampion(evt.getEntity())) {
         float amount = evt.getAmount();
         float newAmount = amount;
         Mob living = (Mob)evt.getEntity();
         IChampionship chp = CapabilityChampionship.getChampionship(living);
         if (chp != null) {
            for (String aff : chp.getAffixes()) {
               AffixBase affix = AffixRegistry.getAffix(aff);
               if (affix != null) {
                  newAmount = affix.onHealed(living, chp, amount, newAmount);
               }
            }
            evt.setAmount(newAmount);
         }
      }
   }
}
