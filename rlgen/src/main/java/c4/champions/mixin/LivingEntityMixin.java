package c4.champions.mixin;

import c4.champions.common.affix.KnockbackContext;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 1.12 attackEntityFrom knocked back with knockBack(trueSource, ...): remember the attacker for LivingKnockBackEvent */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
   @Inject(method = "hurt", at = @At("HEAD"))
   private void champions$hurtHead(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
      KnockbackContext.push(source.getEntity() instanceof LivingEntity l ? l : null);
   }

   @Inject(method = "hurt", at = @At("RETURN"))
   private void champions$hurtReturn(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
      KnockbackContext.pop();
   }
}
