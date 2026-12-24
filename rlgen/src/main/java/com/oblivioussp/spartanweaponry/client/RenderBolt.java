package com.oblivioussp.spartanweaponry.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.oblivioussp.spartanweaponry.entity.projectile.EntityBolt;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** 1.12 RenderBolt: the arrow model shifted 0.2 forward, unlit. */
public class RenderBolt extends EntityRenderer<EntityBolt> {
   public static final ResourceLocation RES_BOLT = ResourceLocation.parse("spartanweaponry:textures/entity/projectile/bolt.png");
   public static final ResourceLocation RES_BOLT_DIAMOND = ResourceLocation.parse("spartanweaponry:textures/entity/projectile/bolt_diamond.png");
   public static final ResourceLocation RES_BOLT_SPECTRAL = ResourceLocation.parse("spartanweaponry:textures/entity/projectile/bolt_spectral.png");

   public RenderBolt(EntityRendererProvider.Context ctx) {
      super(ctx);
   }

   @Override
   public ResourceLocation getTextureLocation(EntityBolt entity) {
      return switch (entity.getBoltType()) {
         case DIAMOND -> RES_BOLT_DIAMOND;
         case SPECTRAL -> RES_BOLT_SPECTRAL;
         default -> RES_BOLT;
      };
   }

   @Override
   public void render(EntityBolt entity, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
      pose.pushPose();
      pose.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()) - 90.0F));
      pose.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())));
      pose.translate(0.2F, 0.0F, 0.0F);
      float f9 = (float)entity.shakeTime - partialTicks;
      if (f9 > 0.0F) {
         pose.mulPose(Axis.ZP.rotationDegrees(-Mth.sin(f9 * 3.0F) * f9));
      }
      pose.mulPose(Axis.XP.rotationDegrees(45.0F));
      pose.scale(0.05625F, 0.05625F, 0.05625F);
      pose.translate(-4.0F, 0.0F, 0.0F);
      VertexConsumer vc = buffers.getBuffer(RenderType.entityCutout(this.getTextureLocation(entity)));
      PoseStack.Pose p = pose.last();
      v(p, vc, -7, -2, -2, 0.0F, 0.15625F, -1, 0, 0, light);
      v(p, vc, -7, -2, 2, 0.15625F, 0.15625F, -1, 0, 0, light);
      v(p, vc, -7, 2, 2, 0.15625F, 0.3125F, -1, 0, 0, light);
      v(p, vc, -7, 2, -2, 0.0F, 0.3125F, -1, 0, 0, light);
      v(p, vc, -7, 2, -2, 0.0F, 0.15625F, 1, 0, 0, light);
      v(p, vc, -7, 2, 2, 0.15625F, 0.15625F, 1, 0, 0, light);
      v(p, vc, -7, -2, 2, 0.15625F, 0.3125F, 1, 0, 0, light);
      v(p, vc, -7, -2, -2, 0.0F, 0.3125F, 1, 0, 0, light);
      for (int j = 0; j < 4; j++) {
         pose.mulPose(Axis.XP.rotationDegrees(90.0F));
         v(p, vc, -8, -2, 0, 0.0F, 0.0F, 0, 1, 0, light);
         v(p, vc, 8, -2, 0, 0.5F, 0.0F, 0, 1, 0, light);
         v(p, vc, 8, 2, 0, 0.5F, 0.15625F, 0, 1, 0, light);
         v(p, vc, -8, 2, 0, 0.0F, 0.15625F, 0, 1, 0, light);
      }
      pose.popPose();
      super.render(entity, yaw, partialTicks, pose, buffers, light);
   }

   private static void v(PoseStack.Pose p, VertexConsumer vc, int x, int y, int z, float u, float vv, int nx, int ny, int nz, int light) {
      vc.addVertex(p, (float)x, (float)y, (float)z).setColor(-1).setUv(u, vv).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, nx, nz, ny);
   }
}
