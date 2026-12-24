package lumien.bloodmoon.mixin;

import lumien.bloodmoon.client.ClientBloodmoonHandler;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 1.12 ClassTransformer.patchWorld: World.getSkyColor's result passed through ClientBloodmoonHandler.skyColorHook. */
@Mixin(ClientLevel.class)
public class ClientLevelMixin {
   @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
   private void bloodmoon$skyColor(Vec3 pos, float partialTick, CallbackInfoReturnable<Vec3> cir) {
      cir.setReturnValue(ClientBloodmoonHandler.INSTANCE.skyColorHook(cir.getReturnValue()));
   }
}
