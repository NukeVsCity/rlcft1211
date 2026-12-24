package bettercombat.mod.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;

/**
 * 1.12 ConfigurationHandler (config version 5) with the values of RLCraft 2.9.3 config/bettercombatmod.cfg hard coded. The class lists
 * name 1.12 classes; LEGACY_CLASSES maps the vanilla ones to their 1.21 classes (Better Survival classes are not ported, so they are
 * skipped like a missing class in 1.12).
 */
public class ConfigurationHandler {
   public static boolean requireFullEnergy = false;
   public static boolean hitSound = true;
   public static boolean critSound = true;
   public static boolean moreSprint = false;
   public static boolean moreSweep = false;
   public static boolean randomCrits = true;
   public static boolean weakerOffhand = true;
   public static boolean enableOffHandAttack = true;
   public static float offHandEfficiency = 0.5F;
   public static float critChance = 0.2F;
   public static boolean requireEnergyToRandomCrit = true;
   public static boolean requireEnergyToJumpCrit = true;
   public static float distanceToJumpCrit = 2.0F;
   private static String[] itemClassWhitelist = new String[]{
      "net.minecraft.item.ItemSword",
      "net.minecraft.item.ItemAxe",
      "net.minecraft.item.ItemSpade",
      "net.minecraft.item.ItemPickaxe",
      "net.minecraft.item.ItemHoe",
      "com.mujmajnkraft.bettersurvival.items.ItemBattleAxe",
      "com.mujmajnkraft.bettersurvival.items.ItemDagger",
      "com.mujmajnkraft.bettersurvival.items.ItemHammer"
   };
   private static String[] itemInstWhitelist = new String[0];
   private static String[] entityBlacklist = new String[]{
      "net.minecraft.entity.passive.EntityHorse",
      "net.minecraft.entity.item.EntityArmorStand",
      "net.minecraft.entity.passive.EntityVillager",
      "net.minecraft.entity.item.EntityItemFrame"
   };
   private static final Map<String, String> LEGACY_CLASSES = Map.of(
      "net.minecraft.item.ItemSword", "net.minecraft.world.item.SwordItem",
      "net.minecraft.item.ItemAxe", "net.minecraft.world.item.AxeItem",
      "net.minecraft.item.ItemSpade", "net.minecraft.world.item.ShovelItem",
      "net.minecraft.item.ItemPickaxe", "net.minecraft.world.item.PickaxeItem",
      "net.minecraft.item.ItemHoe", "net.minecraft.world.item.HoeItem",
      "net.minecraft.entity.passive.EntityHorse", "net.minecraft.world.entity.animal.horse.Horse",
      "net.minecraft.entity.item.EntityArmorStand", "net.minecraft.world.entity.decoration.ArmorStand",
      "net.minecraft.entity.passive.EntityVillager", "net.minecraft.world.entity.npc.Villager",
      "net.minecraft.entity.item.EntityItemFrame", "net.minecraft.world.entity.decoration.ItemFrame"
   );
   private static Class<?>[] itemClassWhiteArray = new Class[0];
   private static Item[] itemInstWhiteArray = new Item[0];
   private static Class<?>[] entityBlackArray = new Class[0];

   private static Class<?> find(String name) {
      try {
         return Class.forName(LEGACY_CLASSES.getOrDefault(name, name));
      } catch (ClassNotFoundException e) {
         return null;
      }
   }

   public static void createInstLists() {
      List<Class<?>> classList = new ArrayList<>();
      for (String className : itemClassWhitelist) {
         Class<?> c = find(className);
         if (c != null) {
            classList.add(c);
         }
      }
      itemClassWhiteArray = classList.toArray(new Class[0]);
      classList.clear();
      for (String className : entityBlacklist) {
         Class<?> c = find(className);
         if (c != null) {
            classList.add(c);
         }
      }
      entityBlackArray = classList.toArray(new Class[0]);
      List<Item> itemList = new ArrayList<>();
      for (String itemName : itemInstWhitelist) {
         ResourceLocation id = ResourceLocation.tryParse(itemName);
         if (id != null && BuiltInRegistries.ITEM.containsKey(id)) {
            itemList.add(BuiltInRegistries.ITEM.get(id));
         }
      }
      itemInstWhiteArray = itemList.toArray(new Item[0]);
   }

   public static boolean isItemAttackUsable(Item item) {
      return Arrays.stream(itemInstWhiteArray).anyMatch(blItem -> blItem == item)
         ? true
         : Arrays.stream(itemClassWhiteArray).anyMatch(wlClass -> wlClass.isInstance(item));
   }

   public static boolean isEntityAttackable(Entity entity) {
      return Arrays.stream(entityBlackArray).noneMatch(eClass -> eClass.isInstance(entity));
   }
}
