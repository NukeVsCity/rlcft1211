package com.oblivioussp.spartanweaponry.client;

import com.oblivioussp.spartanweaponry.entity.projectile.EntityArrowBase;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** 1.12 RenderArrowSW: the vanilla arrow model with the Spartan arrow textures. */
public class RenderArrowSW extends ArrowRenderer<EntityArrowBase> {
   public static final ResourceLocation RES_ARROW_WOOD = ResourceLocation.parse("spartanweaponry:textures/entity/projectile/arrow_wood.png");
   public static final ResourceLocation RES_ARROW_IRON = ResourceLocation.parse("spartanweaponry:textures/entity/projectile/arrow_iron.png");
   public static final ResourceLocation RES_ARROW_DIAMOND = ResourceLocation.parse("spartanweaponry:textures/entity/projectile/arrow_diamond.png");
   public static final ResourceLocation RES_ARROW_EXPLOSIVE = ResourceLocation.parse("spartanweaponry:textures/entity/projectile/arrow_explosive.png");

   public RenderArrowSW(EntityRendererProvider.Context ctx) {
      super(ctx);
   }

   @Override
   public ResourceLocation getTextureLocation(EntityArrowBase entity) {
      return switch (entity.getArrowType()) {
         case WOOD -> RES_ARROW_WOOD;
         case IRON -> RES_ARROW_IRON;
         case DIAMOND -> RES_ARROW_DIAMOND;
         default -> RES_ARROW_EXPLOSIVE;
      };
   }
}
