package com.elenai.elenaidodge.init;

import com.elenai.elenaidodge.ElenaiDodge;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 1.12 ItemInit: Gold/Iron Feathery Ingot (crafting ingredients of the potions) */
public class ItemInit {
   public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ElenaiDodge.MODID);
   public static final DeferredItem<Item> GOLDEN_FEATHER = ITEMS.registerSimpleItem("golden_feather");
   public static final DeferredItem<Item> IRON_FEATHER = ITEMS.registerSimpleItem("iron_feather");

   /** 1.12 ItemBase put them in CreativeTabs.MATERIALS */
   public static void creativeTab(BuildCreativeModeTabContentsEvent event) {
      if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
         event.accept(GOLDEN_FEATHER.get());
         event.accept(IRON_FEATHER.get());
      }
   }
}
