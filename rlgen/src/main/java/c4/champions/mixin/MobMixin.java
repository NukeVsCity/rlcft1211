package c4.champions.mixin;

import c4.champions.common.affix.KnockbackContext;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 1.12 EntityMob.attackEntityAsMob knocked back with knockBack(this, ...): remember the attacker for LivingKnockBackEvent */
@Mixin(Mob.class)
public abstract class MobMixin {
   @Inject(method = "doHurtTarget", at = @At("HEAD"))
   private void champions$attackHead(Entity target, CallbackInfoReturnable<Boolean> cir) {
      KnockbackContext.push((Mob)(Object)this);
   }

   @Inject(method = "doHurtTarget", at = @At("RETURN"))
   private void champions$attackReturn(Entity target, CallbackInfoReturnable<Boolean> cir) {
      KnockbackContext.pop();
   }
}
