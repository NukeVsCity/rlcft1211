package lumien.bloodmoon.client;

import lumien.bloodmoon.config.BloodmoonConfig;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 1.12 ClientBloodmoonHandler: the client blood moon flag and the values its ASM hooks used. During a blood moon (and only in the
 * overworld) the sky colour gets more red, the moon is drawn red (0.8, 0, 0) and the lightmap loses green and blue in proportion to the
 * sky light, peaking at midnight (sin of the time since dusk).
 */
public class ClientBloodmoonHandler {
   public static ClientBloodmoonHandler INSTANCE = new ClientBloodmoonHandler();
   boolean bloodmoonActive;
   final float sinMax = 2.6179937E-4F;
   float lightSub;
   public float fogRemove;
   float skyColorAdd;
   float moonColorRed;
   float d = 6.666667E-5F;
   int difTime = 0;
   double sin;

   public ClientBloodmoonHandler() {
      this.bloodmoonActive = false;
   }

   public boolean isBloodmoonActive() {
      return this.bloodmoonActive;
   }

   public void setBloodmoon(boolean active) {
      this.bloodmoonActive = active;
   }

   /** World.getMoonPhase hook: GL11.glColor3f(0.8, 0, 0) right before the moon is drawn. Returns whether to recolour. */
   public boolean moonColorHook() {
      return this.isBloodmoonActive() && BloodmoonConfig.APPEARANCE.RED_MOON;
   }

   /** World.getSkyColor hook */
   public Vec3 skyColorHook(Vec3 color) {
      if (this.isBloodmoonActive() && BloodmoonConfig.APPEARANCE.RED_SKY) {
         return new Vec3(color.x + (double)INSTANCE.skyColorAdd, color.y, color.z);
      }
      return color;
   }

   public int manipulateRed(int position, int originalValue) {
      return originalValue;
   }

   public int manipulateGreen(int position, int originalValue) {
      if (this.isBloodmoonActive() && BloodmoonConfig.APPEARANCE.RED_LIGHT) {
         int height = position / 16;
         if (height < 16) {
            float mod = 0.0625F * (float)height;
            originalValue = (int)((double)originalValue - (double)(mod * this.lightSub) * (this.sin / 2.0 + 1.0));
            return Math.max(originalValue, 0);
         }
      }
      return originalValue;
   }

   public int manipulateBlue(int position, int originalValue) {
      if (this.isBloodmoonActive() && BloodmoonConfig.APPEARANCE.RED_LIGHT) {
         int height = position / 16;
         if (height < 16) {
            float mod = 0.0625F * (float)height;
            originalValue = (int)((float)originalValue - mod * this.lightSub * 2.3F);
            return Math.max(originalValue, 0);
         }
      }
      return originalValue;
   }

   /** ClientTickEvent (1.12 ran it at START and END) */
   public void clientTick(Level world, boolean hasPlayer) {
      if (this.isBloodmoonActive()) {
         if (world != null && hasPlayer) {
            float difTime = (float)((int)(world.getDayTime() % 24000L) - 12000);
            this.sin = Math.sin((double)(difTime * 2.6179937E-4F));
            this.lightSub = (float)(this.sin * 150.0);
            this.skyColorAdd = (float)(this.sin * 0.1F);
            this.moonColorRed = (float)(this.sin * 0.7F);
            this.fogRemove = (float)(this.sin * (double)this.d * 6000.0);
            if (world.dimension() != Level.OVERWORLD) {
               this.bloodmoonActive = false;
            }
         } else if (this.bloodmoonActive) {
            this.bloodmoonActive = false;
         }
      }
   }
}
