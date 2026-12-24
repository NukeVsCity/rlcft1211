package com.elenai.elenaidodge.event;

import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** 1.12 World.rayTraceBlocks(from, to): null when nothing is hit */
final class RayUtil {
   private RayUtil() {
   }

   @Nullable
   static BlockHitResult rayTraceBlocks(Entity e, Vec3 from, Vec3 to) {
      BlockHitResult r = e.level().clip(new ClipContext(from, to, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, e));
      return r.getType() == HitResult.Type.MISS ? null : r;
   }

   /** Material.isSolid() */
   static boolean solid(Entity e, @Nullable BlockHitResult r) {
      return r != null && e.level().getBlockState(r.getBlockPos()).isSolid();
   }
}
