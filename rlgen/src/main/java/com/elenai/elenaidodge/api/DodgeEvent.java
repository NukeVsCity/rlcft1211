package com.elenai.elenaidodge.api;

import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

/** 1.12 DodgeEvent (the 1.12 Side field is kept as a client flag) */
public class DodgeEvent extends Event {
   protected final boolean client;
   protected Direction direction;
   protected final Player player;
   protected double force;
   protected int cooldown;

   public DodgeEvent(boolean client, Direction direction, double force, Player player, int cooldown) {
      this.client = client;
      this.direction = direction;
      this.force = force;
      this.player = player;
      this.cooldown = cooldown;
   }

   public Direction getDirection() {
      return this.direction;
   }

   public void setDirection(Direction direction) {
      this.direction = direction;
   }

   public enum Direction {
      FORWARD,
      BACK,
      LEFT,
      RIGHT
   }

   /** posted on the client; the 1.12 constructor reads Minecraft.player and ClientStorage.cooldown, passed in here */
   public static class RequestDodgeEvent extends DodgeEvent {
      public RequestDodgeEvent(Direction direction, Player player, int cooldown) {
         super(false, direction, 0.0, player, cooldown);
      }
   }

   public static class ServerDodgeEvent extends DodgeEvent implements ICancellableEvent {
      public ServerDodgeEvent(Direction direction, double force, Player player, int cooldown) {
         super(true, direction, force, player, cooldown);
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
   }
}
