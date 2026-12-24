package lumien.bloodmoon.client;

import lumien.bloodmoon.config.BloodmoonConfig;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** 1.12 ClientProxy registrations: the client tick and BloodmoonEventHandler.fogColor (BlackFog, off in RLCraft). */
@EventBusSubscriber(modid = "bloodmoon", value = Dist.CLIENT)
public final class BloodmoonClient {
   private BloodmoonClient() {
   }

   @SubscribeEvent
   public static void clientTickPre(ClientTickEvent.Pre event) {
      Minecraft mc = Minecraft.getInstance();
      ClientBloodmoonHandler.INSTANCE.clientTick(mc.level, mc.player != null);
   }

   @SubscribeEvent
   public static void clientTickPost(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      ClientBloodmoonHandler.INSTANCE.clientTick(mc.level, mc.player != null);
   }

   @SubscribeEvent
   public static void fogColor(ViewportEvent.ComputeFogColor event) {
      if (BloodmoonConfig.APPEARANCE.BLACK_FOG && ClientBloodmoonHandler.INSTANCE.isBloodmoonActive()) {
         float fogRemove = ClientBloodmoonHandler.INSTANCE.fogRemove;
         event.setRed(Math.max(event.getRed() - fogRemove, 0.0F));
         event.setGreen(Math.max(event.getGreen() - fogRemove, 0.0F));
         event.setBlue(Math.max(event.getBlue() - fogRemove, 0.0F));
      }
   }
}
