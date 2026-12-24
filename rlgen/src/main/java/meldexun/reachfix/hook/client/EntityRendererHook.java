package meldexun.reachfix.hook.client;

import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import meldexun.reachfix.config.ReachFixConfig;
import meldexun.reachfix.util.BoundingBoxUtil;
import meldexun.reachfix.util.ReachFixUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 1.12 EntityRendererHook.pointedObject (the getMouseOver replacement itself is not needed: the 1.21 pick already uses separate block
 * and entity ranges). Used by RLCombat for the main-hand and off-hand rays.
 */
public class EntityRendererHook {
   public static HitResult pointedObject(Entity viewEntity, Player player, InteractionHand hand, Level world, float partialTicks) {
      Vec3 start = viewEntity.getEyePosition(partialTicks);
      Vec3 look = viewEntity.getViewVector(partialTicks);
      double blockReach = ReachFixUtil.getBlockReach(player, hand);
      double entityReach = ReachFixUtil.getEntityReach(player, hand);
      Vec3 end = start.add(look.scale(Math.max(blockReach, entityReach)));
      HitResult pointedBlock = world.clip(new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, viewEntity));
      HitResult pointedEntity = getPointedEntity(viewEntity, world, start, end, partialTicks);
      if (!isNullOrMiss(pointedBlock)) {
         if (!isNullOrMiss(pointedEntity)) {
            double distBlock = start.distanceToSqr(pointedBlock.getLocation());
            double distEntity = start.distanceToSqr(pointedEntity.getLocation());
            if (distBlock < distEntity) {
               if (distBlock < blockReach * blockReach) {
                  return pointedBlock;
               }
            } else if (distEntity < entityReach * entityReach) {
               return pointedEntity;
            }
         } else if (start.distanceToSqr(pointedBlock.getLocation()) < blockReach * blockReach) {
            return pointedBlock;
         }
      } else if (!isNullOrMiss(pointedEntity) && start.distanceToSqr(pointedEntity.getLocation()) < entityReach * entityReach) {
         return pointedEntity;
      }
      return BlockHitResult.miss(end, Direction.getNearest(look.x, look.y, look.z), BlockPos.containing(end));
   }

   @Nullable
   private static HitResult getPointedEntity(Entity viewEntity, Level world, Vec3 start, Vec3 end, float partialTicks) {
      AABB aabb = new AABB(start, end).inflate(1.0);
      Entity lowestRidingEntity = viewEntity.getRootVehicle();
      List<Entity> possibleEntities = world.getEntities(viewEntity, aabb, e -> !e.isSpectator() && e.isPickable());
      Vec3 result = null;
      Entity pointedEntity = null;
      double min = Double.MAX_VALUE;
      for (Entity entity : possibleEntities) {
         AABB entityAabb = BoundingBoxUtil.getInteractionBoundingBox(entity, partialTicks);
         if (lowestRidingEntity == entity.getRootVehicle() && !entity.canRiderInteract()) {
            if (ReachFixConfig.getInstance().forceInteractionInsideVehicles && entityAabb.contains(start)) {
               return new EntityHitResult(entity, start);
            }
         } else {
            if (entityAabb.contains(start)) {
               return new EntityHitResult(entity, start);
            }
            Optional<Vec3> rtr = entityAabb.clip(start, end);
            if (rtr.isPresent()) {
               double dist = start.distanceToSqr(rtr.get());
               if (dist < min) {
                  result = rtr.get();
                  pointedEntity = entity;
                  min = dist;
               }
            }
         }
      }
      return result == null ? null : new EntityHitResult(pointedEntity, result);
   }

   private static boolean isNullOrMiss(HitResult r) {
      return r == null || r.getType() == HitResult.Type.MISS;
   }
}
