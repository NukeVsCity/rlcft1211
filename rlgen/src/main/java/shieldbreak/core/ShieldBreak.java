package shieldbreak.core;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import shieldbreak.handlers.EventHandler;

/**
 * ShieldBreak 1.1.3 as in RLCraft 2.9.3, ported from the 1.12 code: shields take the hit themselves (durability), a raised shield
 * parries for the first ticks, a hit stronger than the shield's protection (durability / 100) puts it on cooldown, axes can bypass,
 * knockback and the RLCraft potion effects on parry/break.
 */
@Mod(ShieldBreak.MODID)
public class ShieldBreak {
   public static final String MODID = "shieldbreak";
   public static final String VERSION = "1.1.3";
   public static final Logger logger = LogManager.getLogger("shieldbreak");

   public ShieldBreak(IEventBus modBus) {
      NeoForge.EVENT_BUS.register(new EventHandler());
   }
}
