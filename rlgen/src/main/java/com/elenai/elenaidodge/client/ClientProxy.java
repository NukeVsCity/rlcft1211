package com.elenai.elenaidodge.client;

import com.elenai.elenaidodge.ElenaiDodge;
import com.elenai.elenaidodge.network.PacketHandler;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

/** 1.12 ClientProxy + Keybinds (dodge: Left Alt, key code 56 in 1.12, category movement) */
public class ClientProxy {
   public static final KeyMapping DODGE = new KeyMapping("key.elenaidodge.dodge", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT,
      "key.categories.movement");

   public static void init(IEventBus modBus) {
      PacketHandler.clientHandlers = new ClientHandlers();
      modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(DODGE));
      modBus.addListener((RegisterGuiLayersEvent e) -> e.registerAboveAll(ResourceLocation.fromNamespaceAndPath(ElenaiDodge.MODID, "dodge_hud"),
         new DodgeGui()));
      NeoForge.EVENT_BUS.register(new InputEventListener());
      NeoForge.EVENT_BUS.register(new WallJumpInputEventListener());
      NeoForge.EVENT_BUS.register(new ClientTickEventListener());
      NeoForge.EVENT_BUS.register(new ArmorTickEventListener());
   }
}
