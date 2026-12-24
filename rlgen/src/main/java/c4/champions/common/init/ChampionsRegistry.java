package c4.champions.common.init;

import c4.champions.Champions;
import c4.champions.common.capability.Championship;
import c4.champions.common.entity.EntityArcticSpark;
import c4.champions.common.entity.EntityCinderSpark;
import c4.champions.common.entity.EntityJail;
import c4.champions.common.loot.EntityIsChampion;
import c4.champions.common.potion.PotionInjured;
import c4.champions.common.potion.PotionJailed;
import c4.champions.common.potion.PotionPlague;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * 1.12 ChampionsRegistry: the potions jailed/plague/injured, the entities entity_jail (tracker 160 blocks, no position updates),
 * arctic_spark and cinder_spark (80 blocks, every 3 ticks), the loot entity property champions:is_champion (a 1.21 loot condition), the
 * championship capability (an attachment). The champion egg item is not ported.
 */
public class ChampionsRegistry {
   public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, Champions.MODID);
   public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, Champions.MODID);
   public static final DeferredRegister<LootItemConditionType> CONDITIONS = DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, Champions.MODID);
   public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Champions.MODID);

   public static final DeferredHolder<MobEffect, MobEffect> JAILED = EFFECTS.register("jailed", PotionJailed::new);
   public static final DeferredHolder<MobEffect, MobEffect> PLAGUE = EFFECTS.register("plague", PotionPlague::new);
   public static final DeferredHolder<MobEffect, MobEffect> INJURED = EFFECTS.register("injured", PotionInjured::new);

   public static final DeferredHolder<EntityType<?>, EntityType<EntityJail>> ENTITY_JAIL = ENTITIES.register("entity_jail",
      () -> EntityType.Builder.<EntityJail>of(EntityJail::new, MobCategory.MISC).sized(0.0F, 0.0F).fireImmune().clientTrackingRange(10)
         .updateInterval(Integer.MAX_VALUE).build("champions:entity_jail"));
   public static final DeferredHolder<EntityType<?>, EntityType<EntityArcticSpark>> ARCTIC_SPARK = ENTITIES.register("arctic_spark",
      () -> EntityType.Builder.<EntityArcticSpark>of(EntityArcticSpark::new, MobCategory.MISC).sized(0.3125F, 0.3125F).clientTrackingRange(5)
         .updateInterval(3).build("champions:arctic_spark"));
   public static final DeferredHolder<EntityType<?>, EntityType<EntityCinderSpark>> CINDER_SPARK = ENTITIES.register("cinder_spark",
      () -> EntityType.Builder.<EntityCinderSpark>of(EntityCinderSpark::new, MobCategory.MISC).sized(0.3125F, 0.3125F).clientTrackingRange(5)
         .updateInterval(3).build("champions:cinder_spark"));

   public static final DeferredHolder<LootItemConditionType, LootItemConditionType> IS_CHAMPION = CONDITIONS.register("is_champion",
      () -> new LootItemConditionType(EntityIsChampion.CODEC));

   public static final DeferredHolder<AttachmentType<?>, AttachmentType<Championship>> CHAMPIONSHIP = ATTACHMENTS.register("championship",
      () -> AttachmentType.serializable(Championship::new).build());

   public static final ResourceKey<DamageType> REFLECTING_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE,
      ResourceLocation.fromNamespaceAndPath(Champions.MODID, "reflecting"));
   public static final ResourceKey<DamageType> CINDER_SPARK_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE,
      ResourceLocation.fromNamespaceAndPath(Champions.MODID, "cinder_spark"));

   public static void register(IEventBus modBus) {
      EFFECTS.register(modBus);
      ENTITIES.register(modBus);
      CONDITIONS.register(modBus);
      ATTACHMENTS.register(modBus);
   }
}
