package c4.champions.mixin;

import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 1.12 ExplosionEvent.Start could grow explosion.size (creeper champions) */
@Mixin(Explosion.class)
public interface ExplosionAccessor {
   @Mutable
   @Accessor("radius")
   void champions$setRadius(float radius);
}
