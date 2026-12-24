package com.elenai.elenaidodge.event;

import com.elenai.elenaidodge.ElenaiDodge;
import com.elenai.elenaidodge.ModConfig;
import com.elenai.elenaidodge.api.LedgeGrabEvent;
import com.elenai.elenaidodge.init.PotionInit;
import com.elenai.elenaidodge.util.Utils;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;

/** 1.12 ServerLedgeGrabEventListener */
public class ServerLedgeGrabEventListener {
   private static boolean fenceLike(Player p, BlockHitResult r) {
      if (r == null) {
         return false;
      }
      Block b = p.level().getBlockState(r.getBlockPos()).getBlock();
      return b instanceof FenceBlock || b instanceof WallBlock || b instanceof FenceGateBlock;
   }

   @SubscribeEvent
   public void onServerLedgeGrab(LedgeGrabEvent.ServerLedgeGrabEvent event) {
      Player player = event.getPlayer();
      double rayLength = 0.4 + ModConfig.common.ledgeGrab.distance;
      Vec3 playerRotation = Utils.getVectorForHorizontalRotation(player.getYHeadRot());
      Vec3 rayPath = new Vec3(playerRotation.x, 0.0, playerRotation.z).scale(rayLength);
      Vec3 from = player.position().add(0.0, (double)(player.getEyeHeight() - 1.0F) + ModConfig.common.ledgeGrab.extraHeight, 0.0);
      Vec3 fromMid = player.position().add(0.0, 0.2, 0.0);
      Vec3 fromTall = player.position().add(0.0, 0.6, 0.0);
      Vec3 fromLow = player.position().add(0.0, -1.0, 0.0);
      BlockHitResult ctx = RayUtil.rayTraceBlocks(player, from, from.add(rayPath));
      BlockHitResult ctxTall = RayUtil.rayTraceBlocks(player, fromTall, fromTall.add(rayPath));
      BlockHitResult ctxLow = RayUtil.rayTraceBlocks(player, fromLow, fromLow.add(rayPath));
      BlockHitResult ctxMid = RayUtil.rayTraceBlocks(player, fromMid, fromMid.add(rayPath));
      if (!RayUtil.solid(player, ctx) && !RayUtil.solid(player, ctxMid) && !RayUtil.solid(player, ctxTall) && !fenceLike(player, ctxLow)) {
         event.setCanceled(true);
      }
      Vec3 fromPlayerHead = player.position().add(0.0, (double)player.getEyeHeight() - 0.4 + ModConfig.common.ledgeGrab.extraHeight, 0.0);
      if (RayUtil.solid(player, RayUtil.rayTraceBlocks(player, fromPlayerHead, fromPlayerHead.add(rayPath)))) {
         event.setCanceled(true);
      }
      Vec3 fromPlayer = player.position();
      if (RayUtil.solid(player, RayUtil.rayTraceBlocks(player, fromPlayer, fromPlayer.add(new Vec3(0.0, -1.0, 0.0).scale(0.9))))) {
         event.setCanceled(true);
      }
      if (!ModConfig.common.ledgeGrab.enable) {
         event.setCanceled(!player.hasEffect(PotionInit.CLIMBER_EFFECT));
      }
      if (ElenaiDodge.caps(player).ledgeGrabCooldown > 0) {
         event.setCanceled(true);
      }
      if (player.getFoodData().getFoodLevel() <= ModConfig.common.ledgeGrab.hunger) {
         event.setCanceled(true);
      }
      switch (event.getDirection()) {
         case NORTH:
            if (playerRotation.z > 0.0 - ModConfig.common.ledgeGrab.angle) {
               event.setCanceled(true);
            }
            break;
         case EAST:
            if (playerRotation.x < 0.0 + ModConfig.common.ledgeGrab.angle) {
               event.setCanceled(true);
            }
            break;
         case SOUTH:
            if (playerRotation.z < 0.0 + ModConfig.common.ledgeGrab.angle) {
               event.setCanceled(true);
            }
            break;
         case WEST:
            if (playerRotation.x > 0.0 - ModConfig.common.ledgeGrab.angle) {
               event.setCanceled(true);
            }
      }
      if (player.isCreative() || player.isSpectator()) {
         event.setCanceled(true);
      }
      if (!ModConfig.common.ledgeGrab.falling && player.yCloak > player.getY()) {
         event.setCanceled(true);
      }
      if ((double)player.fallDistance > ModConfig.common.ledgeGrab.fallDistance && ModConfig.common.ledgeGrab.fallDistance != 0.0) {
         event.setCanceled(true);
      }
      if (ElenaiDodge.caps(player).ledgeGrabs + 1 > ModConfig.common.ledgeGrab.maximum && ModConfig.common.ledgeGrab.maximum != 0) {
         event.setCanceled(true);
      }
      if (player.isPassenger()) {
         event.setCanceled(true);
      }
   }
}
