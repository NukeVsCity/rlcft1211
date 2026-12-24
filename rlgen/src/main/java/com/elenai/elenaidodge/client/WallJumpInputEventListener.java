package com.elenai.elenaidodge.client;

import com.elenai.elenaidodge.network.Messages;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.HashMap;
import java.util.Map.Entry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 1.12 WallJumpInputEventListener + CoreWallJumpEventListener: a jump key press in the air (the first press after joining only stores
 * its time, presses less than 70 ms apart reset it) asks the server for a wall jump, which falls back to a ledge grab.
 */
public class WallJumpInputEventListener {
   public static boolean needsInit = true;
   public static HashMap<KeyMapping, Long> keyTimesLastPressed = new HashMap<>();
   public static HashMap<KeyMapping, Boolean> keyLastState = new HashMap<>();
   public static HashMap<KeyMapping, String> lookupKeyToDirection = new HashMap<>();

   @SubscribeEvent
   public void onKeyInput(ClientTickEvent.Pre event) {
      if (Minecraft.getInstance().player != null && Minecraft.getInstance().screen == null) {
         if (needsInit) {
            needsInit = false;
            lookupKeyToDirection.put(Minecraft.getInstance().options.keyJump, "jump");
            keyLastState.put(Minecraft.getInstance().options.keyJump, false);
         }
         lookupKeyToDirection.forEach(WallJumpInputEventListener::processKey);
      }
   }

   public static void processKey(KeyMapping key, String direction) {
      long curTime = System.currentTimeMillis();
      long lastTime = keyTimesLastPressed.computeIfAbsent(key, k -> -1L);
      if (key.getKey().getType() == InputConstants.Type.KEYSYM && key.getKey().getValue() > 0) {
         boolean down = InputEventListener.physicallyDown(key);
         if (down && !keyLastState.get(key)) {
            if (lastTime == -1L) {
               keyTimesLastPressed.put(key, curTime);
            } else if (lastTime + 70L > curTime) {
               keyTimesLastPressed.put(key, -1L);
            } else {
               if (!Minecraft.getInstance().player.onGround()) {
                  onClientWallJump();
               }
               keyTimesLastPressed.put(key, curTime);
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

   /** CoreWallJumpEventListener.onClientWallJump */
   private static void onClientWallJump() {
      Player p = Minecraft.getInstance().player;
      if (!p.getAbilities().flying && !p.isInLava() && !p.isInWater()) {
         PacketDistributor.sendToServer(new Messages.SWallJump());
      }
   }
}
