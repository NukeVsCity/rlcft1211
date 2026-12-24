package c4.champions;

import c4.champions.command.CommandSpawnChampion;
import c4.champions.common.EventHandlerCommon;
import c4.champions.common.affix.AffixEvents;
import c4.champions.common.affix.Affixes;
import c4.champions.common.affix.filter.AffixFilterManager;
import c4.champions.common.capability.CapabilityChampionship;
import c4.champions.common.init.ChampionsRegistry;
import c4.champions.common.rank.RankManager;
import c4.champions.common.util.ChampionHelper;
import c4.champions.mixin.LivingEntityAccessor;
import c4.champions.network.PacketSyncAffix;
import c4.champions.proxy.IProxy;
import c4.champions.proxy.ServerProxy;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Champions 1.12.2-1.0.11.10 as in RLCraft 2.9.3, ported from the 1.12 code: RLCraft's ranks.json (5 tiers, tier 1 chance 1%) and
 * affixes.json, its champions.cfg values (ConfigHandler), the LootTweaker tier#5 pool of LootTweaker_Champions.zs in the loot table.
 * Not ported: the champion egg item (and /championegg), Game Stages, JEI, CraftTweaker; the Scaling Health spawn modifiers are empty in
 * RLCraft, so that integration has no effect.
 */
@Mod(Champions.MODID)
public class Champions {
   public static final String MODID = "champions";
   public static final String NAME = "Champions";
   public static final Logger logger = LogManager.getLogger("Champions");
   public static IProxy proxy;

   public Champions(IEventBus modBus) {
      // preInit
      ChampionsRegistry.register(modBus);
      proxy = FMLEnvironment.dist == Dist.CLIENT ? c4.champions.client.ClientProxy.create(modBus) : new ServerProxy();
      // init
      modBus.addListener(PacketSyncAffix::register);
      Affixes.registerAffixes();
      NeoForge.EVENT_BUS.register(new CapabilityChampionship.EventHandler());
      NeoForge.EVENT_BUS.register(new AffixEvents());
      NeoForge.EVENT_BUS.register(new EventHandlerCommon());
      NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> {
         CommandSpawnChampion.register(e.getDispatcher());
         if (Boolean.getBoolean("champions.testcommands")) {
            c4.champions.command.ChampionsTestCommand.register(e.getDispatcher());
         }
      });
      NeoForge.EVENT_BUS.addListener((ServerTickEvent.Pre e) -> c4.champions.common.affix.KnockbackContext.reset());
      // postInit
      modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(() -> {
         RankManager.readRanksFromJson();
         AffixFilterManager.readAffixFiltersFromJson();
         ChampionHelper.parseConfigs();
      }));
   }

   /** false when 1.12 would not have fired LivingHurtEvent: inside the hurt cooldown with no more damage than the last hit */
   public static boolean reachesHurt(LivingEntity entity, DamageSource source, float amount) {
      return !(entity.invulnerableTime > 10 && !source.is(DamageTypeTags.BYPASSES_COOLDOWN)
         && amount <= ((LivingEntityAccessor)entity).champions$getLastHurt());
   }
}
