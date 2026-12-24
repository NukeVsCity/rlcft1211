package com.chaosbuffalo.spartanfire.init;

import com.chaosbuffalo.spartanfire.integrations.FireSwordWeaponProperty;
import com.chaosbuffalo.spartanfire.integrations.IceSwordWeaponProperty;
import com.chaosbuffalo.spartanfire.integrations.MyrmexPoisonSwordProperty;
import com.chaosbuffalo.spartanfire.integrations.MyrmexSwordProperty;
import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponProperty;
import com.oblivioussp.spartanweaponry.item.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 1.12 ItemRegistrySFire: for each material (Utils.spartanMatFromToolMat of Ice and Fire's 1.12 tool materials: Dragonbone 4/1660/10/4/22,
 * FireDragonbone and IceDragonbone 4/2000/10/5.5/22, MyrmexChitin 3/600/6/-1/8) every weapon type through SpartanWeaponryAPI (weapon
 * properties added to the item), bows and crossbows without a callback.
 */
public final class ItemRegistrySFire {
   public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("spartanfire");
   public static final List<DeferredItem<? extends Item>> ALL = new ArrayList<>();
   public static final Map<String, DeferredItem<? extends Item>> BY_NAME = new LinkedHashMap<>();

   record Mat(ToolMaterialEx material, WeaponProperty[] properties) {
   }

   private static Mat mat(String name, int harvest, int uses, float eff, float dmg, int ench, String ore, WeaponProperty... props) {
      return new Mat(new ToolMaterialEx(name, ore, "spartanfire", 9867904, 14999238, harvest, uses, eff, dmg, ench), props);
   }

   public static final DeferredItem<Item> witherboneHandle = reg("witherbone_handle", () -> new ItemSW("witherbone_handle") {
      @Override
      public String getDescriptionId() {
         return "item.witherbone_handle.name";
      }
   });
   public static final DeferredItem<Item> witherbonePole = reg("witherbone_pole", () -> new ItemSW("witherbone_pole") {
      @Override
      public String getDescriptionId() {
         return "item.witherbone_pole.name";
      }
   });

   static {
      List<Mat> mats = List.of(
         mat("dragonbone", 4, 1660, 10.0F, 4.0F, 22, "ingotDragonbone"),
         mat("fire_dragonbone", 4, 2000, 10.0F, 5.5F, 22, "ingotDragonbone", new FireSwordWeaponProperty("fire_dragonbone", "spartanfire")),
         mat("ice_dragonbone", 4, 2000, 10.0F, 5.5F, 22, "ingotDragonbone", new IceSwordWeaponProperty("ice_dragonbone", "spartanfire")),
         mat("jungle", 3, 600, 6.0F, -1.0F, 8, "ingotJungleChitin", new MyrmexSwordProperty("jungle", "spartanfire")),
         mat("desert", 3, 600, 6.0F, -1.0F, 8, "ingotDesertChitin", new MyrmexSwordProperty("desert", "spartanfire")),
         mat("jungle_venom", 3, 600, 6.0F, -1.0F, 8, "ingotJungleChitin", new MyrmexSwordProperty("jungle", "spartanfire"),
            new MyrmexPoisonSwordProperty("jungle_venom", "spartanfire")),
         mat("desert_venom", 3, 600, 6.0F, -1.0F, 8, "ingotDesertChitin", new MyrmexSwordProperty("desert", "spartanfire"),
            new MyrmexPoisonSwordProperty("desert_venom", "spartanfire")));
      String m = "spartanfire";
      for (Mat mat : mats) {
         ToolMaterialEx t = mat.material();
         WeaponProperty[] p = mat.properties();
         sword(t, "katana", n -> new ItemKatana(n, m, t), p);
         sword(t, "greatsword", n -> new ItemGreatsword(n, m, t), p);
         sword(t, "longsword", n -> new ItemLongsword(n, m, t), p);
         sword(t, "saber", n -> new ItemSaber(n, m, t), p);
         sword(t, "rapier", n -> new ItemRapier(n, m, t), p);
         sword(t, "dagger", n -> new ItemDagger(n, m, t), p);
         sword(t, "spear", n -> new ItemSpear(n, m, t), p);
         sword(t, "pike", n -> new ItemPike(n, m, t), p);
         sword(t, "lance", n -> new ItemLance(n, m, t), p);
         sword(t, "halberd", n -> new ItemHalberd(n, m, t), p);
         sword(t, "warhammer", n -> new ItemWarhammer(n, m, t), p);
         sword(t, "hammer", n -> new ItemHammer(n, m, t), p);
         thrown(t, "throwing_axe", n -> new ItemThrowingAxe(n, m, t), p);
         thrown(t, "throwing_knife", n -> new ItemThrowingKnife(n, m, t), p);
         reg("longbow_" + t.getUnlocName(), () -> new ItemLongbow("longbow_" + t.getUnlocName(), m, t, null));
         reg("crossbow_" + t.getUnlocName(), () -> new ItemCrossbow("crossbow_" + t.getUnlocName(), m, t, null));
         thrown(t, "javelin", n -> new ItemJavelin(n, m, t), p);
         sword(t, "battleaxe", n -> new ItemBattleaxe(n, m, t), p);
         thrown(t, "boomerang", n -> new ItemBoomerang(n, m, t), p);
         sword(t, "mace", n -> new ItemMace(n, m, t), p);
         sword(t, "staff", n -> new ItemQuarterstaff(n, m, t), p);
         sword(t, "glaive", n -> new ItemGlaive(n, m, t), p);
      }
   }

   private ItemRegistrySFire() {
   }

   private static <T extends Item> DeferredItem<T> reg(String name, Supplier<T> sup) {
      DeferredItem<T> d = ITEMS.register(name, sup);
      ALL.add(d);
      BY_NAME.put(name, d);
      return d;
   }

   private static void sword(ToolMaterialEx t, String type, Function<String, ItemSwordBase> ctor, WeaponProperty[] props) {
      String name = type + "_" + t.getUnlocName();
      reg(name, () -> {
         ItemSwordBase item = ctor.apply(name);
         for (WeaponProperty prop : props) {
            item.addWeaponProperty(prop);
         }
         return item;
      });
   }

   private static void thrown(ToolMaterialEx t, String type, Function<String, ItemThrowingWeapon> ctor, WeaponProperty[] props) {
      String name = type + "_" + t.getUnlocName();
      reg(name, () -> {
         ItemThrowingWeapon item = ctor.apply(name);
         for (WeaponProperty prop : props) {
            item.addWeaponProperty(prop);
         }
         return item;
      });
   }

   public static Item get(String name) {
      DeferredItem<? extends Item> d = BY_NAME.get(name);
      return d == null ? null : d.get();
   }
}
