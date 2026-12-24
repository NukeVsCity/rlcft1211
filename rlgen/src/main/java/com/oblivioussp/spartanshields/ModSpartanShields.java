package com.oblivioussp.spartanshields;

import com.oblivioussp.spartanshields.event.EventHandlerCommon;
import com.oblivioussp.spartanshields.init.ItemRegistrySS;
import com.oblivioussp.spartanshields.network.PacketShieldBash;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Spartan Shields 1.5.5 as in RLCraft 2.9.3 (spartanshields.cfg): basic and tower shields of the vanilla materials, obsidian and the
 * common modded metals, shield bash, Spikes, banners on tower shields. The shields of mods RLCraft does not have (Thermal, Botania,
 * Abyssalcraft, Thaumcraft, Better With Mods, the powered ones) are not ported.
 */
@Mod(ModSpartanShields.ID)
public final class ModSpartanShields {
   public static final String ID = "spartanshields";
   public static CommonProxy proxy = new CommonProxy();
   public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_SS = TABS.register("basic", () -> CreativeModeTab.builder()
      .title(Component.translatable("itemGroup.spartanshields:tabBasic.name"))
      .icon(() -> new ItemStack(ItemRegistrySS.get("shield_basic_iron")))
      .displayItems((params, out) -> ItemRegistrySS.ALL.forEach(d -> out.accept(d.get()))).build());

   public ModSpartanShields(IEventBus modBus) {
      if (FMLEnvironment.dist.isClient()) {
         proxy = new com.oblivioussp.spartanshields.client.ClientProxy();
         com.oblivioussp.spartanshields.client.ClientProxy.init(modBus);
      }
      ItemRegistrySS.ITEMS.register(modBus);
      TABS.register(modBus);
      com.oblivioussp.spartanshields.item.crafting.RecipeShieldBanners.SERIALIZERS.register(modBus);
      modBus.addListener(PacketShieldBash::register);
      NeoForge.EVENT_BUS.register(EventHandlerCommon.class);
   }

   public static class CommonProxy {
      public String attackKeyName() {
         return "Left-Click";
      }
   }
}
