package com.oblivioussp.spartanweaponry.api;

import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponProperty;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

/**
 * 1.12 ToolMaterialEx: a tool material (harvest level, max uses, efficiency, damage, enchantability as 1.12 Item.ToolMaterial) plus the
 * repair ore dictionary name (a 1.21 item tag: plankWood = #minecraft:planks, ingotIron = #c:ingots/iron, ...), the two tint colours for
 * the generic modded material textures and material weapon properties (silver: +50% damage against undead).
 */
public class ToolMaterialEx {
   public static final ToolMaterialEx WOOD = new ToolMaterialEx("wood", "plankWood", 0, 59, 2.0F, 0.0F, 15);
   public static final ToolMaterialEx STONE = new ToolMaterialEx("stone", "cobblestone", 1, 131, 4.0F, 1.0F, 5);
   public static final ToolMaterialEx IRON = new ToolMaterialEx("iron", "ingotIron", 2, 250, 6.0F, 2.0F, 14);
   public static final ToolMaterialEx GOLD = new ToolMaterialEx("gold", "ingotGold", 0, 32, 12.0F, 0.0F, 22);
   public static final ToolMaterialEx DIAMOND = new ToolMaterialEx("diamond", "gemDiamond", 3, 1561, 8.0F, 3.0F, 10);
   /** EnumHelper.addToolMaterial("sw_leather", 1, 128, 2.0F, 0.0F, 5), repair item leather */
   public static final ToolMaterialEx LEATHER = new ToolMaterialEx("leather", "leather", 1, 128, 2.0F, 0.0F, 5);

   protected String unlocName;
   protected String modId = "spartanweaponry";
   protected String repairOreDict;
   protected float baseDamage;
   protected int harvestLevel;
   protected int maxUses;
   protected float efficiency;
   protected int enchantability;
   protected int colourPrimary = 8355711;
   protected int colourSecondary = 16777215;
   protected List<WeaponProperty> properties = new ArrayList<>();
   private Tier tier;

   protected ToolMaterialEx(String unlocName, String repairOreDict, int harvestLevel, int maxUses, float efficiency, float baseDamage, int enchantability) {
      this.unlocName = unlocName;
      this.repairOreDict = repairOreDict;
      this.harvestLevel = harvestLevel;
      this.maxUses = maxUses;
      this.efficiency = efficiency;
      this.baseDamage = baseDamage;
      this.enchantability = enchantability;
   }

   public ToolMaterialEx(String unlocalizedName, String repairMaterialOreDict, String externalModId, int primaryColour, int secondaryColour,
                         int harvestLevel, int maxUses, float efficiency, float baseDamage, int enchantability, WeaponProperty... weaponProperties) {
      this(unlocalizedName, repairMaterialOreDict, harvestLevel, maxUses, efficiency, baseDamage, enchantability);
      this.modId = externalModId;
      this.colourPrimary = primaryColour;
      this.colourSecondary = secondaryColour;
      this.properties.addAll(List.of(weaponProperties));
   }

   /** the 1.12 constructor that takes an existing tool material (spartanfire: Ice and Fire's materials) */
   public static ToolMaterialEx of(String unlocalizedName, String repairOreDict, String externalModId, int harvestLevel, int maxUses, float efficiency,
                                   float baseDamage, int enchantability, WeaponProperty... weaponProperties) {
      ToolMaterialEx m = new ToolMaterialEx(unlocalizedName, repairOreDict, harvestLevel, maxUses, efficiency, baseDamage, enchantability);
      m.modId = externalModId;
      m.properties.addAll(List.of(weaponProperties));
      return m;
   }

   /** 1.12 ore dictionary name -> 1.21 item tag (a "mod:item" string is a single item) */
   public static TagKey<Item> oreTag(String ore) {
      String t = switch (ore) {
         case "plankWood" -> "minecraft:planks";
         case "cobblestone" -> "c:cobblestones";
         case "leather" -> "c:leathers";
         case "gemDiamond" -> "c:gems/diamond";
         case "string" -> "c:strings";
         case "stickWood" -> "c:rods/wooden";
         default -> {
            if (ore.contains(":")) {
               yield ore;
            }
            String[] split = ore.split("(?=[A-Z])", 2);
            yield "c:" + split[0] + "s/" + split[1].toLowerCase();
         }
      };
      return TagKey.create(Registries.ITEM, ResourceLocation.parse(t));
   }

   public Tier getMaterial() {
      if (this.tier == null) {
         final TagKey<Block> incorrect = switch (this.harvestLevel) {
            case 0 -> BlockTags.INCORRECT_FOR_WOODEN_TOOL;
            case 1 -> BlockTags.INCORRECT_FOR_STONE_TOOL;
            case 2 -> BlockTags.INCORRECT_FOR_IRON_TOOL;
            default -> BlockTags.INCORRECT_FOR_DIAMOND_TOOL;
         };
         final ToolMaterialEx self = this;
         this.tier = new Tier() {
            @Override
            public int getUses() {
               return self.maxUses;
            }

            @Override
            public float getSpeed() {
               return self.efficiency;
            }

            @Override
            public float getAttackDamageBonus() {
               return self.baseDamage;
            }

            @Override
            public TagKey<Block> getIncorrectBlocksForDrops() {
               return incorrect;
            }

            @Override
            public int getEnchantmentValue() {
               return self.enchantability;
            }

            @Override
            public Ingredient getRepairIngredient() {
               return self.repairOreDict.contains(":") ? Ingredient.of(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse(self.repairOreDict)))
                  : Ingredient.of(oreTag(self.repairOreDict));
            }
         };
      }
      return this.tier;
   }

   public String getUnlocName() {
      return this.unlocName;
   }

   public String getFullUnlocName() {
      return String.format("material.%s:%s", this.modId, this.unlocName);
   }

   public String getOreDictForRepairMaterial() {
      return this.repairOreDict;
   }

   /** OreDictionary.itemMatches against the repair ore (false if no item has it, like a missing ore name) */
   public boolean doesOreDictMatch(ItemStack stack) {
      if (this.repairOreDict.contains(":")) {
         return stack.getItem() == net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse(this.repairOreDict));
      }
      return stack.is(oreTag(this.repairOreDict));
   }

   /** the 1.12 "can't craft, missing material" check: no item carries the ore name */
   public boolean oreExists() {
      if (this.repairOreDict.contains(":")) {
         return net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(this.repairOreDict));
      }
      return net.minecraft.core.registries.BuiltInRegistries.ITEM.getTag(oreTag(this.repairOreDict)).map(s -> s.size() > 0).orElse(false);
   }

   public int getPrimaryColour() {
      return this.colourPrimary;
   }

   public int getSecondaryColour() {
      return this.colourSecondary;
   }

   public String getModId() {
      return this.modId;
   }

   public int getMaxUses() {
      return this.maxUses;
   }

   public float getEfficiency() {
      return this.efficiency;
   }

   public float getAttackDamage() {
      return this.baseDamage;
   }

   public int getHarvestLevel() {
      return this.harvestLevel;
   }

   public int getEnchantability() {
      return this.enchantability;
   }

   public boolean hasAnyWeaponProperty() {
      return !this.properties.isEmpty();
   }

   public boolean hasWeaponProperty(WeaponProperty prop) {
      return this.properties.contains(prop);
   }

   public WeaponProperty getFirstWeaponPropertyWithType(String type) {
      for (WeaponProperty property : this.properties) {
         if (property.getType().equals(type)) {
            return property;
         }
      }
      return null;
   }

   public List<WeaponProperty> getAllWeaponProperties() {
      return this.properties;
   }
}
