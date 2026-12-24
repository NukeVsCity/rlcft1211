package net.silentchaos512.scalinghealth.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.silentchaos512.scalinghealth.config.Config;

/** 1.12 PetEventHandler: tamed animals heal 2 every "Regen Delay" (600) ticks when not recently hurt. */
public class PetEventHandler {
   public static PetEventHandler INSTANCE = new PetEventHandler();

   @SubscribeEvent
   public void onLivingUpdate(EntityTickEvent.Pre event) {
      int regenDelay = Config.PET_REGEN_DELAY;
      if (regenDelay > 0 && event.getEntity() instanceof LivingEntity entity && !entity.level().isClientSide) {
         boolean isTamed = entity instanceof TamableAnimal tame && tame.isTame();
         boolean isRegenTime = entity.invulnerableTime <= 0 && entity.tickCount % regenDelay == 0;
         if (isTamed && isRegenTime) {
            entity.heal(2.0F);
         }
      }
   }
}
