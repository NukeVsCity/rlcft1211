package com.oblivioussp.spartanweaponry.mixin;

import com.oblivioussp.spartanweaponry.util.QuiverHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.12 EntityArrowMixin.onCollideWithPlayer: arrows on the ground go into a collecting quiver. */
@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {
   @Shadow
   protected boolean inGround;

   @Shadow
   public int shakeTime;

   @Shadow
   protected abstract ItemStack getPickupItem();

   @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
   private void spartanweaponry$quiverPickup(Player player, CallbackInfo ci) {
      AbstractArrow self = (AbstractArrow)(Object)this;
      if (!self.level().isClientSide && this.inGround && this.shakeTime <= 0 && QuiverHelper.collectArrow(self, player, this.getPickupItem())) {
         ci.cancel();
      }
   }
}
