package net.silentchaos512.scalinghealth.init;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.scalinghealth.ScalingHealth;
import net.silentchaos512.scalinghealth.item.ItemDifficultyChanger;
import net.silentchaos512.scalinghealth.item.ItemHealing;
import net.silentchaos512.scalinghealth.item.ItemHeartContainer;

/** 1.12 ModItems (+ the crystal ore's ItemBlock) */
public class ModItems {
   public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ScalingHealth.MOD_ID_LOWER);
   public static final DeferredItem<ItemHeartContainer> heart = ITEMS.register("heartcontainer", ItemHeartContainer::new);
   public static final DeferredItem<Item> crystalShard = ITEMS.register("crystalshard", () -> new Item(new Item.Properties()));
   public static final DeferredItem<Item> heartDust = ITEMS.register("heartdust", () -> new Item(new Item.Properties()));
   public static final DeferredItem<ItemHealing> healingItem = ITEMS.register("healingitem", ItemHealing::new);
   public static final DeferredItem<ItemDifficultyChanger> difficultyChanger = ITEMS.register("difficultychanger", ItemDifficultyChanger::new);
   public static final DeferredItem<BlockItem> crystalOre = ITEMS.register("crystalore", () -> new BlockItem(ModBlocks.crystalOre.get(), new Item.Properties()));
}
