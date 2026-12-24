package net.silentchaos512.scalinghealth.event;

import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.silentchaos512.scalinghealth.ScalingHealth;
import net.silentchaos512.scalinghealth.config.Config;
import net.silentchaos512.scalinghealth.entity.EntityBlightFire;
import net.silentchaos512.scalinghealth.init.ModItems;
import net.silentchaos512.scalinghealth.network.NetworkHandler;

/** 1.12 BlightHandler: the blight flag (entity data "ScalingHealth.IsBlight"), blight fire, potion effects, death handling. */
public final class BlightHandler {
   public static final BlightHandler INSTANCE = new BlightHandler();
   private static final String NBT_BLIGHT = "ScalingHealth.IsBlight";
   private static final int UPDATE_DELAY = 200;

   private BlightHandler() {
   }

   public static boolean isBlight(LivingEntity entityLiving) {
      return entityLiving != null && entityLiving.getPersistentData().getBoolean(NBT_BLIGHT);
   }

   public static void markBlight(LivingEntity entityLiving, boolean isBlight) {
      if (entityLiving != null) {
         entityLiving.getPersistentData().putBoolean(NBT_BLIGHT, isBlight);
         if (!isBlight) {
            EntityBlightFire blightFire = getBlightFire(entityLiving);
            if (blightFire != null) {
               blightFire.discard();
            }
         }
      }
   }

   static void spawnBlightFire(LivingEntity blight) {
      if (!blight.level().isClientSide && getBlightFire(blight) == null) {
         EntityBlightFire fire = new EntityBlightFire(blight);
         fire.setPos(blight.getX(), blight.getY(), blight.getZ());
         blight.level().addFreshEntity(fire);
         if (Config.Mob.Blight.fireRidesBlight) {
            fire.startRiding(blight);
         }
      }
   }

   @Nullable
   private static EntityBlightFire getBlightFire(LivingEntity blight) {
      Level level = blight.level();
      Iterable<? extends Entity> all;
      if (level instanceof ServerLevel server) {
         all = server.getEntities(EntityTypeTest.forClass(EntityBlightFire.class), e -> true);
      } else {
         // client (MessageMarkBlight false): 1.12 searched the whole client world; fires stay on their blight
         all = level.getEntities(EntityTypeTest.forClass(EntityBlightFire.class), blight.getBoundingBox().inflate(64.0), e -> true);
      }
      for (Entity e : all) {
         if (e instanceof EntityBlightFire fire && blight.equals(fire.getParent())) {
            return fire;
         }
      }
      return null;
   }

   static void applyBlightPotionEffects(LivingEntity entityLiving) {
      int duration = Config.Mob.Blight.potionDuration;
      if (duration < 0) {
         duration = Integer.MAX_VALUE;
      } else if (duration == 0) {
         return;
      }
      if (Config.Mob.Blight.invisibility) {
         entityLiving.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, duration, 0, true, false));
      }
      if (Config.Mob.Blight.fireResist) {
         entityLiving.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, duration, 0, true, false));
      }
      if (Config.Mob.Blight.speedAmp > -1) {
         entityLiving.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, duration, Config.Mob.Blight.speedAmp, true, false));
      }
      if (Config.Mob.Blight.strengthAmp > -1) {
         entityLiving.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, duration, Config.Mob.Blight.strengthAmp, true, false));
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onBlightKilled(LivingDeathEvent event) {
      if (event.getSource() != null && isBlight(event.getEntity()) && !event.getEntity().level().isClientSide) {
         Entity entitySource = event.getSource().getEntity();
         boolean isTamedAnimal = entitySource instanceof TamableAnimal tame && tame.isTame();
         LivingEntity blight = event.getEntity();
         if (!(entitySource instanceof Player) && !isTamedAnimal) {
            if (Config.Mob.Blight.notifyOnDeath) {
               Component deathMessage = event.getSource().getLocalizedDeathMessage(blight);
               if (deathMessage.getContents() instanceof TranslatableContents original) {
                  // 1.12: a new translation with only the blight's name as argument
                  Component newMessage = Component.translatable(original.getKey(), Component.literal("Blight ").append(blight.getName()));
                  ScalingHealth.LOGGER.info("Blight {} has died", blight.getName().getString());
                  for (Player p : blight.level().players()) {
                     p.sendSystemMessage(newMessage);
                  }
               }
            }
         } else {
            Player player;
            LivingEntity actualKiller;
            if (isTamedAnimal) {
               player = ((TamableAnimal)entitySource).getOwner() instanceof Player owner ? owner : null;
               actualKiller = (LivingEntity)entitySource;
            } else {
               actualKiller = player = (Player)entitySource;
            }
            if (Config.Mob.Blight.notifyOnDeath && player != null) {
               ScalingHealth.LOGGER.info("Blight {} was killed by {}", blight.getName().getString(), actualKiller.getName().getString());
               for (Player p : player.level().players()) {
                  p.sendSystemMessage(Component.translatable("blight.scalinghealth.killedByPlayer", blight.getName(), actualKiller.getName()));
               }
            }
            boolean canGetHearts = !(player instanceof FakePlayer) || Config.FakePlayer.generateHearts;
            int min = Config.Items.Heart.blightMin;
            int max = Config.Items.Heart.blightMax;
            int heartCount = ScalingHealth.random.nextInt(max - min + 1) + min;
            if (canGetHearts && heartCount > 0) {
               Item itemToDrop = Config.Items.Heart.dropShardsInstead ? ModItems.crystalShard.get() : ModItems.heart.get();
               blight.spawnAtLocation(new ItemStack(itemToDrop, heartCount), 0.0F);
            }
         }
      }
   }

   /** LivingUpdateEvent */
   @SubscribeEvent
   public void onBlightUpdate(EntityTickEvent.Pre event) {
      if (event.getEntity() instanceof LivingEntity entityLiving && !entityLiving.level().isClientSide && isBlight(entityLiving)) {
         Level world = entityLiving.level();
         if ((world.getGameTime() + (long)entityLiving.getId()) % UPDATE_DELAY == 0L) {
            NetworkHandler.sendToAllAround(new NetworkHandler.MessageMarkBlight(entityLiving, true), entityLiving, 128.0);
            if (getBlightFire(entityLiving) == null) {
               spawnBlightFire(entityLiving);
            }
            applyBlightPotionEffects(entityLiving);
         }
      }
   }

   /** LivingAttackEvent: blights don't suffocate in walls. */
   @SubscribeEvent
   public void onBlightAttack(LivingIncomingDamageEvent event) {
      LivingEntity entity = event.getEntity();
      if (entity != null && !entity.level().isClientSide && isBlight(entity) && Config.Mob.Blight.immuneToSuffocation
         && event.getSource().is(DamageTypes.IN_WALL)) {
         event.setCanceled(true);
      }
   }
}
