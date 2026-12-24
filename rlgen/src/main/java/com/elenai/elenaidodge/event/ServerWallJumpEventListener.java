package com.elenai.elenaidodge.event;

import com.elenai.elenaidodge.ElenaiDodge;
import com.elenai.elenaidodge.ModConfig;
import com.elenai.elenaidodge.api.LedgeGrabEvent;
import com.elenai.elenaidodge.api.WallJumpEvent;
import com.elenai.elenaidodge.init.PotionInit;
import com.elenai.elenaidodge.util.Utils;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * 1.12 ServerWallJumpEventListener: three rays backwards find the wall; with no wall a ledge grab is tried instead. (The 1.12 right
 * ray starts at fromLeft, kept.)
 */
public class ServerWallJumpEventListener {
   private static WallJumpEvent.Direction dir(BlockHitResult r) {
      Direction d = r.getDirection();
      // 1.12 Direction.valueOf(sideHit) threw for UP/DOWN; treated as no wall here
      return d.getAxis().isHorizontal() ? WallJumpEvent.Direction.valueOf(d.getName().toUpperCase()) : null;
   }

   @SubscribeEvent
   public void onServerWallJump(WallJumpEvent.ServerWallJumpEvent event) {
      Player player = event.getPlayer();
      double rayLength = 0.4 + ModConfig.common.wallJump.distance;
      Vec3 playerRotation = Utils.getVectorForHorizontalRotation(player.getYHeadRot());
      Vec3 rayPath = playerRotation.scale(-1.0).scale(rayLength);
      Vec3 from = player.position().add(0.0, 0.6, 0.0);
      Vec3 to = from.add(rayPath);
      Vec3 rayPathLeft = Utils.getVectorForHorizontalRotation(player.getYHeadRot() + (float)ModConfig.common.wallJump.advanced.angle).scale(-1.0)
         .scale(rayLength * ModConfig.common.wallJump.advanced.angleLength);
      Vec3 fromLeft = player.position().add(0.0, 0.2, 0.0);
      Vec3 toLeft = fromLeft.add(rayPathLeft);
      Vec3 rayPathRight = Utils.getVectorForHorizontalRotation(player.getYHeadRot() - (float)ModConfig.common.wallJump.advanced.angle).scale(-1.0)
         .scale(rayLength * ModConfig.common.wallJump.advanced.angleLength);
      Vec3 fromRight = player.position().add(0.0, 0.2, 0.0);
      Vec3 toRight = fromLeft.add(rayPathRight);
      BlockHitResult ctx = RayUtil.rayTraceBlocks(player, from, to);
      BlockHitResult ctxLeft = RayUtil.rayTraceBlocks(player, fromLeft, toLeft);
      BlockHitResult ctxRight = RayUtil.rayTraceBlocks(player, fromRight, toRight);
      if (RayUtil.solid(player, ctx)) {
         event.setDirection(dir(ctx));
      } else if (RayUtil.solid(player, ctxLeft)) {
         event.setDirection(dir(ctxLeft));
      } else if (RayUtil.solid(player, ctxRight)) {
         event.setDirection(dir(ctxRight));
      } else {
         LedgeGrabEvent.ServerLedgeGrabEvent lgEvent = new LedgeGrabEvent.ServerLedgeGrabEvent(ModConfig.common.ledgeGrab.forwardsForce, player, 0,
            LedgeGrabEvent.Direction.valueOf(player.getDirection().getName().toUpperCase()));
         if (!NeoForge.EVENT_BUS.post(lgEvent).isCanceled()) {
            Utils.handleLedgeGrab(lgEvent, (ServerPlayer)player);
         }
         event.setCanceled(true);
      }
      Vec3 fromPlayer = player.position();
      Vec3 toFloor = fromPlayer.add(new Vec3(0.0, -1.0, 0.0).scale(0.9));
      if (RayUtil.solid(player, RayUtil.rayTraceBlocks(player, fromPlayer, toFloor))) {
         event.setCanceled(true);
      }
      if (!ModConfig.common.wallJump.enable) {
         event.setCanceled(!player.hasEffect(PotionInit.NIMBLE_EFFECT));
      }
      if (event.getDirection() != null) {
         switch (event.getDirection()) {
            case NORTH:
               if (playerRotation.z > 0.0 - ModConfig.common.wallJump.angle) {
                  event.setCanceled(true);
               }
               break;
            case EAST:
               if (playerRotation.x < 0.0 + ModConfig.common.wallJump.angle) {
                  event.setCanceled(true);
               }
               break;
            case SOUTH:
               if (playerRotation.z < 0.0 + ModConfig.common.wallJump.angle) {
                  event.setCanceled(true);
               }
               break;
            case WEST:
               if (playerRotation.x > 0.0 - ModConfig.common.wallJump.angle) {
                  event.setCanceled(true);
               }
         }
         if (ElenaiDodge.caps(player).wallJumps + 1 > ModConfig.common.wallJump.maximum && ModConfig.common.wallJump.maximum != 0) {
            event.setCanceled(true);
         }
         if (player.getFoodData().getFoodLevel() <= ModConfig.common.wallJump.hunger) {
            event.setCanceled(true);
         }
         if (!ModConfig.common.wallJump.falling && player.yCloak > player.getY()) {
            event.setCanceled(true);
         }
         if (player.isCreative() || player.isSpectator()) {
            event.setCanceled(true);
         }
         if ((double)player.fallDistance > ModConfig.common.wallJump.fallDistance && ModConfig.common.wallJump.fallDistance != 0.0) {
            event.setCanceled(true);
         }
         if (player.isPassenger()) {
            event.setCanceled(true);
         }
         if (ElenaiDodge.caps(player).wallJumpCooldown > 0) {
            event.setCanceled(true);
         }
         if (!ModConfig.common.wallJump.oneBlock) {
            Direction d = Direction.byName(event.getDirection().name());
            // 1.12 EnumFacing.byName("NORTH") is null (names are lower case), so this crashed in 1.12; RLCraft has oneBlock=true
            if (d != null && player.level().getBlockState(player.blockPosition().relative(d)).blocksMotion()) {
               event.setCanceled(true);
            }
         }
      } else {
         event.setCanceled(true);
      }
   }
}
