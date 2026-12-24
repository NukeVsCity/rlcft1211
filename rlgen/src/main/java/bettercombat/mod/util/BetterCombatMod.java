package bettercombat.mod.util;

import bettercombat.mod.capability.CapabilityOffhandCooldown;
import bettercombat.mod.combat.DefaultImplSecondHurtTimer;
import bettercombat.mod.handler.EventHandlers;
import bettercombat.mod.network.PacketHandler;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * RLCombat 2.0.8 (fonnymunkey's Better Combat fork, mod id bettercombatmod) as in RLCraft 2.9.3, ported from the 1.12 code: the
 * main-hand left click on an entity and the off-hand right click are sent as RLCombat packets and run Helpers.attackTargetEntityItem on
 * the server instead of the vanilla attack (random crits, 50% off-hand damage, off-hand cooldown and second hurt timer, extra sounds).
 * Requires ReachFix (meldexun.reachfix, also in this jar).
 */
@Mod(BetterCombatMod.MODID)
public class BetterCombatMod {
   public static final String MODID = "bettercombatmod";
   public static final Logger LOG = LogManager.getLogger("bettercombatmod");
   public static boolean spartanLoaded;
   public static boolean iceAndFireLoaded;

   public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MODID);
   /** 1.12 capability bettercombatmod:TUTO_CAP (players) */
   public static final DeferredHolder<AttachmentType<?>, AttachmentType<CapabilityOffhandCooldown>> OFFHAND_COOLDOWN = ATTACHMENTS.register(
      "offhand_cooldown", () -> AttachmentType.serializable(h -> new CapabilityOffhandCooldown((Player)h)).build());
   /** 1.12 capability bettercombatmod:ISecondHurtTimer (all entities) */
   public static final DeferredHolder<AttachmentType<?>, AttachmentType<DefaultImplSecondHurtTimer>> SECOND_HURT_TIMER = ATTACHMENTS.register(
      "second_hurt_timer", () -> AttachmentType.serializable(DefaultImplSecondHurtTimer::new).build());

   public BetterCombatMod(IEventBus modBus) {
      ATTACHMENTS.register(modBus);
      Sounds.SOUNDS.register(modBus);
      modBus.addListener(PacketHandler::register);
      NeoForge.EVENT_BUS.register(EventHandlers.INSTANCE);
      spartanLoaded = ModList.get().isLoaded("spartanweaponry");
      iceAndFireLoaded = ModList.get().isLoaded("iceandfire");
      if (spartanLoaded) {
         // 1.12 Spartan Weaponry registered its RLCombat handler when bettercombatmod was loaded
         NeoForge.EVENT_BUS.register(new com.oblivioussp.spartanweaponry.compat.rlcombat.EventHandlerRLCombat());
      }
      modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(ConfigurationHandler::createInstLists));
      NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.RegisterCommandsEvent e) -> TestCommand.register(e.getDispatcher(), e.getBuildContext()));
      if (FMLEnvironment.dist == Dist.CLIENT) {
         bettercombat.mod.client.ClientProxy.preInit();
      }
   }
}
