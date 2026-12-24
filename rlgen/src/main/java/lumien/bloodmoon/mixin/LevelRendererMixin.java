package lumien.bloodmoon.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import lumien.bloodmoon.client.ClientBloodmoonHandler;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 1.12 ClassTransformer.patchWorld: World.getMoonPhase ended with ClientBloodmoonHandler.moonColorHook (GL11.glColor3f(0.8, 0, 0)),
 * and RenderGlobal.renderSky calls getMoonPhase right before drawing the moon, so the moon was drawn red at full alpha.
 */
@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
   @Redirect(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getMoonPhase()I"))
   private int bloodmoon$moonColor(ClientLevel level) {
      int phase = level.getMoonPhase();
      if (ClientBloodmoonHandler.INSTANCE.moonColorHook()) {
         RenderSystem.setShaderColor(0.8F, 0.0F, 0.0F, 1.0F);
      }
      return phase;
   }
}
