package lumien.bloodmoon;

import lumien.bloodmoon.handler.BloodmoonEventHandler;
import lumien.bloodmoon.network.PacketHandler;
import lumien.bloodmoon.server.CommandBloodmoon;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * Bloodmoon 1.5.3 (lumien) as in RLCraft 2.9.3: 1% chance each night of a blood moon (red sky, moon and light, 4 extra monster spawn
 * passes per tick with 3x the cap, monsters up to 2 blocks from players, no sleeping, the monsters vanish at dawn). The 1.12 coremod
 * hooks are mixins.
 */
@Mod("bloodmoon")
public class Bloodmoon {
   public Bloodmoon(IEventBus modBus) {
      modBus.addListener(PacketHandler::register);
      NeoForge.EVENT_BUS.register(new BloodmoonEventHandler());
      NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> CommandBloodmoon.register(e.getDispatcher()));
   }
}
