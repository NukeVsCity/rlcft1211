package meldexun.reachfix;

import meldexun.reachfix.util.ReachFixUtil;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * ReachFix 1.0.8 (required by RLCombat 2.0.8), ported from the 1.12 code. In 1.12 it rewrote the client pick
 * (EntityRendererHook.getMouseOver) and the server reach checks to use one block reach and a separate entity reach. 1.21 has both
 * already (block_interaction_range, entity_interaction_range), so here the 1.12 "reachfix:base_reach" modifier sets those attributes to
 * the RLCraft values (block 4.5 / creative 5.0, entity 4.0 / creative 4.5) and the Spartan Weaponry reach property of the main-hand item
 * is added to both. ReachFixUtil and EntityRendererHook.pointedObject are kept for RLCombat (off-hand ray).
 */
@Mod(ReachFix.MOD_ID)
public class ReachFix {
   public static final String MOD_ID = "reachfix";
   public static boolean isSpartanWeaponryInstalled;

   public ReachFix(IEventBus modBus) {
      isSpartanWeaponryInstalled = ModList.get().isLoaded("spartanweaponry");
      NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Pre e) -> {
         Player player = e.getEntity();
         ReachFixUtil.updateBaseReachModifier(player);
      });
   }
}
