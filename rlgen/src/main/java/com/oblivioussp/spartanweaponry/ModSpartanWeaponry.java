package com.oblivioussp.spartanweaponry;

import com.oblivioussp.spartanweaponry.event.EventHandlerCommon;
import com.oblivioussp.spartanweaponry.init.EntityRegistrySW;
import com.oblivioussp.spartanweaponry.init.ItemRegistrySW;
import com.oblivioussp.spartanweaponry.init.SoundRegistry;
import com.oblivioussp.spartanweaponry.item.ItemThrowingWeapon;
import com.oblivioussp.spartanweaponry.item.ItemSwordBase;
import com.oblivioussp.spartanweaponry.network.NetworkHandler;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Spartan Weaponry 1.5.3 as in RLCraft 2.9.3, ported from the 1.12 code with RLCraft's spartanweaponry.cfg. RLCombat (mod id
 * bettercombatmod) takes over the melee attack like in 1.12 when it is installed.
 */
@Mod(ModSpartanWeaponry.ID)
public final class ModSpartanWeaponry {
   public static final String ID = "spartanweaponry";
   public static final Logger LOG = LogManager.getLogger("spartanweaponry");
   public static boolean isRLCombatLoaded = false;
   public static CommonProxy proxy = new CommonProxy();

   public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_SW = tab("basic", "spartanweaponry:tabBasic.name", "longsword_diamond", ItemRegistrySW.TAB_SW);
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_SW_MOD = tab("modded", "spartanweaponry:tabModded.name", "greatsword_copper", ItemRegistrySW.TAB_SW_MOD);
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_SW_ARROWS_BOLTS = tab("arrows_bolts", "spartanweaponry:tabArrowsAndBolts.name", "arrow_diamond",
      ItemRegistrySW.TAB_SW_ARROWS_BOLTS);

   public ModSpartanWeaponry(IEventBus modBus) {
      isRLCombatLoaded = ModList.get().isLoaded("bettercombatmod");
      if (FMLEnvironment.dist.isClient()) {
         proxy = new com.oblivioussp.spartanweaponry.client.ClientProxy();
         com.oblivioussp.spartanweaponry.client.ClientProxy.init(modBus);
      }
      ItemRegistrySW.ITEMS.register(modBus);
      ItemRegistrySW.MENUS.register(modBus);
      EntityRegistrySW.ENTITIES.register(modBus);
      SoundRegistry.SOUNDS.register(modBus);
      com.oblivioussp.spartanweaponry.init.RecipeRegistry.SERIALIZERS.register(modBus);
      TABS.register(modBus);
      modBus.addListener(NetworkHandler::register);
      NeoForge.EVENT_BUS.register(EventHandlerCommon.class);
      NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.RegisterCommandsEvent e) -> com.oblivioussp.spartanweaponry.util.TestCommands.register(e.getDispatcher()));
      LOG.info("Starting up Spartan Weaponry!");
   }

   private static DeferredHolder<CreativeModeTab, CreativeModeTab> tab(String id, String title, String icon, List<DeferredItem<? extends Item>> items) {
      return TABS.register(id, () -> CreativeModeTab.builder().title(Component.translatable("itemGroup." + title))
         .icon(() -> new ItemStack(ItemRegistrySW.get(icon)))
         .displayItems((params, out) -> {
            for (DeferredItem<? extends Item> d : items) {
               Item item = d.get();
               if (item instanceof ItemThrowingWeapon tw) {
                  out.accept(tw.creativeStack());
               } else if (item instanceof ItemSwordBase sw) {
                  ItemStack s = new ItemStack(sw);
                  sw.onCreate(s);
                  out.accept(s);
               } else if (item instanceof com.oblivioussp.spartanweaponry.item.ItemArrowTipped || item instanceof com.oblivioussp.spartanweaponry.item.ItemBoltTipped) {
                  // getSubItems: one stack per potion with effects
                  params.holders().lookup(Registries.POTION).ifPresent(potions -> potions.listElements().forEach(p -> {
                     if (!p.value().getEffects().isEmpty()) {
                        out.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(item, p));
                     }
                  }));
               } else {
                  out.accept(item);
               }
            }
         }).build());
   }

   /** side hooks (1.12 proxies) */
   public static class CommonProxy {
      public boolean isShiftKeyDown() {
         return false;
      }
   }
}
