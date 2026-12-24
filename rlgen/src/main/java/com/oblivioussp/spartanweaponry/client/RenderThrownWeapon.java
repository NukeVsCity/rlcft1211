package com.oblivioussp.spartanweaponry.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.oblivioussp.spartanweaponry.entity.projectile.EntityBoomerang;
import com.oblivioussp.spartanweaponry.entity.projectile.EntityThrownWeapon;
import com.oblivioussp.spartanweaponry.init.ItemRegistrySW;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;

/**
 * 1.12 RenderThrownWeapon and its subclasses (RenderThrowingKnife, RenderThrowingAxe (spinning 30 deg/tick), RenderThrownJavelin,
 * RenderBoomerang (spinning 40 deg/tick)): the weapon item in the GROUND transform at scale 2, oriented along the flight.
 */
public class RenderThrownWeapon<T extends EntityThrownWeapon> extends EntityRenderer<T> {
   public enum Kind {
      DEFAULT,
      KNIFE,
      AXE,
      JAVELIN,
      BOOMERANG
   }

   private final ItemRenderer itemRenderer;
   private final Kind kind;

   public RenderThrownWeapon(EntityRendererProvider.Context ctx, Kind kind) {
      super(ctx);
      this.itemRenderer = ctx.getItemRenderer();
      this.kind = kind;
   }

   private static Axis axis(float x, float y, float z) {
      return Axis.of(new Vector3f(x, y, z).normalize());
   }

   @Override
   public void render(T entity, float entityYaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
      pose.pushPose();
      pose.scale(2.0F, 2.0F, 2.0F);
      float yaw = Mth.lerp(partialTicks, entity.yRotO, entity.getYRot());
      float pitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
      switch (this.kind) {
         case KNIFE -> {
            pose.mulPose(Axis.YP.rotationDegrees(yaw - 90.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(pitch - 45.0F));
            pose.mulPose(axis(1.0F, 1.0F, 0.0F).rotationDegrees(180.0F));
            pose.translate(-0.05, -0.2, 0.0);
         }
         case AXE -> {
            pose.mulPose(Axis.YP.rotationDegrees(yaw - 90.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(pitch - 90.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(90.0F));
            pose.mulPose(axis(1.0F, 1.0F, 0.0F).rotationDegrees(180.0F));
            pose.translate(-0.05, -0.25, 0.0);
            if ((float)entity.getTicksInAir() != 0.0F) {
               float rotation = ((float)entity.getTicksInAir() + partialTicks) * 30.0F % 360.0F;
               if (entity.isReturning()) {
                  rotation *= -1.0F;
               }
               pose.mulPose(Axis.ZP.rotationDegrees(rotation));
            }
         }
         case JAVELIN -> {
            pose.mulPose(Axis.YP.rotationDegrees(yaw - 90.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(pitch - 45.0F));
            pose.translate(-0.3F, -0.5, -0.0);
            pose.scale(0.75F, 0.75F, 0.75F);
         }
         case BOOMERANG -> {
            EntityBoomerang b = (EntityBoomerang)entity;
            float rotationInAir = b.isInGround() ? 0.0F : ((float)b.getTicksInAir() + partialTicks) * 40.0F % 360.0F;
            pose.mulPose(Axis.YP.rotationDegrees(yaw - 90.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(pitch + 45.0F));
            pose.mulPose(axis(1.0F, 1.0F, 0.0F).rotationDegrees(180.0F));
            pose.mulPose(axis(1.0F, -1.0F, 0.0F).rotationDegrees(90.0F));
            pose.translate(0.075F, -0.2F, 0.0F);
            pose.mulPose(Axis.ZP.rotationDegrees(rotationInAir));
         }
         default -> {
            pose.mulPose(Axis.YP.rotationDegrees(yaw - 90.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(pitch - 45.0F));
            pose.translate(-0.1, -0.2, 0.0);
         }
      }
      ItemStack weapon = entity.getWeaponStack();
      if (weapon.isEmpty()) {
         weapon = new ItemStack(ItemRegistrySW.get("dagger_stone"));
      }
      this.itemRenderer.renderStatic(weapon, ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, pose, buffers, entity.level(), entity.getId());
      pose.popPose();
      super.render(entity, entityYaw, partialTicks, pose, buffers, light);
   }

   @Override
   public ResourceLocation getTextureLocation(T entity) {
      return TextureAtlas.LOCATION_BLOCKS;
   }
}
