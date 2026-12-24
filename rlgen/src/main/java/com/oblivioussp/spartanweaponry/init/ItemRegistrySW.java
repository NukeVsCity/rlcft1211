package com.oblivioussp.spartanweaponry.init;

import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.WeaponProperties;
import com.oblivioussp.spartanweaponry.inventory.ContainerQuiver;
import com.oblivioussp.spartanweaponry.item.*;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 1.12 ItemRegistrySW: every weapon type (parrying dagger off in RLCraft) in wood, stone, iron, gold, diamond (leather for bows and
 * crossbows), the 10 modded materials (registered in 1.12 whatever ores exist; craftable in RLCraft only with steel, bronze and silver
 * ingots), arrows, bolts, quivers, dynamite and the 1.12 "material" meta item as handle / pole / explosive_charge.
 */
public final class ItemRegistrySW {
   public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("spartanweaponry");
   public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, "spartanweaponry");
   /** creative tabs: TAB_SW, TAB_SW_MOD, TAB_SW_ARROWS_BOLTS */
   public static final List<DeferredItem<? extends Item>> TAB_SW = new ArrayList<>();
   public static final List<DeferredItem<? extends Item>> TAB_SW_MOD = new ArrayList<>();
   public static final List<DeferredItem<? extends Item>> TAB_SW_ARROWS_BOLTS = new ArrayList<>();
   /** modded material weapons and their material (item colours) */
   public static final Map<DeferredItem<? extends Item>, ToolMaterialEx> MODDED = new LinkedHashMap<>();
   public static final Map<String, DeferredItem<? extends Item>> BY_NAME = new LinkedHashMap<>();
   public static final List<ToolMaterialEx> customMaterials = new ArrayList<>();

   public static final DeferredHolder<MenuType<?>, MenuType<ContainerQuiver>> QUIVER_MENU = MENUS.register("quiver",
      () -> IMenuTypeExtension.create(ContainerQuiver::fromNetwork));

   public static ToolMaterialEx materialCopper, materialTin, materialBronze, materialSteel, materialSilver, materialInvar, materialPlatinum,
      materialElectrum, materialNickel, materialLead;

   static {
      registerModdedMaterials();
   }

   public static final DeferredItem<Item> handle = reg(TAB_SW, "handle", () -> new ItemSW("handle"));
   public static final DeferredItem<Item> pole = reg(TAB_SW, "pole", () -> new ItemSW("pole"));
   public static final DeferredItem<Item> explosiveCharge = reg(TAB_SW, "explosive_charge", () -> new ItemSW("explosive_charge"));

   static {
      ToolMaterialEx[] mats = {ToolMaterialEx.WOOD, ToolMaterialEx.STONE, ToolMaterialEx.IRON, ToolMaterialEx.GOLD, ToolMaterialEx.DIAMOND};
      weapons(mats, "dagger", ItemDagger::new);
      weapons(mats, "longsword", ItemLongsword::new);
      weapons(mats, "katana", ItemKatana::new);
      weapons(mats, "saber", ItemSaber::new);
      weapons(mats, "rapier", ItemRapier::new);
      weapons(mats, "greatsword", ItemGreatsword::new);
      reg(TAB_SW, "caestus", () -> new ItemCaestus("caestus", ToolMaterialEx.WOOD));
      reg(TAB_SW, "caestus_studded", () -> new ItemCaestus("caestus_studded", ToolMaterialEx.IRON));
      reg(TAB_SW, "club_wood", () -> new ItemClub("club_wood", ToolMaterialEx.WOOD, 131));
      reg(TAB_SW, "club_studded", () -> new ItemClub("club_studded", ToolMaterialEx.IRON, 250));
      weapons(mats, "hammer", ItemHammer::new);
      weapons(mats, "warhammer", ItemWarhammer::new);
      weapons(mats, "spear", ItemSpear::new);
      weapons(mats, "halberd", ItemHalberd::new);
      weapons(mats, "pike", ItemPike::new);
      weapons(mats, "lance", ItemLance::new);
      ToolMaterialEx[] bowMats = {ToolMaterialEx.WOOD, ToolMaterialEx.LEATHER, ToolMaterialEx.IRON, ToolMaterialEx.DIAMOND};
      weapons(bowMats, "longbow", ItemLongbow::new);
      weapons(bowMats, "crossbow", ItemCrossbow::new);
      weapons(mats, "throwing_knife", ItemThrowingKnife::new);
      weapons(mats, "throwing_axe", ItemThrowingAxe::new);
      weapons(mats, "javelin", ItemJavelin::new);
      weapons(mats, "boomerang", ItemBoomerang::new);
      weapons(mats, "battleaxe", ItemBattleaxe::new);
      weapons(mats, "mace", ItemMace::new);
      weapons(mats, "glaive", ItemGlaive::new);
      weapons(mats, "staff", ItemQuarterstaff::new);
   }

   public static final DeferredItem<Item> dynamite = reg(TAB_SW, "dynamite", () -> new ItemDynamite("dynamite"));
   public static final DeferredItem<ItemQuiverArrow> quiverArrowLight = reg(TAB_SW_ARROWS_BOLTS, "quiver_arrow", () -> new ItemQuiverArrow("quiver_arrow", 4));
   public static final DeferredItem<ItemQuiverArrow> quiverArrowModerate = reg(TAB_SW_ARROWS_BOLTS, "quiver_arrow_moderate", () -> new ItemQuiverArrow("quiver_arrow_moderate", 6));
   public static final DeferredItem<ItemQuiverArrow> quiverArrowHeavy = reg(TAB_SW_ARROWS_BOLTS, "quiver_arrow_heavy", () -> new ItemQuiverArrow("quiver_arrow_heavy", 9));
   public static final DeferredItem<ItemArrowSW> arrowWood = reg(TAB_SW_ARROWS_BOLTS, "arrow_wood", () -> new ItemArrowWood("arrow_wood"));
   public static final DeferredItem<ItemArrowSW> arrowIron = reg(TAB_SW_ARROWS_BOLTS, "arrow_iron", () -> new ItemArrowIron("arrow_iron"));
   public static final DeferredItem<ItemArrowSW> arrowDiamond = reg(TAB_SW_ARROWS_BOLTS, "arrow_diamond", () -> new ItemArrowDiamond("arrow_diamond"));
   public static final DeferredItem<ItemArrowSW> arrowExplosive = reg(TAB_SW_ARROWS_BOLTS, "arrow_explosive", () -> new ItemArrowExplosive("arrow_explosive"));
   public static final DeferredItem<ItemArrowSW> arrowTippedWood = reg(TAB_SW_ARROWS_BOLTS, "arrow_wood_tipped", () -> new ItemArrowTippedWood("arrow_wood_tipped", "arrow_wood"));
   public static final DeferredItem<ItemArrowSW> arrowTippedIron = reg(TAB_SW_ARROWS_BOLTS, "arrow_iron_tipped", () -> new ItemArrowTippedIron("arrow_iron_tipped", "arrow_iron"));
   public static final DeferredItem<ItemArrowSW> arrowTippedDiamond = reg(TAB_SW_ARROWS_BOLTS, "arrow_diamond_tipped", () -> new ItemArrowTippedDiamond("arrow_diamond_tipped", "arrow_diamond"));
   public static final DeferredItem<ItemQuiverBolt> quiverBoltLight = reg(TAB_SW_ARROWS_BOLTS, "quiver_bolt", () -> new ItemQuiverBolt("quiver_bolt", 4));
   public static final DeferredItem<ItemQuiverBolt> quiverBoltModerate = reg(TAB_SW_ARROWS_BOLTS, "quiver_bolt_moderate", () -> new ItemQuiverBolt("quiver_bolt_moderate", 6));
   public static final DeferredItem<ItemQuiverBolt> quiverBoltHeavy = reg(TAB_SW_ARROWS_BOLTS, "quiver_bolt_heavy", () -> new ItemQuiverBolt("quiver_bolt_heavy", 9));
   public static final DeferredItem<ItemBolt> bolt = reg(TAB_SW_ARROWS_BOLTS, "bolt",
      () -> new ItemBolt("bolt", ConfigHandler.boltBaseDamage, ConfigHandler.boltRangeMultiplier, ConfigHandler.boltArmorPiercingFactor));
   public static final DeferredItem<ItemBolt> boltDiamond = reg(TAB_SW_ARROWS_BOLTS, "bolt_diamond", () -> new ItemBoltDiamond("bolt_diamond"));
   public static final DeferredItem<ItemBolt> boltSpectral = reg(TAB_SW_ARROWS_BOLTS, "bolt_spectral",
      () -> new ItemBoltSpectral("bolt_spectral", ConfigHandler.boltBaseDamage, ConfigHandler.boltRangeMultiplier, ConfigHandler.boltArmorPiercingFactor));
   public static final DeferredItem<ItemBolt> boltTipped = reg(TAB_SW_ARROWS_BOLTS, "bolt_tipped",
      () -> new ItemBoltTipped("bolt_tipped", ConfigHandler.boltBaseDamage, ConfigHandler.boltRangeMultiplier, ConfigHandler.boltArmorPiercingFactor));
   public static final DeferredItem<ItemBolt> boltTippedDiamond = reg(TAB_SW_ARROWS_BOLTS, "bolt_diamond_tipped", () -> new ItemBoltDiamondTipped("bolt_diamond_tipped"));

   static {
      registerModdedMaterialWeapons();
   }

   private ItemRegistrySW() {
   }

   public static <T extends Item> DeferredItem<T> reg(List<DeferredItem<? extends Item>> tab, String name, Supplier<T> sup) {
      DeferredItem<T> item = ITEMS.register(name, sup);
      tab.add(item);
      BY_NAME.put(name, item);
      return item;
   }

   private static void weapons(ToolMaterialEx[] mats, String type, java.util.function.BiFunction<String, ToolMaterialEx, Item> ctor) {
      for (ToolMaterialEx m : mats) {
         // the wooden quarterstaff is plain "staff" in 1.12
         String name = type.equals("staff") && m == ToolMaterialEx.WOOD ? "staff" : type + "_" + m.getUnlocName();
         reg(TAB_SW, name, () -> ctor.apply(name, m));
      }
   }

   public static Item get(String name) {
      DeferredItem<? extends Item> d = BY_NAME.get(name);
      return d == null ? null : d.get();
   }

   public static void registerModdedMaterials() {
      materialCopper = new ToolMaterialEx("copper", "ingotCopper", "spartanweaponry", 16744512, 16760986, 1, ConfigHandler.durabilityMaterialCopper, 5.0F,
         ConfigHandler.damageMaterialCopper, 8);
      materialTin = new ToolMaterialEx("tin", "ingotTin", "spartanweaponry", 12500696, 13816575, 1, ConfigHandler.durabilityMaterialTin, 5.25F,
         ConfigHandler.damageMaterialTin, 6);
      materialBronze = new ToolMaterialEx("bronze", "ingotBronze", "spartanweaponry", ConfigHandler.materialPrimaryColourBronze, ConfigHandler.materialSecondaryColourBronze, 2,
         ConfigHandler.durabilityMaterialBronze, 5.75F, ConfigHandler.damageMaterialBronze, 12);
      materialSteel = new ToolMaterialEx("steel", "ingotSteel", "spartanweaponry", ConfigHandler.materialPrimaryColourSteel, ConfigHandler.materialSecondaryColourSteel, 2,
         ConfigHandler.durabilityMaterialSteel, 6.5F, ConfigHandler.damageMaterialSteel, 14);
      materialSilver = new ToolMaterialEx("silver", "ingotSilver", "spartanweaponry", ConfigHandler.materialPrimaryColourSilver, ConfigHandler.materialSecondaryColourSilver, 1,
         ConfigHandler.durabilityMaterialSilver, 5.0F, ConfigHandler.damageMaterialSilver, 16, WeaponProperties.EXTRA_DAMAGE_50P_UNDEAD);
      materialInvar = new ToolMaterialEx("invar", "ingotInvar", "spartanweaponry", 11450027, 14607328, 2, ConfigHandler.durabilityMaterialInvar, 6.0F,
         ConfigHandler.damageMaterialInvar, 12);
      materialPlatinum = new ToolMaterialEx("platinum", "ingotPlatinum", "spartanweaponry", 6937328, 11200511, 3, ConfigHandler.durabilityMaterialPlatinum, 4.0F,
         ConfigHandler.damageMaterialPlatinum, 18);
      materialElectrum = new ToolMaterialEx("electrum", "ingotElectrum", "spartanweaponry", 14007119, 16777109, 1, ConfigHandler.durabilityMaterialElectrum, 3.5F,
         ConfigHandler.damageMaterialElectrum, 8);
      materialNickel = new ToolMaterialEx("nickel", "ingotNickel", "spartanweaponry", 14405525, 16250827, 1, ConfigHandler.durabilityMaterialNickel, 4.5F,
         ConfigHandler.damageMaterialNickel, 6);
      materialLead = new ToolMaterialEx("lead", "ingotLead", "spartanweaponry", 5726589, 9150162, 1, ConfigHandler.durabilityMaterialLead, 4.0F,
         ConfigHandler.damageMaterialLead, 12);
      customMaterials.addAll(List.of(materialCopper, materialTin, materialBronze, materialSteel, materialSilver, materialInvar, materialPlatinum, materialElectrum,
         materialNickel, materialLead));
   }

   private static void modded(ToolMaterialEx m, String type, Function<String, Item> ctor) {
      String name = type + "_" + m.getUnlocName();
      DeferredItem<Item> item = reg(TAB_SW_MOD, name, () -> ctor.apply(name));
      MODDED.put(item, m);
   }

   protected static void registerModdedMaterialWeapons() {
      for (ToolMaterialEx m : customMaterials) {
         String mod = "spartanweaponry";
         modded(m, "dagger", n -> new ItemDagger(n, mod, m));
         modded(m, "longsword", n -> new ItemLongsword(n, mod, m));
         modded(m, "katana", n -> new ItemKatana(n, mod, m));
         modded(m, "saber", n -> new ItemSaber(n, mod, m));
         modded(m, "rapier", n -> new ItemRapier(n, mod, m));
         modded(m, "greatsword", n -> new ItemGreatsword(n, mod, m));
         modded(m, "hammer", n -> new ItemHammer(n, mod, m));
         modded(m, "warhammer", n -> new ItemWarhammer(n, mod, m));
         modded(m, "spear", n -> new ItemSpear(n, mod, m));
         modded(m, "halberd", n -> new ItemHalberd(n, mod, m));
         modded(m, "pike", n -> new ItemPike(n, mod, m));
         modded(m, "lance", n -> new ItemLance(n, mod, m));
         modded(m, "longbow", n -> new ItemLongbow(n, mod, m));
         modded(m, "crossbow", n -> new ItemCrossbow(n, mod, m));
         modded(m, "throwing_knife", n -> new ItemThrowingKnife(n, mod, m));
         modded(m, "throwing_axe", n -> new ItemThrowingAxe(n, mod, m));
         modded(m, "javelin", n -> new ItemJavelin(n, mod, m));
         modded(m, "boomerang", n -> new ItemBoomerang(n, mod, m));
         modded(m, "battleaxe", n -> new ItemBattleaxe(n, mod, m));
         modded(m, "mace", n -> new ItemMace(n, mod, m));
         modded(m, "glaive", n -> new ItemGlaive(n, mod, m));
         modded(m, "staff", n -> new ItemQuarterstaff(n, mod, m));
      }
   }
}
