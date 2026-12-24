package net.silentchaos512.scalinghealth.utils;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.Player;

/** 1.12 PlayerMatchList (player names, case insensitive). */
public class PlayerMatchList {
   private final List<String> list = new ArrayList<>();

   public void add(String name) {
      this.list.add(name);
   }

   public void clear() {
      this.list.clear();
   }

   public boolean contains(Player player) {
      if (player == null) {
         return false;
      }
      for (String name : this.list) {
         if (name.equalsIgnoreCase(player.getName().getString())) {
            return true;
         }
      }
      return false;
   }
}
