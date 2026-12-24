package net.silentchaos512.scalinghealth.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.awt.Color;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.silentchaos512.scalinghealth.ScalingHealth;
import net.silentchaos512.scalinghealth.client.ScalingHealthClient;
import net.silentchaos512.scalinghealth.entity.EntityBlightFire;
import net.silentchaos512.scalinghealth.lib.module.ModuleAprilTricks;

/**
 * 1.12 RenderBlightFire: stacked camera-facing quads like the vanilla 1.12 burning-entity fire, 1.8x the blight's width, 32-frame
 * animation of blightfire.png, full bright, no lighting. On April Fools the gray texture cycles through hues.
 */
public final class RenderBlightFire extends EntityRenderer<EntityBlightFire> {
   private static final float FIRE_SCALE = 1.8F;
   private final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ScalingHealth.MOD_ID_LOWER, "textures/entity/blightfire.png");
   private final ResourceLocation TEXTURE_GRAY = ResourceLocation.fromNamespaceAndPath(ScalingHealth.MOD_ID_LOWER, "textures/entity/blightfire_gray.png");

   public RenderBlightFire(EntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public ResourceLocation getTextureLocation(EntityBlightFire entity) {
      return ModuleAprilTricks.instance.isRightDay() && ModuleAprilTricks.instance.isEnabled() ? this.TEXTURE_GRAY : this.TEXTURE;
   }

   @Override
   public boolean shouldRender(EntityBlightFire fire, Frustum camera, double camX, double camY, double camZ) {
      LivingEntity parent = fire.getParent();
      if (parent == null) {
         return false;
      }
      AABB axisalignedbb = parent.getBoundingBoxForCulling().inflate(0.5);
      if (axisalignedbb.hasNaN() || axisalignedbb.getSize() == 0.0) {
         axisalignedbb = new AABB(parent.getX() - 2.0, parent.getY() - 2.0, parent.getZ() - 2.0, parent.getX() + 2.0, parent.getY() + 2.0, parent.getZ() + 2.0);
      }
      return parent.shouldRender(camX, camY, camZ) && (parent.noCulling || camera.isVisible(axisalignedbb));
   }

   @Override
   public void render(EntityBlightFire fire, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
      LivingEntity parent = fire.getParent();
      if (parent == null) {
         return;
      }
      poseStack.pushPose();
      poseStack.translate(0.0, -(double)parent.getBbHeight() + 0.5, 0.0);
      float f = parent.getBbWidth() * FIRE_SCALE;
      poseStack.scale(f, f, f);
      float f1 = 0.5F;
      float f2 = 0.0F;
      float f3 = parent.getBbHeight() / f;
      float f4 = (float)(parent.getY() - parent.getBoundingBox().minY);
      poseStack.mulPose(Axis.YP.rotationDegrees(-this.entityRenderDispatcher.camera.getYRot()));
      poseStack.translate(0.0F, 0.0F, (float)((int)f3) * 0.02F);
      int r = 255;
      int g = 255;
      int b = 255;
      if (ModuleAprilTricks.instance.isRightDay() && ModuleAprilTricks.instance.isEnabled()) {
         float changeRate = 40.0F + (float)parent.getId() % 80.0F;
         float hue = (float)(ScalingHealthClient.ticksInGame + parent.getId()) % changeRate / changeRate;
         Color color = Color.getHSBColor(hue, 1.0F, 1.0F);
         r = color.getRed();
         g = color.getGreen();
         b = color.getBlue();
      }
      float f5 = 0.0F;
      int i = 0;
      VertexConsumer vertexbuffer = buffers.getBuffer(RenderType.entityCutoutNoCull(this.getTextureLocation(fire)));
      PoseStack.Pose pose = poseStack.last();
      while (f3 > 0.0F) {
         boolean flag = i % 2 == 0;
         int frame = ScalingHealthClient.ticksInGame % 32;
         float minU = flag ? 0.5F : 0.0F;
         float minV = (float)frame / 32.0F;
         float maxU = flag ? 1.0F : 0.5F;
         float maxV = (float)(frame + 1) / 32.0F;
         if (flag) {
            float f10 = maxU;
            maxU = minU;
            minU = f10;
         }
         vertex(vertexbuffer, pose, f1 - f2, 0.0F - f4, f5, maxU, maxV, r, g, b);
         vertex(vertexbuffer, pose, -f1 - f2, 0.0F - f4, f5, minU, maxV, r, g, b);
         vertex(vertexbuffer, pose, -f1 - f2, 1.4F - f4, f5, minU, minV, r, g, b);
         vertex(vertexbuffer, pose, f1 - f2, 1.4F - f4, f5, maxU, minV, r, g, b);
         f3 -= 0.45F;
         f4 -= 0.45F;
         f1 *= 0.9F;
         f5 += 0.03F;
         i++;
      }
      poseStack.popPose();
   }

   private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float z, float u, float v, int r, int g, int b) {
      buffer.addVertex(pose, x, y, z).setColor(r, g, b, 255).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT)
         .setNormal(pose, 0.0F, 1.0F, 0.0F);
   }
}
