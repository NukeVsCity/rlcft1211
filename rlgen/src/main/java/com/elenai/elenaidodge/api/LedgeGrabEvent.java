package com.elenai.elenaidodge.api;

import javax.annotation.Nullable;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

/** 1.12 LedgeGrabEvent */
public class LedgeGrabEvent extends Event {
   protected final Player player;
   protected double force;
   protected int cooldown;
   @Nullable
   protected Direction direction;

   public LedgeGrabEvent(double force, Player player, int cooldown, @Nullable Direction direction) {
      this.force = force;
      this.player = player;
      this.cooldown = cooldown;
      this.direction = direction;
   }

   public enum Direction {
      NORTH,
      EAST,
      SOUTH,
      WEST
   }

   public static class ServerLedgeGrabEvent extends LedgeGrabEvent implements ICancellableEvent {
      public ServerLedgeGrabEvent(double force, Player player, int cooldown, @Nullable Direction direction) {
         super(force, player, cooldown, direction);
      }

      public double getForce() {
         return this.force;
      }

      public void setForce(double force) {
         this.force = force;
      }

      public Player getPlayer() {
         return this.player;
      }

      public int getCooldown() {
         return this.cooldown;
      }

      public void setCooldown(int cooldown) {
         this.cooldown = cooldown;
      }

      @Nullable
      public Direction getDirection() {
         return this.direction;
      }

      public void setDirection(Direction direction) {
         this.direction = direction;
      }
   }
}
