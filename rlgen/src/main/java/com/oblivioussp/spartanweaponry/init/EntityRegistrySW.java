package com.oblivioussp.spartanweaponry.init;

import com.oblivioussp.spartanweaponry.entity.projectile.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 1.12 EntityRegistrySW: the 1.12 entity names (incl. the "bolt_specral" typo), tracking range 64, update interval 10 (boomerang 5). */
public final class EntityRegistrySW {
   public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, "spartanweaponry");

   public static final DeferredHolder<EntityType<?>, EntityType<EntityBoltTipped>> BOLT = reg("bolt", EntityBoltTipped::new, 0.5F, 10);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityBoltSpectral>> BOLT_SPECTRAL = reg("bolt_specral", EntityBoltSpectral::new, 0.5F, 10);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityThrownWeapon>> DAGGER_THROWN = reg("dagger_thrown", EntityThrownWeapon::new, 0.5F, 10);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityThrowingKnife>> THROWING_KNIFE = reg("throwing_knife", EntityThrowingKnife::new, 0.5F, 10);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityThrowingAxe>> THROWING_AXE = reg("throwing_axe", EntityThrowingAxe::new, 0.5F, 10);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityThrownJavelin>> JAVELIN_THROWN = reg("javelin_thrown", EntityThrownJavelin::new, 0.5F, 10);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityArrowWood>> ARROW_WOOD = reg("arrow_wood", EntityArrowWood::new, 0.5F, 10);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityArrowIron>> ARROW_IRON = reg("arrow_iron", EntityArrowIron::new, 0.5F, 10);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityArrowDiamond>> ARROW_DIAMOND = reg("arrow_diamond", EntityArrowDiamond::new, 0.5F, 10);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityArrowExplosive>> ARROW_EXPLOSIVE = reg("arrow_explosive", EntityArrowExplosive::new, 0.5F, 10);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityBoomerang>> BOOMERANG_THROWN = reg("boomerang_thrown", EntityBoomerang::new, 0.5F, 5);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityDynamite>> DYNAMITE = reg("dynamite", EntityDynamite::new, 0.25F, 10);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityBoltDiamond>> BOLT_DIAMOND = reg("bolt_diamond", EntityBoltDiamond::new, 0.5F, 10);

   private EntityRegistrySW() {
   }

   private static <T extends net.minecraft.world.entity.Entity> DeferredHolder<EntityType<?>, EntityType<T>> reg(String name, EntityType.EntityFactory<T> f, float size,
                                                                                                         int interval) {
      return ENTITIES.register(name, () -> EntityType.Builder.of(f, MobCategory.MISC).sized(size, size).clientTrackingRange(4).updateInterval(interval)
         .build("spartanweaponry:" + name));
   }
}
