package atomicstryker.infernalmobs.common;

import atomicstryker.infernalmobs.mixin.LivingEntityAccessor;
import java.util.HashMap;
import java.util.Map.Entry;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * 1.12 EntityEventHandler. Events: EntityJoinWorldEvent -> EntityJoinLevelEvent, LivingHurtEvent -> LivingIncomingDamageEvent (skipped
 * when the hit is swallowed by the hurt cooldown, which 1.12 checked before LivingHurtEvent), LivingUpdateEvent -> EntityTickEvent.Pre,
 * LivingSetAttackTargetEvent -> LivingChangeTargetEvent plus {@link #onRevengeTarget} (1.12 fired the same event from setRevengeTarget).
 */
public class EntityEventHandler {
   private final boolean antiMobFarm;
   private final long mobFarmCheckIntervals;
   private final float mobFarmDamageTrigger;
   private final HashMap<Tuple, Float> damageMap;
   private long nextMapEvaluation;

   /** net.minecraft.util.Tuple of 1.12: no equals/hashCode, so the anti mob farm map lookups never match (kept) */
   static final class Tuple {
      final int first;
      final int second;

      Tuple(int first, int second) {
         this.first = first;
         this.second = second;
      }
   }

   public EntityEventHandler() {
      LegacyConfig config = InfernalMobsCore.instance().config;
      this.antiMobFarm = config.getBoolean("general", "AntiMobfarmingEnabled", true);
      this.mobFarmCheckIntervals = (long)config.getDouble("general", "AntiMobFarmCheckInterval", 30) * 1000L;
      this.mobFarmDamageTrigger = (float)config.getDouble("general", "mobFarmDamageThreshold", 150.0);
      this.damageMap = new HashMap<>();
      this.nextMapEvaluation = System.currentTimeMillis();
   }

   @SubscribeEvent
   public void onEntityJoinedWorld(EntityJoinLevelEvent event) {
      if (event.getEntity() instanceof LivingEntity living) {
         String savedMods = living.getPersistentData().getString(InfernalMobsCore.instance().getNBTTag());
         if (!savedMods.equals("")) {
            InfernalMobsCore.instance().addEntityModifiersByString(living, savedMods);
         } else {
            InfernalMobsCore.instance().processEntitySpawn(living);
         }
      }
   }

   @SubscribeEvent
   public void onEntityLivingDeath(LivingDeathEvent event) {
      if (!event.getEntity().level().isClientSide) {
         MobModifier mod = InfernalMobsCore.getMobModifiers(event.getEntity());
         if (mod != null && mod.onDeath()) {
            event.setCanceled(true);
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onEntityLivingSetAttackTarget(LivingChangeTargetEvent event) {
      if (!event.getEntity().level().isClientSide && !event.isCanceled()) {
         MobModifier mod = InfernalMobsCore.getMobModifiers(event.getEntity());
         if (mod != null) {
            mod.onSetAttackTarget(event.getNewAboutToBeSetTarget());
         }
      }
   }

   /** 1.12 EntityLivingBase.setRevengeTarget posted LivingSetAttackTargetEvent too (called from the LivingEntity mixin) */
   public static void onRevengeTarget(LivingEntity entity, LivingEntity target) {
      if (!entity.level().isClientSide) {
         MobModifier mod = InfernalMobsCore.getMobModifiers(entity);
         if (mod != null) {
            mod.onSetAttackTarget(target);
         }
      }
   }

   /** false when 1.12 would not have fired LivingHurtEvent: inside the hurt cooldown with no more damage than the last hit */
   public static boolean reachesHurt(LivingEntity entity, DamageSource source, float amount) {
      return !(entity.invulnerableTime > 10 && !source.is(DamageTypeTags.BYPASSES_COOLDOWN)
         && amount <= ((LivingEntityAccessor)entity).infernalmobs$getLastHurt());
   }

   @SubscribeEvent
   public void onEntityLivingHurt(LivingIncomingDamageEvent event) {
      LivingEntity victim = event.getEntity();
      if (!reachesHurt(victim, event.getSource(), event.getAmount())) {
         return;
      }
      if (event.getSource().getEntity() != victim) {
         MobModifier mod = InfernalMobsCore.getMobModifiers(victim);
         if (mod != null) {
            event.setAmount(mod.onHurt(victim, event.getSource(), event.getAmount()));
         }
         Entity attacker = event.getSource().getEntity();
         if (attacker instanceof LivingEntity livingAttacker) {
            mod = InfernalMobsCore.getMobModifiers(livingAttacker);
            if (mod != null) {
               event.setAmount(mod.onAttack(victim, event.getSource(), event.getAmount()));
            }
         }

         DamageSource s = event.getSource();
         if (this.antiMobFarm && (s.is(DamageTypes.CACTUS) || s.is(DamageTypes.DROWN) || s.is(DamageTypes.FALL) || s.is(DamageTypes.IN_WALL)
               || s.is(DamageTypes.LAVA) || s.getEntity() instanceof FakePlayer)) {
            Tuple cpair = new Tuple((int)victim.getX(), (int)victim.getZ());
            Float value = this.damageMap.get(cpair);
            if (value == null) {
               for (Entry<Tuple, Float> e : this.damageMap.entrySet()) {
                  if (Math.abs(e.getKey().first - cpair.first) < 3 && Math.abs(e.getKey().second - cpair.second) < 3) {
                     e.setValue(e.getValue() + event.getAmount());
                     break;
                  }
               }
            } else {
               this.damageMap.put(cpair, value + event.getAmount());
            }
         }
      }
   }

   @SubscribeEvent
   public void onEntityLivingFall(LivingFallEvent event) {
      if (!event.getEntity().level().isClientSide) {
         MobModifier mod = InfernalMobsCore.getMobModifiers(event.getEntity());
         if (mod != null) {
            event.setCanceled(mod.onFall(event.getDistance()));
         }
      }
   }

   @SubscribeEvent
   public void onEntityLivingJump(LivingEvent.LivingJumpEvent event) {
      if (!event.getEntity().level().isClientSide) {
         MobModifier mod = InfernalMobsCore.getMobModifiers(event.getEntity());
         if (mod != null) {
            mod.onJump(event.getEntity());
         }
      }
   }

   @SubscribeEvent
   public void onEntityLivingUpdate(EntityTickEvent.Pre event) {
      if (!(event.getEntity() instanceof LivingEntity living) || living.level().isClientSide) {
         return;
      }
      MobModifier mod = InfernalMobsCore.getMobModifiers(living);
      if (mod != null) {
         mod.onUpdate(living);
      }

      if (this.antiMobFarm && System.currentTimeMillis() > this.nextMapEvaluation) {
         if (!this.damageMap.isEmpty()) {
            float maxDamage = 0.0F;
            Tuple maxC = null;
            for (Entry<Tuple, Float> e : this.damageMap.entrySet()) {
               float val = e.getValue();
               if (val > maxDamage) {
                  maxC = e.getKey();
                  maxDamage = val;
               }
            }
            if (maxC != null) {
               System.out.println("Infernal Mobs AntiMobFarm damage check, max detected chunk damage value " + maxDamage + " near coords "
                  + maxC.first + ", " + maxC.second);
               if (maxDamage > this.mobFarmDamageTrigger) {
                  NeoForge.EVENT_BUS.post(new MobFarmDetectedEvent(living.level().getChunk(maxC.first, maxC.second), this.mobFarmCheckIntervals,
                     maxDamage));
               }
            }
            this.damageMap.clear();
         }
         this.nextMapEvaluation = System.currentTimeMillis() + this.mobFarmCheckIntervals;
      }
   }

   @SubscribeEvent
   public void onEntityLivingDrops(LivingDropsEvent event) {
      if (!event.getEntity().level().isClientSide) {
         MobModifier mod = InfernalMobsCore.getMobModifiers(event.getEntity());
         if (mod != null) {
            mod.onDropItems(event.getEntity(), event.getSource(), event.getDrops(), 0, event.isRecentlyHit(), 0);
            InfernalMobsCore.removeEntFromElites(event.getEntity());
         }
      }
   }

   /** 1.12 MobFarmDetectedEvent (a ChunkEvent) */
   public static class MobFarmDetectedEvent extends Event {
      public final ChunkAccess chunk;
      public final long triggeringInterval;
      public final float triggeringDamage;

      public MobFarmDetectedEvent(ChunkAccess chunk, long ti, float td) {
         this.chunk = chunk;
         this.triggeringInterval = ti;
         this.triggeringDamage = td;
      }
   }
}
