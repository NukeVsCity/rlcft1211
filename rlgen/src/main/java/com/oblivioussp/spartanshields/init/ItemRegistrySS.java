package com.oblivioussp.spartanshields.init;

import com.oblivioussp.spartanshields.item.ItemShieldBase;
import com.oblivioussp.spartanshields.item.ItemShieldBasic;
import com.oblivioussp.spartanshields.item.ItemShieldExtraMaterial;
import com.oblivioussp.spartanshields.item.ItemShieldObsidian;
import com.oblivioussp.spartanshields.item.ItemShieldSilver;
import com.oblivioussp.spartanshields.util.ConfigHandler;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 1.12 ItemRegistrySS (RLCraft: standard + tower shields, obsidian on; modded metals registered whatever ores exist, uncraftable without
 * the ingot). Tower shield models (ClientProxy.setShieldTEISR): SHIELD, KITE or TOWER.
 */
public final class ItemRegistrySS {
   public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("spartanshields");
   public static final List<DeferredItem<? extends Item>> ALL = new ArrayList<>();
   public static final Map<String, DeferredItem<? extends Item>> BY_NAME = new LinkedHashMap<>();
   /** tower shield -> model kind (0 vanilla shape, 1 kite, 2 tower) and texture name */
   public static final Map<String, Integer> TOWER_MODEL = new LinkedHashMap<>();

   static {
      basic("wood", ConfigHandler.durabilityWoodShield, 15, Items.OAK_PLANKS);
      basic("stone", ConfigHandler.durabilityStoneShield, 5, Items.COBBLESTONE);
      basic("iron", ConfigHandler.durabilityIronShield, 14, Items.IRON_INGOT);
      basic("gold", ConfigHandler.durabilityGoldShield, 22, Items.GOLD_INGOT);
      basic("diamond", ConfigHandler.durabilityDiamondShield, 10, Items.DIAMOND);
      reg("shield_basic_obsidian", () -> new ItemShieldObsidian("shield_basic_obsidian", ConfigHandler.durabilityObsidianShield, 5));
      tower("wood", ConfigHandler.durabilityWoodShield, 15, Items.OAK_PLANKS, 0);
      tower("stone", ConfigHandler.durabilityStoneShield, 5, Items.COBBLESTONE, 0);
      tower("iron", ConfigHandler.durabilityIronShield, 14, Items.IRON_INGOT, 1);
      tower("gold", ConfigHandler.durabilityGoldShield, 22, Items.GOLD_INGOT, 2);
      tower("diamond", ConfigHandler.durabilityDiamondShield, 10, Items.DIAMOND, 1);
      reg("shield_tower_obsidian", () -> new ItemShieldObsidian("shield_tower_obsidian", ConfigHandler.durabilityObsidianShield, 5));
      TOWER_MODEL.put("shield_tower_obsidian", 0);
      mod("bronze", ConfigHandler.durabilityBronzeShield, 12, "ingotBronze", 1);
      mod("steel", ConfigHandler.durabilitySteelShield, 14, "ingotSteel", 1);
      mod("copper", ConfigHandler.durabilityCopperShield, 8, "ingotCopper", 0);
      mod("tin", ConfigHandler.durabilityTinShield, 6, "ingotTin", 0);
      reg("shield_basic_silver", () -> new ItemShieldSilver("shield_basic_silver", ConfigHandler.durabilitySilverShield, 16, "ingotSilver"));
      reg("shield_tower_silver", () -> new ItemShieldSilver("shield_tower_silver", ConfigHandler.durabilitySilverShield, 16, "ingotSilver"));
      TOWER_MODEL.put("shield_tower_silver", 2);
      mod("invar", ConfigHandler.durabilityInvarShield, 12, "ingotInvar", 2);
      mod("platinum", ConfigHandler.durabilityPlatinumShield, 18, "ingotPlatinum", 1);
      mod("electrum", ConfigHandler.durabilityElectrumShield, 8, "ingotElectrum", 2);
      mod("nickel", ConfigHandler.durabilityNickelShield, 6, "ingotNickel", 0);
      mod("lead", ConfigHandler.durabilityLeadShield, 5, "ingotLead", 1);
      mod("constantan", ConfigHandler.durabilityConstantanShield, 7, "ingotConstantan", 2);
   }

   private ItemRegistrySS() {
   }

   private static <T extends ItemShieldBase> DeferredItem<T> reg(String name, Supplier<T> sup) {
      DeferredItem<T> d = ITEMS.register(name, sup);
      ALL.add(d);
      BY_NAME.put(name, d);
      return d;
   }

   private static void basic(String mat, int durability, int ench, Item repair) {
      reg("shield_basic_" + mat, () -> new ItemShieldBasic("shield_basic_" + mat, durability, ench, repair));
   }

   private static void tower(String mat, int durability, int ench, Item repair, int model) {
      reg("shield_tower_" + mat, () -> new ItemShieldBasic("shield_tower_" + mat, durability, ench, repair));
      TOWER_MODEL.put("shield_tower_" + mat, model);
   }

   private static void mod(String mat, int durability, int ench, String ore, int model) {
      reg("shield_basic_" + mat, () -> new ItemShieldExtraMaterial("shield_basic_" + mat, durability, ench, ore));
      reg("shield_tower_" + mat, () -> new ItemShieldExtraMaterial("shield_tower_" + mat, durability, ench, ore));
      TOWER_MODEL.put("shield_tower_" + mat, model);
   }

   public static Item get(String name) {
      DeferredItem<? extends Item> d = BY_NAME.get(name);
      return d == null ? null : d.get();
   }
}
