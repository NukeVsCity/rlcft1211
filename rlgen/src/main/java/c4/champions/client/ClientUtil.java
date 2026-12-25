package c4.champions.client;

import c4.champions.Champions;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.config.ConfigHandler;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** 1.12 ClientUtil: the champion bar (1.12 bars.png white bar tinted with the rank colour, stars, name, affixes) and its mouse-over */
public class ClientUtil {
   private static final ResourceLocation GUI_BARS_TEXTURES = ResourceLocation.fromNamespaceAndPath(Champions.MODID, "textures/gui/bars112.png");
   private static final ResourceLocation GUI_STAR = ResourceLocation.fromNamespaceAndPath(Champions.MODID, "textures/gui/staricon.png");

   /** 1.12 getMouseOver(partialTicks, distance): blocks that are not drawn in the solid layer (glass, leaves, plants) do not stop it */
   @Nullable
   public static HitResult getMouseOver(float partialTicks, float distance) {
      Minecraft client = Minecraft.getInstance();
      Entity entity = client.getCameraEntity();
      if (entity == null || client.level == null) {
         return null;
      }
      Vec3 vec3d = entity.getEyePosition(partialTicks);
      Vec3 vec3d1 = entity.getViewVector(partialTicks);
      Vec3 vec3d2 = vec3d.add(vec3d1.x * distance, vec3d1.y * distance, vec3d1.z * distance);
      HitResult objectMouseOver = rayTraceBlocks(entity.level(), vec3d, vec3d2, false, false, true);
      double d1 = distance;
      if (objectMouseOver != null) {
         d1 = objectMouseOver.getLocation().distanceTo(vec3d);
      }
      Entity pointedEntity = null;
      Vec3 vec3d3 = null;
      List<Entity> list = client.level.getEntities(entity,
         entity.getBoundingBox().expandTowards(vec3d1.x * distance, vec3d1.y * distance, vec3d1.z * distance).inflate(1.0),
         e -> e != null && !e.isSpectator() && e.isPickable());
      double d2 = d1;
      for (Entity entity1 : list) {
         AABB axisalignedbb = entity1.getBoundingBox().inflate((double)entity1.getPickRadius() + 0.5);
         Vec3 hit = axisalignedbb.clip(vec3d, vec3d2).orElse(null);
         if (axisalignedbb.contains(vec3d)) {
            if (d2 >= 0.0) {
               pointedEntity = entity1;
               vec3d3 = hit == null ? vec3d : hit;
               d2 = 0.0;
            }
         } else if (hit != null) {
            double d3 = vec3d.distanceTo(hit);
            if (d3 < d2 || d2 == 0.0) {
               if (entity1.getRootVehicle() != entity.getRootVehicle() || entity1.canRiderInteract()) {
                  pointedEntity = entity1;
                  vec3d3 = hit;
                  d2 = d3;
               } else if (d2 == 0.0) {
                  pointedEntity = entity1;
                  vec3d3 = hit;
               }
            }
         }
      }
      if (pointedEntity != null && vec3d.distanceTo(vec3d3) > (double)distance) {
         pointedEntity = null;
         objectMouseOver = BlockHitResult.miss(vec3d3, Direction.UP, BlockPos.containing(vec3d3));
      }
      if (pointedEntity != null && (d2 < d1 || objectMouseOver == null)) {
         objectMouseOver = new EntityHitResult(pointedEntity, vec3d3);
      }
      return objectMouseOver;
   }

   public static void renderChampionHealth(GuiGraphics gui, Mob living, IChampionship chp) {
      Minecraft client = Minecraft.getInstance();
      int i = gui.guiWidth();
      int k = i / 2 - 91;
      int j = 21;
      int xOffset = ConfigHandler.client.xOffset;
      int yOffset = ConfigHandler.client.yOffset;
      int color = chp.getRank().getColor();
      float r = (float)(color >> 16 & 0xFF) / 255.0F;
      float g = (float)(color >> 8 & 0xFF) / 255.0F;
      float b = (float)(color & 0xFF) / 255.0F;
      gui.setColor(r, g, b, 1.0F);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      boolean renderName = ConfigHandler.client.nameVisibility;
      if (!renderName) {
         yOffset -= 10;
      }
      render(gui, xOffset + k, yOffset + j, living.getHealth() / living.getMaxHealth());
      int num = chp.getRank().getTier();
      if (!renderName) {
         yOffset += 10;
      }
      if (num <= 18) {
         int startX = xOffset + i / 2 - 5 - 5 * (num - 1);
         for (int tier = 0; tier < num; tier++) {
            gui.blit(GUI_STAR, startX, yOffset + 1, 0.0F, 0.0F, 9, 9, 9, 9);
            startX += 10;
         }
      } else {
         int startX = xOffset + i / 2 - 5;
         String count = "x" + num;
         gui.blit(GUI_STAR, startX - client.font.width(count) / 2, yOffset + 1, 0.0F, 0.0F, 9, 9, 9, 9);
         gui.setColor(1.0F, 1.0F, 1.0F, 1.0F);
         gui.drawString(client.font, count, (int)((float)(startX + 10) - (float)client.font.width(count) / 2.0F), 2, 16777215, true);
      }
      // 1.12 text set its own colour; the 1.21 shader colour would tint it as well
      gui.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      if (renderName) {
         String s = living.hasCustomName() ? living.getDisplayName().getString() : chp.getName();
         if (s == null) {
            s = "";
         }
         gui.drawString(client.font, s, xOffset + (i / 2 - client.font.width(s) / 2), yOffset + (j - 9), color, true);
      }
      gui.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      StringBuilder builder = new StringBuilder();
      if (!renderName) {
         yOffset -= 10;
      }
      for (String aff : chp.getAffixes()) {
         builder.append(I18n.get("champions.affix." + aff));
         builder.append(" ");
      }
      String affixes = builder.toString().trim();
      gui.drawString(client.font, affixes, xOffset + (i / 2 - client.font.width(affixes) / 2), yOffset + (j + 6), 16777215, true);
      RenderSystem.disableBlend();
   }

   private static void render(GuiGraphics gui, int x, int y, float percentHealth) {
      gui.blit(GUI_BARS_TEXTURES, x, y, 0, 60, 182, 5);
      int i = (int)(percentHealth * 183.0F);
      if (i > 0) {
         gui.blit(GUI_BARS_TEXTURES, x, y, 0, 65, i, 5);
      }
   }

   /** 1.12 Block.getRenderLayer() == SOLID && canCollideCheck(state, stopOnLiquid) */
   private static boolean solidAndCollidable(BlockState state, boolean stopOnLiquid) {
      if (state.isAir()) {
         return false;
      }
      if (state.getBlock() instanceof LiquidBlock) {
         return stopOnLiquid;
      }
      return ItemBlockRenderTypes.getChunkRenderType(state) == RenderType.solid();
   }

   @Nullable
   private static BlockHitResult collisionRayTrace(Level world, BlockPos pos, BlockState state, Vec3 a, Vec3 b) {
      return state.getShape(world, pos).clip(a, b, pos);
   }

   /** 1.12 ClientUtil.rayTraceBlocks (a copy of World.rayTraceBlocks that skips blocks outside the solid render layer) */
   @Nullable
   public static HitResult rayTraceBlocks(Level world, Vec3 vec31, Vec3 vec32, boolean stopOnLiquid, boolean ignoreBlockWithoutBoundingBox,
         boolean returnLastUncollidableBlock) {
      if (Double.isNaN(vec31.x) || Double.isNaN(vec31.y) || Double.isNaN(vec31.z) || Double.isNaN(vec32.x) || Double.isNaN(vec32.y)
         || Double.isNaN(vec32.z)) {
         return null;
      }
      int i = Mth.floor(vec32.x);
      int j = Mth.floor(vec32.y);
      int k = Mth.floor(vec32.z);
      int l = Mth.floor(vec31.x);
      int i1 = Mth.floor(vec31.y);
      int j1 = Mth.floor(vec31.z);
      BlockPos blockpos = new BlockPos(l, i1, j1);
      BlockState iblockstate = world.getBlockState(blockpos);
      if ((!ignoreBlockWithoutBoundingBox || !iblockstate.getCollisionShape(world, blockpos).isEmpty()) && solidAndCollidable(iblockstate, stopOnLiquid)) {
         BlockHitResult raytraceresult = collisionRayTrace(world, blockpos, iblockstate, vec31, vec32);
         if (raytraceresult != null) {
            return raytraceresult;
         }
      }
      HitResult raytraceresult2 = null;
      int k1 = 200;
      while (k1-- >= 0) {
         if (Double.isNaN(vec31.x) || Double.isNaN(vec31.y) || Double.isNaN(vec31.z)) {
            return null;
         }
         if (l == i && i1 == j && j1 == k) {
            return returnLastUncollidableBlock ? raytraceresult2 : null;
         }
         boolean flag2 = true;
         boolean flag = true;
         boolean flag1 = true;
         double d0 = 999.0;
         double d1 = 999.0;
         double d2 = 999.0;
         if (i > l) {
            d0 = (double)l + 1.0;
         } else if (i < l) {
            d0 = (double)l + 0.0;
         } else {
            flag2 = false;
         }
         if (j > i1) {
            d1 = (double)i1 + 1.0;
         } else if (j < i1) {
            d1 = (double)i1 + 0.0;
         } else {
            flag = false;
         }
         if (k > j1) {
            d2 = (double)j1 + 1.0;
         } else if (k < j1) {
            d2 = (double)j1 + 0.0;
         } else {
            flag1 = false;
         }
         double d3 = 999.0;
         double d4 = 999.0;
         double d5 = 999.0;
         double d6 = vec32.x - vec31.x;
         double d7 = vec32.y - vec31.y;
         double d8 = vec32.z - vec31.z;
         if (flag2) {
            d3 = (d0 - vec31.x) / d6;
         }
         if (flag) {
            d4 = (d1 - vec31.y) / d7;
         }
         if (flag1) {
            d5 = (d2 - vec31.z) / d8;
         }
         if (d3 == -0.0) {
            d3 = -1.0E-4;
         }
         if (d4 == -0.0) {
            d4 = -1.0E-4;
         }
         if (d5 == -0.0) {
            d5 = -1.0E-4;
         }
         Direction enumfacing;
         if (d3 < d4 && d3 < d5) {
            enumfacing = i > l ? Direction.WEST : Direction.EAST;
            vec31 = new Vec3(d0, vec31.y + d7 * d3, vec31.z + d8 * d3);
         } else if (d4 < d5) {
            enumfacing = j > i1 ? Direction.DOWN : Direction.UP;
            vec31 = new Vec3(vec31.x + d6 * d4, d1, vec31.z + d8 * d4);
         } else {
            enumfacing = k > j1 ? Direction.NORTH : Direction.SOUTH;
            vec31 = new Vec3(vec31.x + d6 * d5, vec31.y + d7 * d5, d2);
         }
         l = Mth.floor(vec31.x) - (enumfacing == Direction.EAST ? 1 : 0);
         i1 = Mth.floor(vec31.y) - (enumfacing == Direction.UP ? 1 : 0);
         j1 = Mth.floor(vec31.z) - (enumfacing == Direction.SOUTH ? 1 : 0);
         blockpos = new BlockPos(l, i1, j1);
         BlockState iblockstate1 = world.getBlockState(blockpos);
         if (!ignoreBlockWithoutBoundingBox || !iblockstate1.getCollisionShape(world, blockpos).isEmpty()) {
            if (solidAndCollidable(iblockstate1, stopOnLiquid)) {
               BlockHitResult raytraceresult1 = collisionRayTrace(world, blockpos, iblockstate1, vec31, vec32);
               if (raytraceresult1 != null) {
                  return raytraceresult1;
               }
            } else {
               raytraceresult2 = BlockHitResult.miss(vec31, enumfacing, blockpos);
            }
         }
      }
      return returnLastUncollidableBlock ? raytraceresult2 : null;
   }
}
