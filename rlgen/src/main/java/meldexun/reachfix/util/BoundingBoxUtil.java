package meldexun.reachfix.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

/** 1.12 BoundingBoxUtil */
public class BoundingBoxUtil {
   public static AABB getInteractionBoundingBox(Entity entity, float partialTicks) {
      AABB aabb = entity.getBoundingBox();
      float collisionBorderSize = entity.getPickRadius();
      if (collisionBorderSize != 0.0F) {
         aabb = aabb.inflate(collisionBorderSize);
      }
      if (partialTicks != 1.0F) {
         double x = -(entity.getX() - entity.xOld) * (1.0 - partialTicks);
         double y = -(entity.getY() - entity.yOld) * (1.0 - partialTicks);
         double z = -(entity.getZ() - entity.zOld) * (1.0 - partialTicks);
         aabb = aabb.move(x, y, z);
      }
      return aabb;
   }
}
