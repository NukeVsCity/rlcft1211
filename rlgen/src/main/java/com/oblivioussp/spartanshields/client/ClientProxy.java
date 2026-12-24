package com.oblivioussp.spartanshields.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.oblivioussp.spartanshields.ModSpartanShields;
import com.oblivioussp.spartanshields.init.ItemRegistrySS;
import com.oblivioussp.spartanshields.item.ItemShieldBase;
import com.oblivioussp.spartanshields.network.PacketShieldBash;
import com.oblivioussp.spartanshields.util.ConfigHandler;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatterns;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 1.12 ClientProxy (tower shield TEISRs with ModelShield / ModelShieldKite / ModelShieldTower and banner patterns), the "blocking" model
 * predicate and EventHandlerClient (attack while blocking = shield bash at what is within 4 blocks).
 */
public class ClientProxy extends ModSpartanShields.CommonProxy {
   @Override
   public String attackKeyName() {
      return Minecraft.getInstance().options.keyAttack.getTranslatedKeyMessage().getString();
   }

   public static void init(IEventBus modBus) {
      modBus.addListener(ClientProxy::registerExtensions);
      modBus.addListener(ClientProxy::clientSetup);
      NeoForge.EVENT_BUS.addListener(ClientProxy::onClientTick);
   }

   private static void clientSetup(FMLClientSetupEvent ev) {
      ev.enqueueWork(() -> {
         for (var d : ItemRegistrySS.ALL) {
            ItemProperties.register(d.get(), ResourceLocation.withDefaultNamespace("blocking"),
               (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
         }
      });
   }

   private static void registerExtensions(RegisterClientExtensionsEvent ev) {
      TowerShieldRenderer renderer = new TowerShieldRenderer();
      for (String name : ItemRegistrySS.TOWER_MODEL.keySet()) {
         ev.registerItem(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
               return renderer;
            }
         }, ItemRegistrySS.get(name));
      }
   }

   /** EventHandlerClient.onInputEvent: the attack key while blocking with a Spartan shield */
   private static void onClientTick(ClientTickEvent.Pre ev) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player == null || mc.screen != null || ConfigHandler.disableShieldBash || !player.isBlocking()) {
         return;
      }
      if (!mc.options.keyAttack.consumeClick()) {
         return;
      }
      ItemStack shieldStack;
      InteractionHand shieldHand;
      if (player.getMainHandItem().getItem() instanceof ItemShieldBase) {
         shieldStack = player.getMainHandItem();
         shieldHand = InteractionHand.MAIN_HAND;
      } else if (player.getOffhandItem().getItem() instanceof ItemShieldBase) {
         shieldStack = player.getOffhandItem();
         shieldHand = InteractionHand.OFF_HAND;
      } else {
         return;
      }
      if (player.getCooldowns().isOnCooldown(shieldStack.getItem())) {
         return;
      }
      // getMouseOverExtended(4.0F)
      Vec3 eye = player.getEyePosition(1.0F);
      Vec3 look = player.getViewVector(1.0F);
      Vec3 end = eye.add(look.scale(4.0));
      AABB box = player.getBoundingBox().expandTowards(look.scale(4.0)).inflate(1.0);
      EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, eye, end, box, e -> !e.isSpectator() && e.isPickable(), 16.0);
      int entId = 0;
      boolean attackEntity = false;
      if (hit != null && hit.getEntity() != player) {
         entId = hit.getEntity().getId();
         attackEntity = true;
      }
      player.swing(shieldHand);
      PacketDistributor.sendToServer(new PacketShieldBash(shieldHand.ordinal(), entId, attackEntity));
   }

   /** 1.12 TileEntityItemStackRendererSS + the three shield models (64x64 textures) */
   public static class TowerShieldRenderer extends BlockEntityWithoutLevelRenderer {
      private final Map<Integer, ModelPart[]> models = new HashMap<>();

      public TowerShieldRenderer() {
         super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
         for (int kind = 0; kind < 3; kind++) {
            ModelPart root = build(kind).bakeRoot();
            if (kind == 0) {
               this.models.put(kind, new ModelPart[]{root.getChild("plate"), root.getChild("handle")});
            } else {
               this.models.put(kind, new ModelPart[]{root.getChild("plate"), root.getChild("handle"), root.getChild("plate_left"), root.getChild("plate_right")});
            }
         }
      }

      /** ModelShield (vanilla 1.12), ModelShieldKite, ModelShieldTower (its side plates turn 45 radians: the 1.12 values) */
      private static LayerDefinition build(int kind) {
         MeshDefinition mesh = new MeshDefinition();
         PartDefinition root = mesh.getRoot();
         root.addOrReplaceChild("plate", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -11.0F, -2.0F, 12.0F, 22.0F, 1.0F), PartPose.ZERO);
         root.addOrReplaceChild("handle", CubeListBuilder.create().texOffs(26, 0).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 6.0F, 6.0F), PartPose.ZERO);
         if (kind == 1) {
            root.addOrReplaceChild("plate_left", CubeListBuilder.create().texOffs(52, 0).addBox(-1.85F, -10.788F, -1.99F, 4.0F, 20.0F, 1.0F),
               PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1963F));
            root.addOrReplaceChild("plate_right", CubeListBuilder.create().texOffs(42, 0).addBox(-2.15F, -10.788F, -1.99F, 4.0F, 20.0F, 1.0F),
               PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1963F));
         } else if (kind == 2) {
            root.addOrReplaceChild("plate_left", CubeListBuilder.create().texOffs(42, 0).addBox(-2.0F, -11.0F, 0.0F, 2.0F, 22.0F, 1.0F),
               PartPose.offsetAndRotation(-6.0F, 0.0F, -2.0F, 0.0F, 45.0F, 0.0F));
            root.addOrReplaceChild("plate_right", CubeListBuilder.create().texOffs(48, 0).addBox(0.0F, -11.0F, 0.0F, 2.0F, 22.0F, 1.0F),
               PartPose.offsetAndRotation(6.0F, 0.0F, -2.0F, 0.0F, -45.0F, 0.0F));
         }
         return LayerDefinition.create(mesh, 64, 64);
      }

      @Override
      public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
         Item item = stack.getItem();
         String name = BuiltInRegistries.ITEM.getKey(item).getPath();
         Integer kind = ItemRegistrySS.TOWER_MODEL.get(name);
         if (kind == null) {
            return;
         }
         ModelPart[] parts = this.models.get(kind);
         BannerPatternLayers layers = stack.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
         DyeColor base = stack.get(DataComponents.BASE_COLOR);
         boolean patterned = base != null || !layers.layers().isEmpty();
         ResourceLocation tex = ResourceLocation.fromNamespaceAndPath("spartanshields", String.format("textures/entity/%s_%s.png", name, patterned ? "pattern" : "nopattern"));
         pose.pushPose();
         pose.scale(1.0F, -1.0F, -1.0F);
         VertexConsumer vc = ItemRenderer.getFoilBufferDirect(buffers, RenderType.entityCutoutNoCull(tex), true, stack.hasFoil());
         for (ModelPart p : parts) {
            p.render(pose, vc, light, overlay);
         }
         if (patterned && Minecraft.getInstance().level != null) {
            var reg = Minecraft.getInstance().level.registryAccess().registryOrThrow(Registries.BANNER_PATTERN);
            if (base != null) {
               reg.getHolder(BannerPatterns.BASE).ifPresent(h -> layer(pose, buffers, light, overlay, parts[0], h, base));
            }
            for (int i = 0; i < 16 && i < layers.layers().size(); i++) {
               BannerPatternLayers.Layer l = layers.layers().get(i);
               layer(pose, buffers, light, overlay, parts[0], l.pattern(), l.color());
            }
         }
         pose.popPose();
      }

      private static void layer(PoseStack pose, MultiBufferSource buffers, int light, int overlay, ModelPart plate, Holder<BannerPattern> pattern, DyeColor color) {
         Material material = Sheets.getShieldMaterial(pattern);
         plate.render(pose, material.buffer(buffers, RenderType::entityNoOutline), light, overlay, color.getTextureDiffuseColor());
      }
   }
}
