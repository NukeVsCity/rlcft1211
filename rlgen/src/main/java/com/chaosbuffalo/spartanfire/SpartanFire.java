package com.chaosbuffalo.spartanfire;

import com.chaosbuffalo.spartanfire.init.ItemRegistrySFire;
import com.chaosbuffalo.spartanfire.recipes.ThrowingUpgradeRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

/**
 * Spartan Fire (spartanfire_rlcraft 1.1.0): Spartan Weaponry weapons of Ice and Fire's dragonbone (plain, flamed, iced) and myrmex chitin
 * (desert, jungle, with stinger), witherbone handle and pole, the dragon blood / stinger throwing weapon upgrades. Items in the Ice and
 * Fire creative tab.
 */
@Mod(SpartanFire.MODID)
public final class SpartanFire {
   public static final String MODID = "spartanfire";
   private static final ResourceKey<CreativeModeTab> IAF_TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath("iceandfire", "iceandfire"));

   public SpartanFire(IEventBus modBus) {
      ItemRegistrySFire.ITEMS.register(modBus);
      ThrowingUpgradeRecipe.SERIALIZERS.register(modBus);
      modBus.addListener(SpartanFire::tabs);
   }

   private static void tabs(BuildCreativeModeTabContentsEvent ev) {
      if (ev.getTabKey() == IAF_TAB) {
         ItemRegistrySFire.ALL.forEach(d -> {
            if (d.get() instanceof com.oblivioussp.spartanweaponry.item.ItemThrowingWeapon tw) {
               ev.accept(tw.creativeStack());
            } else {
               ev.accept(d.get());
            }
         });
      }
   }
}
