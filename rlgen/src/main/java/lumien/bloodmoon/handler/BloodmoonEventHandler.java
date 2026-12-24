package lumien.bloodmoon.handler;

import lumien.bloodmoon.config.BloodmoonConfig;
import lumien.bloodmoon.server.BloodmoonHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** 1.12 BloodmoonEventHandler (server side; the fog hook lives in BloodmoonClient). */
public class BloodmoonEventHandler {
   @SubscribeEvent
   public void loadWorld(LevelEvent.Load event) {
      if (event.getLevel() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD) {
         BloodmoonHandler.INSTANCE = level.getDataStorage().computeIfAbsent(
            new SavedData.Factory<>(BloodmoonHandler::new, BloodmoonHandler::load, null), "Bloodmoon");
         BloodmoonHandler.INSTANCE.setDirty();
         BloodmoonHandler.INSTANCE.setOverworld(level);
         BloodmoonHandler.INSTANCE.updateClients();
      }
   }

   @SubscribeEvent
   public void livingDrops(LivingDropsEvent event) {
      if (!event.getEntity().level().isClientSide && event.getSource().is(DamageTypes.FELL_OUT_OF_WORLD)
         && event.getEntity().getPersistentData().getBoolean("bloodmoonSpawned")) {
         event.setCanceled(true);
      }
   }

   /** LivingUpdateEvent: "Vanish" (RLCraft on): blood moon mobs die (onKillCommand, out of world damage) after the blood moon. */
   @SubscribeEvent
   public void livingUpdate(EntityTickEvent.Pre event) {
      if (BloodmoonConfig.GENERAL.VANISH && BloodmoonHandler.INSTANCE != null && event.getEntity() instanceof LivingEntity living
         && living.level().dimension() == Level.OVERWORLD && !living.level().isClientSide && !BloodmoonHandler.INSTANCE.isBloodmoonActive()
         && living.level().getGameTime() % 20L == 0L && Math.random() <= 0.2F && living.getPersistentData().getBoolean("bloodmoonSpawned")) {
         living.hurt(living.damageSources().fellOutOfWorld(), Float.MAX_VALUE);
      }
   }

   /** PlayerSleepInBedEvent: OTHER_PROBLEM and a message during a blood moon. */
   @SubscribeEvent
   public void sleepInBed(CanPlayerSleepEvent event) {
      if (BloodmoonHandler.INSTANCE != null && BloodmoonConfig.GENERAL.NO_SLEEP && BloodmoonHandler.INSTANCE.isBloodmoonActive()) {
         event.setProblem(Player.BedSleepingProblem.OTHER_PROBLEM);
         event.getEntity().sendSystemMessage(Component.translatable("text.bloodmoon.nosleep").withStyle(ChatFormatting.RED));
      }
   }

   @SubscribeEvent
   public void playerJoinedWorld(EntityJoinLevelEvent event) {
      if (BloodmoonHandler.INSTANCE != null && !event.getLevel().isClientSide) {
         BloodmoonHandler.INSTANCE.playerJoinedWorld(event);
      }
   }

   @SubscribeEvent
   public void endWorldTick(LevelTickEvent.Post event) {
      if (BloodmoonHandler.INSTANCE != null) {
         BloodmoonHandler.INSTANCE.endWorldTick(event.getLevel());
      }
   }
}
