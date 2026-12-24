package net.silentchaos512.scalinghealth;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.lang.reflect.Field;
import java.util.Random;
import java.util.function.IntSupplier;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.scalinghealth.command.CommandRecalculate;
import net.silentchaos512.scalinghealth.command.CommandScalingHealth;
import net.silentchaos512.scalinghealth.config.Config;
import net.silentchaos512.scalinghealth.event.BlightHandler;
import net.silentchaos512.scalinghealth.event.DamageScaling;
import net.silentchaos512.scalinghealth.event.DifficultyHandler;
import net.silentchaos512.scalinghealth.event.PetEventHandler;
import net.silentchaos512.scalinghealth.event.PlayerBonusRegenHandler;
import net.silentchaos512.scalinghealth.event.ScalingHealthCommonEvents;
import net.silentchaos512.scalinghealth.init.ModBlocks;
import net.silentchaos512.scalinghealth.init.ModEntities;
import net.silentchaos512.scalinghealth.init.ModItems;
import net.silentchaos512.scalinghealth.init.ModPotions;
import net.silentchaos512.scalinghealth.init.ModSounds;
import net.silentchaos512.scalinghealth.lib.EnumModParticles;
import net.silentchaos512.scalinghealth.network.NetworkHandler;
import net.silentchaos512.scalinghealth.scoreboard.SHScoreCriteria;
import net.silentchaos512.scalinghealth.utils.SHPlayerDataHandler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Scaling Health 1.3.42 (build 147, reports itself as 1.3.37) as in RLCraft 2.9.3, ported from the 1.12 code with RLCraft's main.cfg.
 * The bits of SilentLib 3.0.14 it uses (registry, EntityHelper.heal, AttributeHelper, MathUtils, ClientTicks, ParticleSL,
 * WorldGeneratorSL, BlockOreSL) are folded in.
 */
@Mod(ScalingHealth.MOD_ID_LOWER)
public class ScalingHealth {
   public static final String MOD_ID_OLD = "ScalingHealth";
   public static final String MOD_ID_LOWER = "scalinghealth";
   public static final String MOD_NAME = "Scaling Health";
   public static final String VERSION = "1.3.37";
   public static final int BUILD_NUM = 147;
   public static final String RESOURCE_PREFIX = "scalinghealth:";
   public static final Random random = new Random();
   public static final Logger LOGGER = LogManager.getLogger("Scaling Health");
   /** 1.12 game rule "ScalingHealthDifficulty", set to true when the server started. */
   public static final GameRules.Key<GameRules.BooleanValue> GAME_RULE_DIFFICULTY = GameRules.register("ScalingHealthDifficulty",
      GameRules.Category.MISC, GameRules.BooleanValue.create(true));

   public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(MOD_ID_LOWER);
   /** The 1.12 item metadata of healingitem (bandage/medkit) and difficultychanger (enchanted/cursed heart). */
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> METADATA = COMPONENTS.registerComponentType("metadata",
      b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
   public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, MOD_ID_LOWER);
   /** 1.12 ParticleSH (spawned through the proxy with a colour) */
   public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> PARTICLE = PARTICLES.register("heart", () -> new ParticleType<ColorParticleOption>(false) {
      @Override
      public MapCodec<ColorParticleOption> codec() {
         return ColorParticleOption.codec(this);
      }

      @Override
      public StreamCodec<? super RegistryFriendlyByteBuf, ColorParticleOption> streamCodec() {
         return ColorParticleOption.streamCodec(this);
      }
   });
   public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID_LOWER);
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("tab", () -> CreativeModeTab.builder()
      .title(Component.translatable("itemGroup.scalinghealth"))
      .icon(() -> new ItemStack(ModItems.heart.get()))
      .displayItems((params, out) -> {
         out.accept(ModItems.heart.get());
         out.accept(ModItems.crystalShard.get());
         out.accept(ModItems.heartDust.get());
         out.accept(withMeta(ModItems.healingItem.get(), 0));
         out.accept(withMeta(ModItems.healingItem.get(), 1));
         out.accept(withMeta(ModItems.difficultyChanger.get(), 0));
         out.accept(withMeta(ModItems.difficultyChanger.get(), 1));
         out.accept(ModItems.crystalOre.get());
      })
      .build());
   /** ScalingHealthClientProxy.getParticleSettings (0 = all), set by the client. */
   public static IntSupplier particleSettings = () -> 0;

   public ScalingHealth(IEventBus modBus) {
      Config.init();
      COMPONENTS.register(modBus);
      PARTICLES.register(modBus);
      TABS.register(modBus);
      ModPotions.POTIONS.register(modBus);
      ModBlocks.BLOCKS.register(modBus);
      ModItems.ITEMS.register(modBus);
      ModSounds.SOUNDS.register(modBus);
      ModEntities.ENTITIES.register(modBus);
      modBus.addListener(NetworkHandler::register);
      modBus.addListener(this::commonSetup);
      DifficultyHandler.INSTANCE.initDefaultEquipment();
      NeoForge.EVENT_BUS.register(new ScalingHealthCommonEvents());
      NeoForge.EVENT_BUS.register(new SHPlayerDataHandler.EventHandler());
      NeoForge.EVENT_BUS.register(DifficultyHandler.INSTANCE);
      NeoForge.EVENT_BUS.register(BlightHandler.INSTANCE);
      NeoForge.EVENT_BUS.register(PetEventHandler.INSTANCE);
      NeoForge.EVENT_BUS.register(DamageScaling.INSTANCE);
      NeoForge.EVENT_BUS.register(PlayerBonusRegenHandler.class);
      NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> {
         CommandScalingHealth.register(e.getDispatcher());
         CommandRecalculate.register(e.getDispatcher());
         net.silentchaos512.scalinghealth.command.TestCommands.register(e.getDispatcher());
      });
   }

   private void commonSetup(FMLCommonSetupEvent event) {
      event.enqueueWork(() -> {
         setMaxHealthCap(Config.MAX_HEALTH_CAP);
         DifficultyHandler.INSTANCE.initPotionMap();
         SHScoreCriteria.init();
      });
   }

   /** 1.12 Config.load: "Max Health Cap" written into RangedAttribute.maximumValue of MAX_HEALTH. */
   private static void setMaxHealthCap(int maxHealthCap) {
      try {
         LOGGER.info("Trying to change max health cap to {}", maxHealthCap);
         Field field = RangedAttribute.class.getDeclaredField("maxValue");
         field.setAccessible(true);
         field.setDouble(Attributes.MAX_HEALTH.value(), (double)maxHealthCap);
      } catch (Exception e) {
         LOGGER.warn("Failed to change max health cap", e);
      }
   }

   public static ItemStack withMeta(net.minecraft.world.item.Item item, int meta) {
      ItemStack stack = new ItemStack(item);
      stack.set(METADATA.get(), meta);
      return stack;
   }

   public static int getMetadata(ItemStack stack) {
      Integer m = stack.get(METADATA.get());
      return m == null ? 0 : m;
   }

   public static int getParticleSettings() {
      return particleSettings.getAsInt();
   }

   /**
    * proxy.spawnParticles: 1.12 only the client proxy made particles (in single player the server thread reached the client's particle
    * manager). Here the server sends them to the player who used the item; on the client they are added directly.
    */
   public static void spawnParticles(EnumModParticles type, float r, float g, float b, Level world, Player player, double x, double y, double z,
      double motionX, double motionY, double motionZ) {
      ColorParticleOption options = ColorParticleOption.create(PARTICLE.get(), r, g, b);
      if (world.isClientSide) {
         world.addParticle(options, x, y, z, motionX, motionY, motionZ);
      } else if (world instanceof ServerLevel server && player instanceof ServerPlayer sp) {
         server.sendParticles(sp, options, false, x, y, z, 0, motionX, motionY, motionZ, 1.0);
      }
   }

   /** proxy.playSoundOnClient: MessagePlaySound to that player. */
   public static void playSoundOnClient(Player player, SoundEvent sound, float volume, float pitch) {
      if (player instanceof ServerPlayer sp) {
         NetworkHandler.sendTo(new NetworkHandler.MessagePlaySound(sound, volume, pitch), sp);
      }
   }
}
