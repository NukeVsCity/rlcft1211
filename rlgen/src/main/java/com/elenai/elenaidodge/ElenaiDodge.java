package com.elenai.elenaidodge;

import com.elenai.elenaidodge.capability.DodgeCapabilities;
import com.elenai.elenaidodge.command.MainCommandTree;
import com.elenai.elenaidodge.event.ConfigEventListener;
import com.elenai.elenaidodge.event.InvincibilityEventListener;
import com.elenai.elenaidodge.event.ServerDodgeEventListener;
import com.elenai.elenaidodge.event.ServerLedgeGrabEventListener;
import com.elenai.elenaidodge.event.ServerWallJumpEventListener;
import com.elenai.elenaidodge.event.TickEventListener;
import com.elenai.elenaidodge.init.ItemInit;
import com.elenai.elenaidodge.init.PotionInit;
import com.elenai.elenaidodge.network.PacketHandler;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Elenai Dodge 2.1 as in RLCraft 2.9.3, ported from the 1.12 code: dodging with the dodge key (Left Alt, no double tap in RLCraft), the
 * 60 tick dodge cooldown shown by the legacy bar above the experience bar, wall jumps and ledge grabs, the seven potion effects and
 * their brewing, golden/iron feathery ingots, the /elenaidodge command. Weights (off in RLCraft), the tutorial toast (off), tooltips
 * (off), Patreon rewards (web lookup, patron particles, dev cape), Reskillable and Game Stages integrations are not ported.
 */
@Mod(ElenaiDodge.MODID)
public class ElenaiDodge {
   public static final String MODID = "elenaidodge";
   public static final String NAME = "Elenai Dodge";
   public static final String VERSION = "2.1";
   public static final Logger LOG = LogManager.getLogger("ElenaiDodge");

   public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MODID);
   public static final DeferredHolder<AttachmentType<?>, AttachmentType<DodgeCapabilities>> CAPS = ATTACHMENTS.register("player",
      () -> AttachmentType.serializable(DodgeCapabilities::new).build());

   public ElenaiDodge(IEventBus modBus) {
      ATTACHMENTS.register(modBus);
      ItemInit.ITEMS.register(modBus);
      PotionInit.EFFECTS.register(modBus);
      PotionInit.POTIONS.register(modBus);
      modBus.addListener(PacketHandler::register);
      modBus.addListener(ItemInit::creativeTab);
      NeoForge.EVENT_BUS.addListener(PotionInit::registerPotionMixes);
      NeoForge.EVENT_BUS.register(new TickEventListener());
      NeoForge.EVENT_BUS.register(new ConfigEventListener());
      NeoForge.EVENT_BUS.register(new ServerDodgeEventListener());
      NeoForge.EVENT_BUS.register(new InvincibilityEventListener());
      NeoForge.EVENT_BUS.register(new ServerWallJumpEventListener());
      NeoForge.EVENT_BUS.register(new ServerLedgeGrabEventListener());
      NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> MainCommandTree.register(e.getDispatcher()));
      if (FMLEnvironment.dist == Dist.CLIENT) {
         com.elenai.elenaidodge.client.ClientProxy.init(modBus);
      }
   }

   public static DodgeCapabilities caps(Player player) {
      return player.getData(CAPS);
   }
}
