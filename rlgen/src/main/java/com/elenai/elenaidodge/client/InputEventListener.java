package com.elenai.elenaidodge.client;

import com.elenai.elenaidodge.ModConfig;
import com.elenai.elenaidodge.api.DodgeEvent;
import com.elenai.elenaidodge.network.Messages;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.HashMap;
import java.util.Map.Entry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

/** 1.12 InputEventListener (client tick START) + CoreDodgeEventListener */
public class InputEventListener {
   public static boolean needsInit = true;
   public static HashMap<KeyMapping, Long> keyTimesLastPressed = new HashMap<>();
   public static HashMap<KeyMapping, Boolean> keyLastState = new HashMap<>();
   public static HashMap<KeyMapping, String> lookupKeyToDirection = new HashMap<>();

   public InputEventListener() {
      NeoForge.EVENT_BUS.addListener((DodgeEvent.RequestDodgeEvent e) -> onClientDodge(e));
   }

   private static void post(DodgeEvent.Direction d) {
      NeoForge.EVENT_BUS.post(new DodgeEvent.RequestDodgeEvent(d, Minecraft.getInstance().player, ClientStorage.cooldown));
   }

   @SubscribeEvent
   public void onKeyInput(ClientTickEvent.Pre event) {
      Player player = Minecraft.getInstance().player;
      if (player == null) {
         return;
      }
      if (ClientStorage.cooldown <= 0 && Minecraft.getInstance().screen == null) {
         if (ModConfig.client.controls.doubleTap) {
            if (needsInit) {
               needsInit = false;
               tickInit();
            }
            tickDodging();
            if (ClientProxy.DODGE.isDown() && !ModConfig.client.controls.doubleTapForwards) {
               post(DodgeEvent.Direction.FORWARD);
            }
         } else if (ClientProxy.DODGE.isDown()) {
            if (player.xxa > 0.0F) {
               post(DodgeEvent.Direction.LEFT);
            } else if (player.xxa < 0.0F) {
               post(DodgeEvent.Direction.RIGHT);
            } else if (player.zza > 0.0F) {
               post(DodgeEvent.Direction.FORWARD);
            } else if (player.zza < 0.0F) {
               post(DodgeEvent.Direction.BACK);
            }
         }
      }
   }

   /** CoreDodgeEventListener.onClientDodge */
   public static void onClientDodge(DodgeEvent.RequestDodgeEvent event) {
      PacketDistributor.sendToServer(new Messages.SDodge(event.getDirection().toString(), ClientStorage.dodges));
      ClientStorage.cooldown = 8;
   }

   public static void tickInit() {
      Minecraft mc = Minecraft.getInstance();
      lookupKeyToDirection.put(mc.options.keyUp, "forward");
      lookupKeyToDirection.put(mc.options.keyDown, "back");
      lookupKeyToDirection.put(mc.options.keyLeft, "left");
      lookupKeyToDirection.put(mc.options.keyRight, "right");
      for (KeyMapping k : lookupKeyToDirection.keySet()) {
         keyLastState.put(k, false);
      }
   }

   public static void tickDodging() {
      lookupKeyToDirection.forEach(InputEventListener::processDodgeKey);
   }

   /** 1.12 Keyboard.isKeyDown(key code) for keyboard-bound keys only */
   static boolean physicallyDown(KeyMapping key) {
      InputConstants.Key k = key.getKey();
      return k.getType() == InputConstants.Type.KEYSYM && InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), k.getValue());
   }

   public static void processDodgeKey(KeyMapping key, String direction) {
      long curTime = System.currentTimeMillis();
      long lastTime = getLastKeyTime(key);
      if (key.getKey().getType() == InputConstants.Type.KEYSYM && key.getKey().getValue() > 0) {
         boolean down = physicallyDown(key);
         if (down && !keyLastState.get(key)) {
            if (lastTime == -1L) {
               setLastKeyTime(key, curTime);
            } else if (lastTime + (long)ModConfig.client.controls.doubleTapTicks <= curTime) {
               setLastKeyTime(key, curTime);
            } else {
               if (!direction.toUpperCase().equals("FORWARD") || ModConfig.client.controls.doubleTapForwards) {
                  post(DodgeEvent.Direction.valueOf(direction.toUpperCase()));
               }
               setLastKeyTime(key, -1L);
            }
         }
         if (!down && keyLastState.get(key)) {
            for (Entry<KeyMapping, Long> entry : keyTimesLastPressed.entrySet()) {
               if (entry.getKey() != key) {
                  entry.setValue(-1L);
               }
            }
         }
         keyLastState.put(key, down);
      }
   }

   public static long getLastKeyTime(KeyMapping keybind) {
      return keyTimesLastPressed.computeIfAbsent(keybind, k -> -1L);
   }

   public static void setLastKeyTime(KeyMapping keybind, long time) {
      keyTimesLastPressed.put(keybind, time);
   }
}
