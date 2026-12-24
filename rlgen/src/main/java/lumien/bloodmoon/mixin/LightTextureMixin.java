package lumien.bloodmoon.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import lumien.bloodmoon.client.ClientBloodmoonHandler;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 1.12 ClassTransformer.patchEntityRendererClass: EntityRenderer.updateLightmap's red/green/blue ints went through
 * ClientBloodmoonHandler.manipulateRed/Green/Blue(index, value) before being packed; index / 16 was the sky light level. In 1.21 the
 * texel (block, sky) is written with setPixelRGBA(block, sky, ABGR).
 */
@Mixin(LightTexture.class)
public class LightTextureMixin {
   @Redirect(method = "updateLightTexture", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/NativeImage;setPixelRGBA(III)V"))
   private void bloodmoon$manipulate(NativeImage image, int block, int sky, int abgr) {
      ClientBloodmoonHandler h = ClientBloodmoonHandler.INSTANCE;
      int position = sky * 16 + block;
      int r = h.manipulateRed(position, abgr & 0xFF);
      int g = h.manipulateGreen(position, abgr >> 8 & 0xFF);
      int b = h.manipulateBlue(position, abgr >> 16 & 0xFF);
      image.setPixelRGBA(block, sky, abgr & 0xFF000000 | (b & 0xFF) << 16 | (g & 0xFF) << 8 | r & 0xFF);
   }
}
