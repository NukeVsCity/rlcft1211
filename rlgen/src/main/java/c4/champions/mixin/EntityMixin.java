package c4.champions.mixin;

import net.minecraft.world.entity.Entity;
import c4.champions.common.affix.ChampionsFireImmune;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin implements ChampionsFireImmune {
   @Unique
   private boolean champions$fireImmune;

   @Override
   public void champions$setFireImmune(boolean immune) {
      this.champions$fireImmune = immune;
   }

   @Inject(method = "fireImmune", at = @At("HEAD"), cancellable = true)
   private void champions$fireImmune(CallbackInfoReturnable<Boolean> cir) {
      if (this.champions$fireImmune) {
         cir.setReturnValue(true);
      }
   }
}
