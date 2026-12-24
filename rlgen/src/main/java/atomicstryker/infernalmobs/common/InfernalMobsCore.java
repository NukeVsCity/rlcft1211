package atomicstryker.infernalmobs.common;

import atomicstryker.infernalmobs.common.mods.MM_1UP;
import atomicstryker.infernalmobs.common.mods.MM_Alchemist;
import atomicstryker.infernalmobs.common.mods.MM_Berserk;
import atomicstryker.infernalmobs.common.mods.MM_Blastoff;
import atomicstryker.infernalmobs.common.mods.MM_Bulwark;
import atomicstryker.infernalmobs.common.mods.MM_Choke;
import atomicstryker.infernalmobs.common.mods.MM_Cloaking;
import atomicstryker.infernalmobs.common.mods.MM_Darkness;
import atomicstryker.infernalmobs.common.mods.MM_Ender;
import atomicstryker.infernalmobs.common.mods.MM_Exhaust;
import atomicstryker.infernalmobs.common.mods.MM_Fiery;
import atomicstryker.infernalmobs.common.mods.MM_Ghastly;
import atomicstryker.infernalmobs.common.mods.MM_Gravity;
import atomicstryker.infernalmobs.common.mods.MM_Lifesteal;
import atomicstryker.infernalmobs.common.mods.MM_Ninja;
import atomicstryker.infernalmobs.common.mods.MM_Poisonous;
import atomicstryker.infernalmobs.common.mods.MM_Quicksand;
import atomicstryker.infernalmobs.common.mods.MM_Regen;
import atomicstryker.infernalmobs.common.mods.MM_Rust;
import atomicstryker.infernalmobs.common.mods.MM_Sapper;
import atomicstryker.infernalmobs.common.mods.MM_Sprint;
import atomicstryker.infernalmobs.common.mods.MM_Sticky;
import atomicstryker.infernalmobs.common.mods.MM_Storm;
import atomicstryker.infernalmobs.common.mods.MM_Vengeance;
import atomicstryker.infernalmobs.common.mods.MM_Weakness;
import atomicstryker.infernalmobs.common.mods.MM_Webber;
import atomicstryker.infernalmobs.common.mods.MM_Wither;
import atomicstryker.infernalmobs.common.network.NetworkHelper;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Infernal Mobs 1.7.6 (the jar RLCraft 2.9.3 ships) ported from the 1.12 code with RLCraft's infernalmobs.cfg (eliteRarity 20,
 * ultraRarity 10, infernoRarity 5, Regen disabled, its drop lists). 1.12 quirks kept: the server never raises an infernal's health
 * (MobModifier.getActualHealth only hacks it when called on the server, and only the client overlay calls it), so only 1UP and LifeSteal
 * change max health; the anti mob farm damage map never fills (Tuple has no equals/hashCode); getMobClassMaxHealth/entity lists use
 * 1.12 class names (see {@link LegacyNames}).
 */
@Mod(InfernalMobsCore.MODID)
public class InfernalMobsCore {
   public static final String MODID = "infernalmobs";
   public static final Logger LOGGER = LogManager.getLogger("InfernalMobs");
   private static InfernalMobsCore instance;
   public static ISidedProxy proxy;

   private final long existCheckDelay = 5000L;
   private long nextExistCheckTime;
   private final ArrayList<ItemStack> dropIdListElite = new ArrayList<>();
   private final ArrayList<ItemStack> dropIdListUltra = new ArrayList<>();
   private final ArrayList<ItemStack> dropIdListInfernal = new ArrayList<>();
   private final HashMap<String, Boolean> classesAllowedMap = new HashMap<>();
   private final HashMap<String, Boolean> classesForcedMap = new HashMap<>();
   private final HashMap<String, Float> classesHealthMap = new HashMap<>();
   private boolean useSimpleEntityClassNames;
   private boolean disableHealthBar;
   private double modHealthFactor;
   private Entity infCheckA;
   private Entity infCheckB;
   private final ArrayList<String> dimensionBlackList = new ArrayList<>();
   private ArrayList<Supplier<MobModifier>> mobMods;
   private ArrayList<java.util.function.Function<MobModifier, MobModifier>> mobModsChained;
   private ArrayList<Class<? extends MobModifier>> mobModClasses;
   private int eliteRarity;
   private int ultraRarity;
   private int infernoRarity;
   public LegacyConfig config;
   private double maxDamage;
   private ArrayList<Holder<Enchantment>> enchantmentList;
   private final HashMap<String, Long> modifiedPlayerTimes = new HashMap<>();
   private boolean itemListsParsed;

   public InfernalMobsCore(IEventBus modBus) {
      instance = this;
      // preInit
      this.nextExistCheckTime = System.currentTimeMillis();
      this.config = new LegacyConfig("/infernalmobs/infernalmobs.cfg");
      this.loadMods();
      proxy = FMLEnvironment.dist == Dist.CLIENT ? atomicstryker.infernalmobs.client.InfernalMobsClient.create() : new InfernalMobsServer();
      proxy.preInit();
      NeoForge.EVENT_BUS.register(this);
      modBus.addListener(NetworkHelper::register);
      // load
      NeoForge.EVENT_BUS.register(new EntityEventHandler());
      NeoForge.EVENT_BUS.register(new SaveEventHandler());
      proxy.load();
      // postInit
      this.loadConfig();
      LOGGER.info("InfernalMobsCore load() completed! Modifiers ready: {}", this.mobMods.size());
   }

   public static InfernalMobsCore instance() {
      return instance;
   }

   public String getNBTTag() {
      return "InfernalMobsMod";
   }

   @SubscribeEvent
   public void serverStarted(RegisterCommandsEvent evt) {
      InfernalCommandFindEntityClass.register(evt.getDispatcher());
      InfernalCommandSpawnInfernal.register(evt.getDispatcher());
      if (Boolean.getBoolean("infernalmobs.testcommands")) {
         InfernalTestCommand.register(evt.getDispatcher());
      }
   }

   @SubscribeEvent
   public void onServerStarting(ServerStartingEvent evt) {
      // 1.12 parsed the drop lists in postInit, when every item was registered
      if (!this.itemListsParsed) {
         this.itemListsParsed = true;
         this.parseItemsForList(this.config.getString("general", "droppedItemIDsElite",
            "iron_shovel,iron_pickaxe,iron_axe,iron_sword,iron_hoe,chainmail_helmet,chainmail_chestplate,chainmail_leggings,chainmail_boots,iron_helmet,iron_chestplate,iron_leggings,iron_boots,cookie-0-6"),
            this.dropIdListElite);
         this.parseItemsForList(this.config.getString("general", "droppedItemIDsUltra",
            "bow,iron_hoe,chainmail_helmet,chainmail_chestplate,chainmail_leggings,chainmail_boots,iron_helmet,iron_chestplate,iron_leggings,iron_boots,golden_helmet,golden_chestplate,golden_leggings,golden_boots,golden_apple,blaze_powder-0-3,enchanted_book"),
            this.dropIdListUltra);
         this.parseItemsForList(this.config.getString("general", "droppedItemIDsInfernal",
            "diamond-0-3,diamond_sword,diamond_shovel,diamond_pickaxe,diamond_axe,diamond_hoe,chainmail_helmet,chainmail_chestplate,chainmail_leggings,chainmail_boots,diamond_helmet,diamond_chestplate,diamond_leggings,diamond_boots,ender_pearl,enchanted_book"),
            this.dropIdListInfernal);
         LOGGER.info("Infernal drop lists: {} elite, {} ultra, {} infernal items", this.dropIdListElite.size(), this.dropIdListUltra.size(),
            this.dropIdListInfernal.size());
      }
   }

   private void addMod(Class<? extends MobModifier> c, Supplier<MobModifier> plain, java.util.function.Function<MobModifier, MobModifier> chained) {
      if (this.config.getBoolean("general", c.getSimpleName() + " enabled", true)) {
         this.mobModClasses.add(c);
         this.mobMods.add(plain);
         this.mobModsChained.add(chained);
      }
   }

   private void loadMods() {
      this.mobMods = new ArrayList<>();
      this.mobModsChained = new ArrayList<>();
      this.mobModClasses = new ArrayList<>();
      this.addMod(MM_1UP.class, MM_1UP::new, MM_1UP::new);
      this.addMod(MM_Alchemist.class, MM_Alchemist::new, MM_Alchemist::new);
      this.addMod(MM_Berserk.class, MM_Berserk::new, MM_Berserk::new);
      this.addMod(MM_Blastoff.class, MM_Blastoff::new, MM_Blastoff::new);
      this.addMod(MM_Bulwark.class, MM_Bulwark::new, MM_Bulwark::new);
      this.addMod(MM_Choke.class, MM_Choke::new, MM_Choke::new);
      this.addMod(MM_Cloaking.class, MM_Cloaking::new, MM_Cloaking::new);
      this.addMod(MM_Darkness.class, MM_Darkness::new, MM_Darkness::new);
      this.addMod(MM_Ender.class, MM_Ender::new, MM_Ender::new);
      this.addMod(MM_Exhaust.class, MM_Exhaust::new, MM_Exhaust::new);
      this.addMod(MM_Fiery.class, MM_Fiery::new, MM_Fiery::new);
      this.addMod(MM_Ghastly.class, MM_Ghastly::new, MM_Ghastly::new);
      this.addMod(MM_Gravity.class, MM_Gravity::new, MM_Gravity::new);
      this.addMod(MM_Lifesteal.class, MM_Lifesteal::new, MM_Lifesteal::new);
      this.addMod(MM_Ninja.class, MM_Ninja::new, MM_Ninja::new);
      this.addMod(MM_Poisonous.class, MM_Poisonous::new, MM_Poisonous::new);
      this.addMod(MM_Quicksand.class, MM_Quicksand::new, MM_Quicksand::new);
      this.addMod(MM_Regen.class, MM_Regen::new, MM_Regen::new);
      this.addMod(MM_Rust.class, MM_Rust::new, MM_Rust::new);
      this.addMod(MM_Sapper.class, MM_Sapper::new, MM_Sapper::new);
      this.addMod(MM_Sprint.class, MM_Sprint::new, MM_Sprint::new);
      this.addMod(MM_Sticky.class, MM_Sticky::new, MM_Sticky::new);
      this.addMod(MM_Storm.class, MM_Storm::new, MM_Storm::new);
      this.addMod(MM_Vengeance.class, MM_Vengeance::new, MM_Vengeance::new);
      this.addMod(MM_Weakness.class, MM_Weakness::new, MM_Weakness::new);
      this.addMod(MM_Webber.class, MM_Webber::new, MM_Webber::new);
      this.addMod(MM_Wither.class, MM_Wither::new, MM_Wither::new);
   }

   private void loadConfig() {
      this.eliteRarity = Integer.parseInt(this.config.getString("general", "eliteRarity", "15").trim());
      this.ultraRarity = Integer.parseInt(this.config.getString("general", "ultraRarity", "7").trim());
      this.infernoRarity = Integer.parseInt(this.config.getString("general", "infernoRarity", "7").trim());
      this.useSimpleEntityClassNames = this.config.getBoolean("general", "useSimpleEntityClassnames", true);
      this.disableHealthBar = this.config.getBoolean("general", "disableGUIoverlay", false);
      this.modHealthFactor = this.config.getDouble("general", "mobHealthFactor", 1.0);
      this.maxDamage = this.config.getDouble("general", "maxOneShotDamage", 10.0);
      this.parseIDsForList(this.config.getString("general", "dimensionIDBlackList", ""), this.dimensionBlackList);
   }

   /** 1.12 dimension ids: 0 overworld, -1 nether, 1 end; other ids are kept as written */
   private void parseIDsForList(String dimensionIDs, ArrayList<String> list) {
      dimensionIDs = dimensionIDs.trim();
      for (String s : dimensionIDs.split(",")) {
         String t = s.trim();
         if (s.length() != 0) {
            try {
               int id = Integer.parseInt(t);
               list.add(id == 0 ? "minecraft:overworld" : id == -1 ? "minecraft:the_nether" : id == 1 ? "minecraft:the_end" : t);
               LOGGER.info(String.format("DimensionID %d is now Blacklisted for InfernalMobs spawn", id));
            } catch (Exception e) {
               LOGGER.error(String.format("Configured DimensionID %s is not an integer! All values must be numeric. Ignoring entry", t));
            }
         }
      }
   }

   private void parseItemsForList(String itemIDs, ArrayList<ItemStack> list) {
      Random rand = new Random();
      itemIDs = itemIDs.trim();
      for (String s : itemIDs.split(",")) {
         String[] meta = s.split("-");
         Item item = this.parseOrFind(meta[0]);
         if (item != null) {
            int stackSize = meta.length > 2 ? Integer.parseInt(meta[2]) : 1;
            int randomizer = meta.length > 3 ? Integer.parseInt(meta[3]) + 1 : 1;
            if (randomizer < 1) {
               randomizer = 1;
            }
            // the stack size randomizer is rolled once, here, like 1.12 (metadata has no 1.21 meaning for these items)
            list.add(new ItemStack(item, stackSize + rand.nextInt(randomizer)));
         } else {
            LOGGER.info("Infernal drop item {} does not exist, skipped like 1.12 did for missing mods", meta[0]);
         }
      }
   }

   private Item parseOrFind(String s) {
      ResourceLocation rl = ResourceLocation.tryParse(s.trim());
      if (rl == null) {
         return null;
      }
      Item item = BuiltInRegistries.ITEM.getOptional(rl).orElse(null);
      if (item != null && item != Items.AIR) {
         return item;
      }
      Block block = BuiltInRegistries.BLOCK.getOptional(rl).orElse(Blocks.AIR);
      return block != Blocks.AIR && block.asItem() != Items.AIR ? block.asItem() : null;
   }

   public void processEntitySpawn(LivingEntity entity) {
      if (!entity.level().isClientSide
         && !getIsRareEntity(entity)
         && this.isClassAllowed(entity)
         && (instance.checkEntityClassForced(entity) || ((Level)entity.level()).random.nextInt(this.eliteRarity) == 0)) {
         try {
            if (!this.dimensionBlackList.contains(entity.level().dimension().location().toString())) {
               MobModifier mod = instance.createMobModifiers(entity);
               if (mod != null) {
                  proxy.getRareMobs().put(entity, mod);
                  mod.onSpawningComplete(entity);
               }
            }
         } catch (Exception e) {
            LOGGER.error("processEntitySpawn() threw an exception", e);
         }
      }
   }

   /** 1.12: (EntityMob || IMob) && !IEntityOwnable */
   private boolean isClassAllowed(LivingEntity entity) {
      if (entity instanceof Monster || entity instanceof Enemy) {
         if (entity instanceof OwnableEntity) {
            return false;
         }
         return instance.checkEntityClassAllowed(entity);
      }
      return false;
   }

   private String getEntityNameSafe(Entity entity) {
      return LegacyNames.entityString(entity);
   }

   public String configName(LivingEntity entity) {
      return this.useSimpleEntityClassNames ? LegacyNames.simpleClassName(entity) : this.getEntityNameSafe(entity);
   }

   private boolean checkEntityClassAllowed(LivingEntity entity) {
      String entName = this.configName(entity);
      return this.classesAllowedMap.computeIfAbsent(entName, n -> this.config.getBoolean("permittedentities", n, true));
   }

   private boolean checkEntityClassForced(LivingEntity entity) {
      String entName = this.configName(entity);
      return this.classesForcedMap.computeIfAbsent(entName, n -> this.config.getBoolean("entitiesalwaysinfernal", n, false));
   }

   public float getMobClassMaxHealth(LivingEntity entity) {
      String entName = this.configName(entity);
      Float f = this.classesHealthMap.get(entName);
      if (f != null) {
         return f;
      }
      float result = (float)this.config.getDouble("entitybasehealth", entName, entity.getMaxHealth());
      this.classesHealthMap.put(entName, result);
      return result;
   }

   public void setEntityHealthPastMax(LivingEntity entity, float amount) {
      entity.getAttribute(Attributes.MAX_HEALTH).setBaseValue(amount);
      entity.setHealth(amount);
      instance.sendHealthPacket(entity);
   }

   private MobModifier createMobModifiers(LivingEntity entity) {
      RandomSource rand = entity.level().random;
      int number = 2 + rand.nextInt(3);
      ArrayList<Integer> possibleMods = Lists.newArrayList();
      for (int i = 0; i < this.mobMods.size(); i++) {
         possibleMods.add(i);
      }
      if (rand.nextInt(this.ultraRarity) == 0) {
         number += 3 + rand.nextInt(2);
         if (rand.nextInt(this.infernoRarity) == 0) {
            number += 3 + rand.nextInt(2);
         }
      }

      MobModifier lastMod = null;
      while (number > 0 && !possibleMods.isEmpty()) {
         int index = rand.nextInt(possibleMods.size());
         int modIndex = possibleMods.get(index);
         MobModifier nextMod = lastMod == null ? this.mobMods.get(modIndex).get() : this.mobModsChained.get(modIndex).apply(lastMod);

         boolean allowed = true;
         if (nextMod.getBlackListMobClasses() != null) {
            for (Class<?> cl : nextMod.getBlackListMobClasses()) {
               // 1.12: entity.getClass().isAssignableFrom(cl), i.e. the mob's class is the listed class or one of its superclasses
               if (entity.getClass().isAssignableFrom(cl)) {
                  allowed = false;
                  break;
               }
            }
         }

         // 1.12 checks the banned classes of the previous chain head against that same chain
         if (lastMod != null && lastMod.getModsNotToMixWith() != null) {
            for (Class<?> cl : lastMod.getModsNotToMixWith()) {
               if (lastMod.containsModifierClass(cl)) {
                  allowed = false;
                  break;
               }
            }
         }

         possibleMods.remove(index);
         if (allowed) {
            lastMod = nextMod;
            number--;
         }
      }
      return lastMod;
   }

   public void addEntityModifiersByString(LivingEntity entity, String savedMods) {
      if (!getIsRareEntity(entity)) {
         MobModifier mod = this.stringToMobModifiers(savedMods);
         if (mod != null) {
            proxy.getRareMobs().put(entity, mod);
            mod.onSpawningComplete(entity);
            mod.setHealthAlreadyHacked(entity);
         } else {
            LOGGER.error("Infernal Mobs error, could not instantiate modifier {}", savedMods);
         }
      }
   }

   private MobModifier stringToMobModifiers(String buffer) {
      MobModifier lastMod = null;
      String[] tokens = buffer.split("\\s");
      for (int j = tokens.length - 1; j >= 0; j--) {
         String modName = tokens[j];
         for (int i = 0; i < this.mobMods.size(); i++) {
            MobModifier nextMod = lastMod == null ? this.mobMods.get(i).get() : this.mobModsChained.get(i).apply(lastMod);
            if (nextMod.getModName().equals(modName)) {
               lastMod = nextMod;
               break;
            }
         }
      }
      return lastMod;
   }

   public static MobModifier getMobModifiers(LivingEntity ent) {
      return proxy.getRareMobs().get(ent);
   }

   public static boolean getIsRareEntity(LivingEntity ent) {
      return proxy.getRareMobs().containsKey(ent);
   }

   public static void removeEntFromElites(LivingEntity entity) {
      proxy.getRareMobs().remove(entity);
   }

   public void addRemoteEntityModifiers(Level world, int entID, String mods) {
      Entity ent = world.getEntity(entID);
      if (ent instanceof LivingEntity living) {
         this.addEntityModifiersByString(living, mods);
      }
   }

   public void dropLootForEnt(LivingEntity mob, MobModifier mods) {
      int xpValue = 25;
      while (xpValue > 0) {
         int xpDrop = ExperienceOrb.getExperienceValue(xpValue);
         xpValue -= xpDrop;
         mob.level().addFreshEntity(new ExperienceOrb(mob.level(), mob.getX(), mob.getY(), mob.getZ(), xpDrop));
      }
      this.dropRandomEnchantedItems(mob, mods);
   }

   private void dropRandomEnchantedItems(LivingEntity mob, MobModifier mods) {
      int modStr = mods.getModSize();
      int prefix = modStr <= 5 ? 0 : (modStr <= 10 ? 1 : 2);
      while (modStr > 0) {
         ItemStack itemStack = this.getRandomItem(mob, prefix);
         if (itemStack != null) {
            Item item = itemStack.getItem();
            if (item instanceof EnchantedBookItem) {
               itemStack = EnchantedBookItem.createForEnchantment(this.getRandomEnchantment(mob.level(), mob.getRandom()));
            } else {
               int usedStr = modStr - 5 > 0 ? 5 : modStr;
               this.enchantRandomly(mob.level(), mob.level().random, itemStack, item.getEnchantmentValue(itemStack), usedStr);
            }
            mob.level().addFreshEntity(new ItemEntity(mob.level(), mob.getX(), mob.getY(), mob.getZ(), itemStack));
            modStr -= 5;
         } else {
            modStr--;
         }
      }
   }

   private EnchantmentInstance getRandomEnchantment(Level level, RandomSource rand) {
      Registry<Enchantment> reg = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
      if (this.enchantmentList == null) {
         this.enchantmentList = new ArrayList<>();
         reg.holders().forEach(this.enchantmentList::add);
      }
      Holder<Enchantment> e = this.enchantmentList.get(rand.nextInt(this.enchantmentList.size()));
      int min = e.value().getMinLevel();
      int range = e.value().getMaxLevel() - min;
      int lvl = min + rand.nextInt(range + 1);
      return new EnchantmentInstance(e, lvl);
   }

   /** 1.12 passes the item's enchantability as the enchanting level of buildEnchantmentList (treasure allowed) */
   private void enchantRandomly(Level level, RandomSource rand, ItemStack itemStack, int itemEnchantability, int modStr) {
      int remainStr = (modStr + 1) / 2;
      Registry<Enchantment> reg = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
      List<EnchantmentInstance> enchantments = EnchantmentHelper.selectEnchantment(rand, itemStack, itemEnchantability,
         reg.holders().map(h -> (Holder<Enchantment>)h));
      Iterator<EnchantmentInstance> iter = enchantments.iterator();
      while (iter.hasNext() && remainStr > 0) {
         remainStr--;
         EnchantmentInstance eData = iter.next();
         itemStack.enchant(eData.enchantment, eData.level);
      }
   }

   private ItemStack getRandomItem(LivingEntity mob, int prefix) {
      ArrayList<ItemStack> list = prefix == 0 ? instance.dropIdListElite : (prefix == 1 ? instance.dropIdListUltra : instance.dropIdListInfernal);
      return list.size() > 0 ? list.get(mob.level().random.nextInt(list.size())).copy() : null;
   }

   public void sendPacketToPlayer(CustomPacketPayload payload, ServerPlayer player) {
      PacketDistributor.sendToPlayer(player, payload);
   }

   public void sendVelocityPacket(ServerPlayer target, float xVel, float yVel, float zVel) {
      if (this.getIsEntityAllowedTarget(target)) {
         this.sendPacketToPlayer(new NetworkHelper.VelocityPacket(xVel, yVel, zVel), target);
      }
   }

   public void sendKnockBackPacket(ServerPlayer target, float xVel, float zVel) {
      if (this.getIsEntityAllowedTarget(target)) {
         this.sendPacketToPlayer(new NetworkHelper.KnockBackPacket(xVel, zVel), target);
      }
   }

   public void sendHealthPacket(LivingEntity mob) {
      if (mob.level() instanceof ServerLevel level) {
         PacketDistributor.sendToPlayersNear(level, null, mob.getX(), mob.getY(), mob.getZ(), 32.0,
            new NetworkHelper.HealthPacket("", mob.getId(), mob.getHealth(), mob.getMaxHealth()));
      }
   }

   public void sendAirPacket(ServerPlayer target, int lastAir) {
      if (this.getIsEntityAllowedTarget(target)) {
         this.sendPacketToPlayer(new NetworkHelper.AirPacket(lastAir), target);
      }
   }

   /** 1.12 WorldTickEvent (both phases) */
   @SubscribeEvent
   public void onTick(LevelTickEvent.Pre tick) {
      this.worldTick(tick.getLevel());
   }

   @SubscribeEvent
   public void onTick(LevelTickEvent.Post tick) {
      this.worldTick(tick.getLevel());
   }

   private void worldTick(Level world) {
      if (System.currentTimeMillis() > this.nextExistCheckTime) {
         this.nextExistCheckTime = System.currentTimeMillis() + this.existCheckDelay;
         Map<LivingEntity, MobModifier> mobsmap = proxy.getRareMobs();
         mobsmap.keySet().stream().filter(mob -> mob.isRemoved() || mob.level().getEntity(mob.getId()) != mob).forEach(InfernalMobsCore::removeEntFromElites);
         this.resetModifiedPlayerEntitiesAsNeeded(world);
      }
      if (!world.isClientSide) {
         this.infCheckA = null;
         this.infCheckB = null;
      }
   }

   private void resetModifiedPlayerEntitiesAsNeeded(Level world) {
      Iterator<Entry<String, Long>> iterator = this.modifiedPlayerTimes.entrySet().iterator();
      while (iterator.hasNext()) {
         Entry<String, Long> entry = iterator.next();
         if (System.currentTimeMillis() > entry.getValue() + 10000L) {
            String username = entry.getKey();
            for (Player player : world.players()) {
               if (player.getName().getString().equals(username)) {
                  for (Supplier<MobModifier> c : this.mobMods) {
                     c.get().resetModifiedVictim(player);
                  }
               }
            }
            iterator.remove();
         }
      }
   }

   public boolean getIsHealthBarDisabled() {
      return this.disableHealthBar;
   }

   public double getMobModHealthFactor() {
      return this.modHealthFactor;
   }

   public float getLimitedDamage(float test) {
      return (float)Math.min(test, this.maxDamage);
   }

   public boolean getIsEntityAllowedTarget(Entity entity) {
      return !(entity instanceof FakePlayer);
   }

   public boolean isInfiniteLoop(LivingEntity mob, Entity entity) {
      if ((mob != this.infCheckA || entity != this.infCheckB) && (mob != this.infCheckB || entity != this.infCheckA)) {
         this.infCheckA = mob;
         this.infCheckB = entity;
         return false;
      }
      return true;
   }

   public HashMap<String, Long> getModifiedPlayerTimes() {
      return this.modifiedPlayerTimes;
   }

   /** the enabled modifier classes, in 1.12 registration order (for /spawninfernal and tests) */
   public List<Class<? extends MobModifier>> getModClasses() {
      return this.mobModClasses;
   }
}
