package net.silentchaos512.scalinghealth.api.event;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingEvent;

/** 1.12 BlightSpawnEvent (a LivingSpawnEvent with the position). */
public class BlightSpawnEvent extends LivingEvent {
   public final Level world;
   public final float x;
   public final float y;
   public final float z;

   private BlightSpawnEvent(Mob entity, Level world, float x, float y, float z) {
      super(entity);
      this.world = world;
      this.x = x;
      this.y = y;
      this.z = z;
   }

   public static class Post extends BlightSpawnEvent {
      public Post(Mob entity, Level world, float x, float y, float z) {
         super(entity, world, x, y, z);
      }
   }

   public static class Pre extends BlightSpawnEvent implements net.neoforged.bus.api.ICancellableEvent {
      public Pre(Mob entity, Level world, float x, float y, float z) {
         super(entity, world, x, y, z);
      }
   }
}
