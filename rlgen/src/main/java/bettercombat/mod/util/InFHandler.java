package bettercombat.mod.util;

import com.github.alexthe666.iceandfire.entity.EntityMutlipartPart;
import net.minecraft.world.entity.Entity;

/** 1.12 InFHandler (Ice and Fire is in the same jar, so no soft check is needed for the class) */
public abstract class InFHandler {
   public static boolean isMultipart(Entity entity) {
      return entity instanceof EntityMutlipartPart;
   }

   public static Entity getMultipartParent(Entity entity) {
      return entity instanceof EntityMutlipartPart part ? part.getParent() : entity;
   }
}
