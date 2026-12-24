package atomicstryker.infernalmobs.common;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

/**
 * 1.12 names of 1.21 entities. Infernal Mobs keys its config by {@code entity.getClass().getSimpleName()} (useSimpleEntityClassnames
 * is true in RLCraft) and builds the display name from {@code EntityList.getEntityString}. The Ice and Fire and Lycanites ports keep
 * their 1.12 class names, vanilla 1.21 classes were renamed (Zombie was EntityZombie), so vanilla types map to their 1.12 class and
 * EntityList name here. Mobs that did not exist in 1.12 keep their 1.21 class name.
 */
public final class LegacyNames {
   private static final Map<EntityType<?>, String[]> VANILLA = new HashMap<>();

   private LegacyNames() {
   }

   private static void put(EntityType<?> type, String className, String entityName) {
      VANILLA.put(type, new String[]{className, entityName});
   }

   static {
      // 1.12 EntityList.init: register(id, key, class, name)
      put(EntityType.ELDER_GUARDIAN, "EntityElderGuardian", "ElderGuardian");
      put(EntityType.WITHER_SKELETON, "EntityWitherSkeleton", "WitherSkeleton");
      put(EntityType.STRAY, "EntityStray", "Stray");
      put(EntityType.HUSK, "EntityHusk", "Husk");
      put(EntityType.ZOMBIE_VILLAGER, "EntityZombieVillager", "ZombieVillager");
      put(EntityType.EVOKER, "EntityEvoker", "EvocationIllager");
      put(EntityType.VEX, "EntityVex", "Vex");
      put(EntityType.VINDICATOR, "EntityVindicator", "VindicationIllager");
      put(EntityType.ILLUSIONER, "EntityIllusionIllager", "IllusionIllager");
      put(EntityType.CREEPER, "EntityCreeper", "Creeper");
      put(EntityType.SKELETON, "EntitySkeleton", "Skeleton");
      put(EntityType.SPIDER, "EntitySpider", "Spider");
      put(EntityType.GIANT, "EntityGiantZombie", "Giant");
      put(EntityType.ZOMBIE, "EntityZombie", "Zombie");
      put(EntityType.SLIME, "EntitySlime", "Slime");
      put(EntityType.GHAST, "EntityGhast", "Ghast");
      put(EntityType.ZOMBIFIED_PIGLIN, "EntityPigZombie", "PigZombie");
      put(EntityType.ENDERMAN, "EntityEnderman", "Enderman");
      put(EntityType.CAVE_SPIDER, "EntityCaveSpider", "CaveSpider");
      put(EntityType.SILVERFISH, "EntitySilverfish", "Silverfish");
      put(EntityType.BLAZE, "EntityBlaze", "Blaze");
      put(EntityType.MAGMA_CUBE, "EntityMagmaCube", "LavaSlime");
      put(EntityType.ENDER_DRAGON, "EntityDragon", "EnderDragon");
      put(EntityType.WITHER, "EntityWither", "WitherBoss");
      put(EntityType.WITCH, "EntityWitch", "Witch");
      put(EntityType.ENDERMITE, "EntityEndermite", "Endermite");
      put(EntityType.GUARDIAN, "EntityGuardian", "Guardian");
      put(EntityType.SHULKER, "EntityShulker", "Shulker");
      put(EntityType.IRON_GOLEM, "EntityIronGolem", "VillagerGolem");
      put(EntityType.SNOW_GOLEM, "EntitySnowman", "SnowMan");
      put(EntityType.WOLF, "EntityWolf", "Wolf");
      put(EntityType.POLAR_BEAR, "EntityPolarBear", "PolarBear");
      put(EntityType.LLAMA, "EntityLlama", "Llama");
      put(EntityType.RABBIT, "EntityRabbit", "Rabbit");
   }

   /** what 1.12 {@code entity.getClass().getSimpleName()} gave */
   public static String simpleClassName(Entity entity) {
      String[] v = VANILLA.get(entity.getType());
      return v != null && entity.getClass().getName().startsWith("net.minecraft.") ? v[0] : entity.getClass().getSimpleName();
   }

   /**
    * what 1.12 {@code EntityList.getEntityString} gave: the old CamelCase name for vanilla mobs, "modid.name" for mod entities (Forge
    * registerModEntity names; the 1.12 mods registered them under their id path).
    */
   public static String entityString(Entity entity) {
      String[] v = VANILLA.get(entity.getType());
      if (v != null) {
         return v[1];
      }
      ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
      return key.getNamespace().equals("minecraft") ? key.getPath() : key.getNamespace() + "." + key.getPath();
   }
}
