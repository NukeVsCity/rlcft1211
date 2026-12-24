package com.elenai.elenaidodge.util;

import com.elenai.elenaidodge.ElenaiDodge;
import com.elenai.elenaidodge.ModConfig;
import com.elenai.elenaidodge.api.DodgeEvent;
import com.elenai.elenaidodge.api.LedgeGrabEvent;
import com.elenai.elenaidodge.api.WallJumpEvent;
import com.elenai.elenaidodge.effects.ServerDodgeEffects;
import com.elenai.elenaidodge.effects.ServerLedgeGrabEffects;
import com.elenai.elenaidodge.effects.ServerWallJumpEffects;
import com.elenai.elenaidodge.network.Messages;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/** 1.12 Utils (Reskillable / Game Stages checks are "not installed": unlocked, no stage) */
public class Utils {
   public static void setPlayerVelocity(double x, double y, double z, Player player, boolean useExistingVelocity) {
      PacketDistributor.sendToPlayer((ServerPlayer)player, new Messages.CVelocity(x, y, z, useExistingVelocity));
   }

   private static double c() {
      return Mth.cos(0.017453294F);
   }

   public static void handleDodge(DodgeEvent.Direction direction, DodgeEvent.ServerDodgeEvent event, ServerPlayer player) {
      double f = event.getForce();
      float yaw = player.getYRot() / 180.0F * (float)Math.PI;
      double motionX;
      double motionZ;
      switch (direction) {
         case LEFT:
            motionX = (double)Mth.cos(yaw) * c() * f;
            motionZ = -((double)(-Mth.sin(yaw)) * c() * f);
            break;
         case RIGHT:
            motionX = -((double)Mth.cos(yaw) * c() * f);
            motionZ = (double)(-Mth.sin(yaw)) * c() * f;
            break;
         case FORWARD:
            motionX = (double)(-Mth.sin(yaw)) * c() * f;
            motionZ = (double)Mth.cos(yaw) * c() * f;
            break;
         case BACK:
            motionX = -((double)(-Mth.sin(yaw)) * c() * f);
            motionZ = -((double)Mth.cos(yaw) * c() * f);
            break;
         default:
            motionX = 0.0;
            motionZ = 0.0;
            ElenaiDodge.LOG.error("DodgeEvent Posted and Received but no direction given!");
      }
      setPlayerVelocity(motionX, ModConfig.common.balance.verticality, motionZ, player, ModConfig.common.balance.useExistingVelocity);
      ServerDodgeEffects.run(player);
      PacketDistributor.sendToPlayer(player, new Messages.CDodgeEffects());
   }

   public static double calculateForce(Player player) {
      return ModConfig.common.balance.force;
   }

   public static void initPlayer(ServerPlayer player) {
      PacketDistributor.sendToPlayer(player, new Messages.CInitPlayer());
   }

   public static void updateClientConfig(ServerPlayer player) {
      PacketDistributor.sendToPlayer(player, new Messages.CUpdateConfig(
         ModConfig.common.weights.enable ? getWeightTier(player).getCooldown() : ModConfig.common.balance.regenSpeed,
         arrayToString(ModConfig.common.weights.weights), ModConfig.common.weights.enable));
   }

   public static String arrayToString(String[] string) {
      if (string.length <= 0) {
         return "";
      }
      StringBuilder stringBuilder = new StringBuilder();
      for (String n : string) {
         stringBuilder.append(n.replace("'", "\\'")).append(",");
      }
      stringBuilder.deleteCharAt(stringBuilder.length() - 1);
      return stringBuilder.toString();
   }

   public static WeightTier getWeightTier(Player player) {
      List<String> tiers = new ArrayList<>();
      Collections.addAll(tiers, ModConfig.common.weights.tiers);
      Collections.reverse(tiers);
      for (String tier : tiers) {
         String[] tierValue = tier.split("[:\\|]");
         if (ElenaiDodge.caps(player).weight >= Double.valueOf(tierValue[0])) {
            return new WeightTier(Double.valueOf(tierValue[0]), Integer.valueOf(tierValue[1]), Double.valueOf(tierValue[2]));
         }
      }
      return new WeightTier(0.0, ModConfig.common.balance.regenSpeed, ModConfig.common.balance.force);
   }

   public static void handleWallJump(WallJumpEvent.ServerWallJumpEvent event, ServerPlayer player) {
      double f = event.getForce();
      WallJumpEvent.Direction dir = event.getDirection();
      float yaw = player.getYRot() / 180.0F * (float)Math.PI;
      double motionX = (double)(-Mth.sin(yaw)) * c() * f;
      double motionZ = (double)Mth.cos(yaw) * c() * f;
      switch (dir) {
         case NORTH:
            motionZ -= ModConfig.common.wallJump.outwardsForce;
            break;
         case EAST:
            motionX += ModConfig.common.wallJump.outwardsForce;
            break;
         case SOUTH:
            motionZ += ModConfig.common.wallJump.outwardsForce;
            break;
         case WEST:
            motionX -= ModConfig.common.wallJump.outwardsForce;
      }
      setPlayerVelocity(motionX, ModConfig.common.wallJump.verticality, motionZ, player, ModConfig.common.wallJump.useExistingVelocity);
      ServerWallJumpEffects.run(player);
   }

   public static void handleLedgeGrab(LedgeGrabEvent.ServerLedgeGrabEvent event, ServerPlayer player) {
      double f = event.getForce();
      float yaw = player.getYRot() / 180.0F * (float)Math.PI;
      double motionX = (double)(-Mth.sin(yaw)) * c() * f;
      double motionZ = (double)Mth.cos(yaw) * c() * f;
      setPlayerVelocity(motionX, ModConfig.common.ledgeGrab.upwardsForce, motionZ, player, ModConfig.common.ledgeGrab.useExistingVelocity);
      ServerLedgeGrabEffects.run(player);
   }

   public static Vec3 getVectorForHorizontalRotation(float yaw) {
      float f = Mth.cos(-yaw * (float)(Math.PI / 180.0) - (float)Math.PI);
      float f1 = Mth.sin(-yaw * (float)(Math.PI / 180.0) - (float)Math.PI);
      float f2 = -Mth.cos(0.0F);
      float f3 = Mth.sin(0.0F);
      return new Vec3((double)(f1 * f2), (double)f3, (double)(f * f2));
   }
}
