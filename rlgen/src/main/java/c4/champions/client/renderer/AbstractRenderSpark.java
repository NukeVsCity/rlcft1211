package c4.champions.client.renderer;

import c4.champions.common.entity.AbstractEntitySpark;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.ShulkerBulletModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** 1.12 AbstractRenderSpark: the shulker bullet model, spinning, drawn again 1.5x larger at half alpha */
public class AbstractRenderSpark<T extends AbstractEntitySpark> extends EntityRenderer<T> {
   private final ShulkerBulletModel<T> model;
   private final ResourceLocation texture;

   public AbstractRenderSpark(EntityRendererProvider.Context ctx, ResourceLocation texture) {
      super(ctx);
      this.model = new ShulkerBulletModel<>(ctx.bakeLayer(ModelLayers.SHULKER_BULLET));
      this.texture = texture;
   }

   @Override
   protected int getBlockLightLevel(T entity, BlockPos pos) {
      return 15;
   }

   @Override
   public void render(T entity, float entityYaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
      pose.pushPose();
      float f = Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot());
      float f1 = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
      float f2 = (float)entity.tickCount + partialTicks;
      pose.translate(0.0F, 0.15F, 0.0F);
      pose.mulPose(Axis.YP.rotationDegrees(Mth.sin(f2 * 0.1F) * 180.0F));
      pose.mulPose(Axis.XP.rotationDegrees(Mth.cos(f2 * 0.1F) * 180.0F));
      pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin(f2 * 0.15F) * 360.0F));
      // 1.12: scale(-1, -1, 1) with the model drawn at 1/32 scale
      pose.scale(-0.5F, -0.5F, 0.5F);
      this.model.setupAnim(entity, 0.0F, 0.0F, 0.0F, f, f1);
      this.model.renderToBuffer(pose, buffers.getBuffer(this.model.renderType(this.texture)), light, OverlayTexture.NO_OVERLAY);
      pose.scale(1.5F, 1.5F, 1.5F);
      this.model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(this.texture)), light, OverlayTexture.NO_OVERLAY, 0x80FFFFFF);
      pose.popPose();
      super.render(entity, entityYaw, partialTicks, pose, buffers, light);
   }

   @Override
   public ResourceLocation getTextureLocation(T entity) {
      return this.texture;
   }
}
