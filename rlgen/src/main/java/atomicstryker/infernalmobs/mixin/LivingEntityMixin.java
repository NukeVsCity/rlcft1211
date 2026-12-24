package atomicstryker.infernalmobs.mixin;

import atomicstryker.infernalmobs.common.EntityEventHandler;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.12 EntityLivingBase.setRevengeTarget fired LivingSetAttackTargetEvent; Infernal Mobs listened to it. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
   @Inject(method = "setLastHurtByMob", at = @At("TAIL"))
   private void infernalmobs$revengeTarget(LivingEntity target, CallbackInfo ci) {
      EntityEventHandler.onRevengeTarget((LivingEntity)(Object)this, target);
   }
}
