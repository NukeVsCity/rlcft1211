package atomicstryker.infernalmobs.client;

import atomicstryker.infernalmobs.common.ISidedProxy;
import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.MobModifier;
import atomicstryker.infernalmobs.common.mods.MM_Gravity;
import atomicstryker.infernalmobs.common.network.NetworkHelper;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 1.12 InfernalMobsClient: the name and health overlay at the top of the screen for the rare mob under the crosshair (drawn in the
 * boss bar slot with the 1.12 icons.png boss bar), the Choke air bar, and the packet handlers. In a client JVM this proxy's map is
 * also the integrated server's map, like 1.12 single player.
 */
public class InfernalMobsClient implements ISidedProxy {
   private static final ResourceLocation ICONS = ResourceLocation.fromNamespaceAndPath(InfernalMobsCore.MODID, "textures/gui/icons112.png");
   private final double NAME_VISION_DISTANCE = 32.0;
   private Minecraft mc;
   private Level lastWorld;
   private long nextPacketTime;
   private ConcurrentHashMap<LivingEntity, MobModifier> rareMobsClient;
   private int airOverrideValue = -999;
   private long airDisplayTimeout;
   private long healthBarRetainTime;
   private LivingEntity retainedTarget;

   public static ISidedProxy create() {
      return new InfernalMobsClient();
   }

   @Override
   public void preInit() {
      this.mc = Minecraft.getInstance();
   }

   @Override
   public void load() {
      this.nextPacketTime = 0L;
      this.rareMobsClient = new ConcurrentHashMap<>();
      NeoForge.EVENT_BUS.register(new RendererBossGlow());
      NeoForge.EVENT_BUS.register(this);
      this.healthBarRetainTime = 0L;
      this.retainedTarget = null;
   }

   @SubscribeEvent
   public void onEntityJoinedWorld(EntityJoinLevelEvent event) {
      if (event.getLevel().isClientSide && this.mc.player != null && event.getEntity() instanceof LivingEntity
            && (event.getEntity() instanceof Monster || event.getEntity() instanceof Enemy)) {
         PacketDistributor.sendToServer(new NetworkHelper.MobModsPacket(this.mc.player.getName().getString(), event.getEntity().getId(), (byte)0));
      }
   }

   private void askServerHealth(Entity ent) {
      if (System.currentTimeMillis() > this.nextPacketTime) {
         PacketDistributor.sendToServer(new NetworkHelper.HealthPacket(this.mc.player.getName().getString(), ent.getId(), 0.0F, 0.0F));
         this.nextPacketTime = System.currentTimeMillis() + 100L;
      }
   }

   /** 1.12 RenderGameOverlayEvent.Pre BOSSHEALTH */
   @SubscribeEvent
   public void onPreRenderGameOverlay(RenderGuiLayerEvent.Pre event) {
      if (!event.getName().equals(VanillaGuiLayers.BOSS_OVERLAY)) {
         return;
      }
      if (!InfernalMobsCore.instance().getIsHealthBarDisabled() && !this.mc.gui.getBossOverlay().shouldPlayMusic()) {
         float partialTicks = event.getPartialTick().getGameTimeDeltaPartialTick(true);
         Entity ent = this.getEntityCrosshairOver(partialTicks, this.mc);
         boolean retained = false;
         if (ent == null && System.currentTimeMillis() < this.healthBarRetainTime) {
            ent = this.retainedTarget;
            retained = true;
         }
         if (ent instanceof LivingEntity target) {
            MobModifier mod = InfernalMobsCore.getMobModifiers(target);
            if (mod != null) {
               this.askServerHealth(ent);
               GuiGraphics gui = event.getGuiGraphics();
               String buffer = mod.getEntityDisplayName(target);
               int screenwidth = gui.guiWidth();
               Font fontR = this.mc.font;
               short lifeBarLength = 182;
               int x = screenwidth / 2 - lifeBarLength / 2;
               int lifeBarLeft = (int)(mod.getActualHealth(target) / mod.getActualMaxHealth(target) * (float)(lifeBarLength + 1));
               byte y = 12;
               gui.blit(ICONS, x, y, 0, 74, lifeBarLength, 5);
               gui.blit(ICONS, x, y, 0, 74, lifeBarLength, 5);
               if (lifeBarLeft > 0) {
                  gui.blit(ICONS, x, y, 0, 79, lifeBarLeft, 5);
               }
               int yCoord = 10;
               gui.drawString(fontR, buffer, screenwidth / 2 - fontR.width(buffer) / 2, yCoord, 3118827, true);
               String[] display = mod.getDisplayNames();
               for (int i = 0; i < display.length && display[i] != null; i++) {
                  yCoord += 10;
                  gui.drawString(fontR, display[i], screenwidth / 2 - fontR.width(display[i]) / 2, yCoord, 16777215, true);
               }
               if (!retained) {
                  this.retainedTarget = target;
                  this.healthBarRetainTime = System.currentTimeMillis() + 3000L;
               }
            }
         }
      }
   }

   private Entity getEntityCrosshairOver(float partialTicks, Minecraft mc) {
      Entity returnedEntity = null;
      Entity viewEntity = mc.getCameraEntity();
      if (mc.level != null && viewEntity != null) {
         double distance = NAME_VISION_DISTANCE;
         HitResult traceResult = viewEntity.pick(distance, partialTicks, false);
         Vec3 viewEntEyeVec = viewEntity.getEyePosition(partialTicks);
         if (traceResult != null) {
            distance = traceResult.getLocation().distanceTo(viewEntEyeVec);
         }
         Vec3 lookVector = viewEntity.getViewVector(1.0F);
         Vec3 viewEntEyeRay = viewEntEyeVec.add(lookVector.x * distance, lookVector.y * distance, lookVector.z * distance);
         Vec3 intersectVector = null;
         List<Entity> list = mc.level.getEntities(viewEntity,
            viewEntity.getBoundingBox().expandTowards(lookVector.x * distance, lookVector.y * distance, lookVector.z * distance).inflate(1.0),
            e -> e != null && !e.isSpectator() && e.isPickable());
         for (Entity candidateHit : list) {
            AABB axisalignedbb = candidateHit.getBoundingBox().inflate(candidateHit.getPickRadius());
            Vec3 hit = axisalignedbb.clip(viewEntEyeVec, viewEntEyeRay).orElse(null);
            if (axisalignedbb.contains(viewEntEyeVec)) {
               if (distance >= 0.0) {
                  returnedEntity = candidateHit;
                  intersectVector = hit == null ? viewEntEyeVec : hit;
                  distance = 0.0;
               }
            } else if (hit != null) {
               double d3 = viewEntEyeVec.distanceTo(hit);
               if (d3 < distance || distance == 0.0) {
                  if (candidateHit.getRootVehicle() != viewEntity.getRootVehicle() || candidateHit.canRiderInteract()) {
                     returnedEntity = candidateHit;
                     intersectVector = hit;
                     distance = d3;
                  } else if (distance == 0.0) {
                     returnedEntity = candidateHit;
                     intersectVector = hit;
                  }
               }
            }
         }
         if (returnedEntity != null && viewEntEyeVec.distanceTo(intersectVector) > NAME_VISION_DISTANCE) {
            returnedEntity = null;
         }
      }
      return returnedEntity;
   }

   /** 1.12 RenderTickEvent: a new client world clears the (shared) rare mob map */
   @SubscribeEvent
   public void onTick(RenderFrameEvent.Pre tick) {
      if (this.mc.level != null && (this.mc.screen == null || !this.mc.screen.isPauseScreen())) {
         if (this.mc.level != this.lastWorld) {
            boolean newGame = this.lastWorld == null;
            this.lastWorld = this.mc.level;
            if (!newGame) {
               InfernalMobsCore.proxy.getRareMobs().clear();
            }
         }
      }
   }

   @Override
   public ConcurrentHashMap<LivingEntity, MobModifier> getRareMobs() {
      return this.rareMobsClient;
   }

   @Override
   public void onHealthPacketForClient(int entID, float health, float maxhealth) {
      Entity ent = this.mc.level == null ? null : this.mc.level.getEntity(entID);
      if (ent instanceof LivingEntity living) {
         MobModifier mod = InfernalMobsCore.getMobModifiers(living);
         if (mod != null) {
            mod.setActualHealth(health, maxhealth);
         }
      }
   }

   @Override
   public void onKnockBackPacket(float xv, float zv) {
      MM_Gravity.knockBack(this.mc.player, xv, zv);
   }

   @Override
   public void onMobModsPacketToClient(String stringData, int entID) {
      if (this.mc.level != null) {
         InfernalMobsCore.instance().addRemoteEntityModifiers(this.mc.level, entID, stringData);
      }
   }

   @Override
   public void onVelocityPacket(float xv, float yv, float zv) {
      this.mc.player.setDeltaMovement(this.mc.player.getDeltaMovement().add(xv, yv, zv));
   }

   @Override
   public void onAirPacket(int air) {
      this.airOverrideValue = air;
      this.airDisplayTimeout = System.currentTimeMillis() + 3000L;
   }

   /**
    * 1.12 RenderGameOverlayEvent.Pre AIR: the Choke air bubbles out of water. 1.12 vanilla never drew the air bar out of water; 1.21
    * draws it whenever the air is not full, so while the Choke override is shown the vanilla bar is skipped.
    */
   @SubscribeEvent
   public void onAirOverlay(RenderGuiLayerEvent.Pre event) {
      if (!event.getName().equals(VanillaGuiLayers.AIR_LEVEL) || this.mc.player == null) {
         return;
      }
      if (System.currentTimeMillis() > this.airDisplayTimeout) {
         this.airOverrideValue = -999;
      }
      if (!this.mc.player.isEyeInFluid(FluidTags.WATER) && this.airOverrideValue != -999) {
         event.setCanceled(true);
         GuiGraphics gui = event.getGuiGraphics();
         int right_height = 39;
         int left = gui.guiWidth() / 2 + 91;
         int top = gui.guiHeight() - right_height;
         int full = Mth.ceil((double)(this.airOverrideValue - 2) * 10.0 / 300.0);
         int partial = Mth.ceil((double)this.airOverrideValue * 10.0 / 300.0) - full;
         for (int i = 0; i < full + partial; i++) {
            gui.blit(ICONS, left - i * 8 - 9, top, i < full ? 16 : 25, 18, 9, 9);
         }
      }
   }
}
