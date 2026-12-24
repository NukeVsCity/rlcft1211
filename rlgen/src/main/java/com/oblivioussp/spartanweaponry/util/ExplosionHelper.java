package com.oblivioussp.spartanweaponry.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;

/** 1.12 ExplosionHelper: explosive arrows (terrain damage when enableTerrainDamage and mobGriefing). */
public final class ExplosionHelper {
   private ExplosionHelper() {
   }

   public static void explode(Entity explosive, Entity exploder, BlockPos blockPos) {
      if (!explosive.level().isClientSide) {
         boolean mobGriefing = explosive.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
         explosive.level().explode(explosive, blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, ConfigHandler.explosionStrengthArrowExplosive,
            ConfigHandler.enableTerrainDamage && mobGriefing ? Level.ExplosionInteraction.MOB : Level.ExplosionInteraction.NONE);
         explosive.discard();
      }
   }
}
