package shieldbreak.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import shieldbreak.handlers.EventHandler;

/**
 * 1.12 fired LivingAttackEvent at the head of EntityPlayer.attackEntityFrom, before the difficulty scaling; the 1.21 incoming damage
 * event comes after it. The unscaled amount is remembered here so ShieldBreak compares the same number as in 1.12.
 */
@Mixin(Player.class)
public abstract class PlayerHurtMixin {
   @Inject(method = "hurt", at = @At("HEAD"))
   private void shieldbreak$hurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
      EventHandler.rawPlayer = (Player)(Object)this;
      EventHandler.rawSource = source;
      EventHandler.rawAmount = amount;
   }
}
