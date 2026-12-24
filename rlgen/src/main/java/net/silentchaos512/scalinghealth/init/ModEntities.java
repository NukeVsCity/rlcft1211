package net.silentchaos512.scalinghealth.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.scalinghealth.ScalingHealth;
import net.silentchaos512.scalinghealth.entity.EntityBlightFire;

/** 1.12 ModEntities: registerEntity(EntityBlightFire, "BlightFire", 64, 20, true) (1.12 SRegistry lower-cased the name). */
public class ModEntities {
   public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, ScalingHealth.MOD_ID_LOWER);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityBlightFire>> BLIGHT_FIRE = ENTITIES.register("blightfire",
      () -> EntityType.Builder.<EntityBlightFire>of(EntityBlightFire::new, MobCategory.MISC).sized(0.6F, 1.8F).clientTrackingRange(4)
         .updateInterval(20).noSave().build("blightfire"));
}
