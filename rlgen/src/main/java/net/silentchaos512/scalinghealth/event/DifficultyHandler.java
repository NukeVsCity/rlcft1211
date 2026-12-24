package net.silentchaos512.scalinghealth.event;

import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.silentchaos512.scalinghealth.ScalingHealth;
import net.silentchaos512.scalinghealth.api.event.BlightSpawnEvent;
import net.silentchaos512.scalinghealth.config.Config;
import net.silentchaos512.scalinghealth.network.NetworkHandler;
import net.silentchaos512.scalinghealth.utils.Compat112;
import net.silentchaos512.scalinghealth.utils.EntityDifficultyChangeList;
import net.silentchaos512.scalinghealth.utils.EntityMatchList;
import net.silentchaos512.scalinghealth.utils.EquipmentTierMap;
import net.silentchaos512.scalinghealth.utils.MobPotionMap;
import net.silentchaos512.scalinghealth.utils.ModifierHandler;
import net.silentchaos512.scalinghealth.utils.SHPlayerDataHandler;
import net.silentchaos512.scalinghealth.world.ScalingHealthSavedData;

/**
 * 1.12 DifficultyHandler: every mob (EntityLiving) is processed on its first update after spawning: area difficulty, blight roll, extra
 * health (RLCraft: ADD, difficulty * 1 + up to 2 * difficulty more for hostiles, nothing for passives), extra damage (RLCraft: 0),
 * potions (RLCraft: chance 0). The difficulty is stored in the entity data "scalinghealth:difficulty" (short).
 */
public class DifficultyHandler {
   public static final String NBT_ENTITY_DIFFICULTY = "scalinghealth:difficulty";
   public static DifficultyHandler INSTANCE = new DifficultyHandler();
   private static int POTION_APPLY_TIME = 12000;
   private static final String[] POTION_DEFAULTS = new String[]{
      "minecraft:strength,30,1",
      "minecraft:speed,10,1",
      "minecraft:speed,50,2",
      "minecraft:fire_resistance,10,1",
      "minecraft:invisibility,25,1",
      "minecraft:resistance,30,1"
   };
   private int debugMobsProcessed;
   private int serverTicks;
   public MobPotionMap potionMap = new MobPotionMap();
   private final EquipmentSlot[] ORDERED_SLOTS = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   public EquipmentTierMap mapHelmets = new EquipmentTierMap(5, EquipmentSlot.HEAD);
   public EquipmentTierMap mapChestplates = new EquipmentTierMap(5, EquipmentSlot.CHEST);
   public EquipmentTierMap mapLeggings = new EquipmentTierMap(5, EquipmentSlot.LEGS);
   public EquipmentTierMap mapBoots = new EquipmentTierMap(5, EquipmentSlot.FEET);
   public EquipmentTierMap mapMainhands = new EquipmentTierMap(5, EquipmentSlot.MAINHAND);
   public EquipmentTierMap mapOffhands = new EquipmentTierMap(5, EquipmentSlot.OFFHAND);

   /** "Mob Potions" (RLCraft: the defaults) */
   public void initPotionMap() {
      this.potionMap.clear();
      for (String line : POTION_DEFAULTS) {
         String[] params = line.split(",");
         int index = -1;
         String id = "null";
         Holder<MobEffect> potion;
         int minDiff;
         int level;
         try {
            id = params[++index];
            potion = BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse(id)).orElseThrow(NullPointerException::new);
            minDiff = Integer.parseInt(params[++index]);
            level = Integer.parseInt(params[++index]);
         } catch (NumberFormatException e) {
            ScalingHealth.LOGGER.warn("Mob potion effects: could not parse parameter " + index + " as integer. Ignoring entire line: " + line);
            continue;
         } catch (NullPointerException e) {
            ScalingHealth.LOGGER.warn("Mob potion effects: potion \"" + id + "\" does not exist.");
            continue;
         }
         this.potionMap.put(potion, minDiff, level - 1);
      }
   }

   /** LivingUpdateEvent */
   @SubscribeEvent
   public void onMobSpawn(EntityTickEvent.Pre event) {
      if (event.getEntity() instanceof LivingEntity living && this.process(living)) {
         this.debugMobsProcessed++;
      }
   }

   private boolean process(LivingEntity entity) {
      if (!entity.level().isClientSide && !isProcessed(entity) && entity instanceof Mob) {
         boolean difficultyEnabled = Config.Difficulty.maxValue > 0.0F;
         if (difficultyEnabled && canIncreaseEntityHealth(entity) && !entityBlacklistedFromHealthIncrease(entity)) {
            boolean makeBlight = this.increaseEntityHealth(entity);
            if (makeBlight && !BlightHandler.isBlight(entity)) {
               this.makeEntityBlight((Mob)entity, ScalingHealth.random);
            }
            return true;
         }
         if (!difficultyEnabled && !entityBlacklistedFromBecomingBlight(entity)) {
            if (isAlwaysBlight(entity)) {
               this.makeEntityBlight((Mob)entity, ScalingHealth.random);
            } else if (Config.Mob.Blight.fixedBlightChance && ScalingHealth.random.nextDouble() < (double)Config.Mob.Blight.chanceMultiplier) {
               this.makeEntityBlight((Mob)entity, ScalingHealth.random);
            }
            entity.getPersistentData().putShort(NBT_ENTITY_DIFFICULTY, (short)-1);
            return true;
         }
      }
      return false;
   }

   public boolean recalculate(LivingEntity entity) {
      ModifierHandler.remove(entity, Attributes.ATTACK_DAMAGE, ModifierHandler.MODIFIER_ID_DAMAGE);
      ModifierHandler.remove(entity, Attributes.MAX_HEALTH, ModifierHandler.MODIFIER_ID_HEALTH);
      entity.getPersistentData().putShort(NBT_ENTITY_DIFFICULTY, (short)0);
      return this.process(entity);
   }

   private static boolean isProcessed(LivingEntity entity) {
      return entity.getPersistentData().getShort(NBT_ENTITY_DIFFICULTY) != 0;
   }

   private static boolean isAlwaysBlight(LivingEntity entity) {
      return Config.Mob.Blight.blightAlways && Config.Mob.Blight.blightAllList.matches(entity);
   }

   @SubscribeEvent
   public void onMobDeath(LivingDeathEvent event) {
      LivingEntity killed = event.getEntity();
      DamageSource source = event.getSource();
      if (source.getEntity() instanceof Player player) {
         EntityDifficultyChangeList.DifficultyChanges changes = Config.Difficulty.DIFFICULTY_PER_KILL_BY_MOB.get(killed);
         SHPlayerDataHandler.PlayerData data = SHPlayerDataHandler.get(player);
         if (data != null) {
            boolean isBlight = BlightHandler.isBlight(killed);
            float amount = isBlight ? changes.onBlightKill : changes.onStandardKill;
            if (Config.Debug.debugMode) {
               ScalingHealth.LOGGER.info("Killed " + (isBlight ? "Blight " : "") + killed.getName().getString() + ": difficulty " + (amount > 0.0F ? "+" : "") + amount);
            }
            data.incrementDifficulty((double)amount, true);
         }
      }
   }

   public static int debugGetMobsProcessed() {
      return INSTANCE.debugMobsProcessed;
   }

   private boolean increaseEntityHealth(LivingEntity entityLiving) {
      if (Config.Difficulty.maxValue <= 0.0F) {
         return false;
      }
      Level world = entityLiving.level();
      float difficulty = (float)Config.Difficulty.AREA_DIFFICULTY_MODE.getAreaDifficulty(world, entityLiving.blockPosition());
      float originalDifficulty = difficulty;
      float originalMaxHealth = entityLiving.getMaxHealth();
      Random rand = ScalingHealth.random;
      boolean isHostile = entityLiving instanceof Enemy;
      if (Config.Difficulty.DIFFICULTY_LUNAR_MULTIPLIERS_ENABLED && world.getDayTime() % 24000L > 12000L) {
         int moonPhase = world.getMoonPhase() % 8;
         difficulty *= Config.Difficulty.DIFFICULTY_LUNAR_MULTIPLIERS[moonPhase];
      }
      boolean makeBlight = false;
      if (!entityBlacklistedFromBecomingBlight(entityLiving)) {
         float chance = Config.Mob.Blight.fixedBlightChance
            ? Config.Mob.Blight.chanceMultiplier
            : difficulty / Config.Difficulty.maxValue * Config.Mob.Blight.chanceMultiplier;
         if (isAlwaysBlight(entityLiving) || rand.nextFloat() < chance) {
            makeBlight = true;
            difficulty *= Config.Mob.Blight.difficultyMultiplier;
         }
      }
      entityLiving.getPersistentData().putShort(NBT_ENTITY_DIFFICULTY, (short)((int)difficulty));
      float totalDifficulty = difficulty;
      float baseMaxHealth = (float)entityLiving.getAttribute(Attributes.MAX_HEALTH).getBaseValue();
      float healthMultiplier = isHostile ? Config.Mob.Health.hostileHealthMultiplier : Config.Mob.Health.peacefulHealthMultiplier;
      float genAddedHealth = difficulty * healthMultiplier;
      if (Config.Difficulty.statsConsumeDifficulty) {
         difficulty -= genAddedHealth;
      }
      if (difficulty > 0.0F) {
         float diffIncrease = 2.0F * healthMultiplier * difficulty * rand.nextFloat();
         if (Config.Difficulty.statsConsumeDifficulty) {
            difficulty -= diffIncrease;
         }
         genAddedHealth += diffIncrease;
      }
      float genAddedDamage = 0.0F;
      if (difficulty > 0.0F && !Config.Mob.damageBonusBlacklist.contains(entityLiving)) {
         float diffIncrease = difficulty * rand.nextFloat();
         genAddedDamage = diffIncrease * Config.Mob.damageMultiplier;
         if (Config.Mob.maxDamageBoost > 0.0F) {
            genAddedDamage = Mth.clamp(genAddedDamage, 0.0F, Config.Mob.maxDamageBoost);
         }
         if (Config.Difficulty.statsConsumeDifficulty) {
            difficulty -= genAddedDamage / Config.Mob.damageMultiplier;
         }
      }
      float potionChance = isHostile ? Config.Mob.hostilePotionChance : Config.Mob.passivePotionChance;
      if (difficulty > 0.0F && rand.nextFloat() < potionChance) {
         MobPotionMap.PotionEntry pot = this.potionMap.getRandom(rand, (int)difficulty);
         if (pot != null) {
            // 1.12: new PotionEffect(potion, POTION_APPLY_TIME), the entry's level is not used
            entityLiving.addEffect(new MobEffectInstance(pot.potion, POTION_APPLY_TIME));
         }
      }
      float healthScaleDiff = Math.max(0.0F, baseMaxHealth - 20.0F);
      switch (Config.Mob.Health.healthScalingMode) {
         case ADD:
            ModifierHandler.setMaxHealth(entityLiving, (double)(genAddedHealth + baseMaxHealth), 0);
            break;
         case MULTI: {
            float healthMulti = genAddedHealth / 20.0F;
            ModifierHandler.setMaxHealth(entityLiving, (double)(healthMulti + baseMaxHealth), 1);
            break;
         }
         case MULTI_HALF: {
            float healthMulti = genAddedHealth / (20.0F + healthScaleDiff * 0.5F);
            ModifierHandler.setMaxHealth(entityLiving, (double)(healthMulti + baseMaxHealth), 1);
            break;
         }
         case MULTI_QUARTER: {
            float healthMulti = genAddedHealth / (20.0F + healthScaleDiff * 0.75F);
            ModifierHandler.setMaxHealth(entityLiving, (double)(healthMulti + baseMaxHealth), 1);
            break;
         }
         default:
            ScalingHealth.LOGGER.fatal("Unknown mob health scaling mode: " + Config.Mob.Health.healthScalingMode.name());
      }
      ModifierHandler.addAttackDamage(entityLiving, (double)genAddedDamage, 0);
      if (entityLiving.getMaxHealth() != originalMaxHealth) {
         entityLiving.setHealth(entityLiving.getMaxHealth());
      }
      if (Config.Debug.debugMode && Config.Debug.logSpawns && originalDifficulty > 0.0F) {
         BlockPos pos = entityLiving.blockPosition();
         ScalingHealth.LOGGER.info(String.format("Spawn debug: %s (%d, %d, %d): Difficulty=%.2f, Health +%.2f, Damage +%.2f",
            entityLiving.getName().getString(), pos.getX(), pos.getY(), pos.getZ(), totalDifficulty, genAddedHealth, genAddedDamage));
      }
      return makeBlight;
   }

   private void makeEntityBlight(Mob entityLiving, Random rand) {
      BlightSpawnEvent.Pre event = new BlightSpawnEvent.Pre(entityLiving, entityLiving.level(), (float)entityLiving.getX(), (float)entityLiving.getY(),
         (float)entityLiving.getZ());
      if (!NeoForge.EVENT_BUS.post(event).isCanceled()) {
         BlightHandler.markBlight(entityLiving, true);
         BlightHandler.spawnBlightFire(entityLiving);
         BlightHandler.applyBlightPotionEffects(entityLiving);
         int commonTier = Config.BLIGHT_EQUIPMENT_HIGHEST_COMMON_TIER;
         int tier = rand.nextInt(1 + commonTier);
         for (int j = 0; j < 4 - commonTier; j++) {
            if (rand.nextFloat() < Config.BLIGHT_EQUIPMENT_TIER_UP_CHANCE) {
               tier++;
            }
         }
         tier = Mth.clamp(tier, 0, 4);
         float pieceChance = Config.BLIGHT_EQUIPMENT_ARMOR_PIECE_CHANCE;
         for (EquipmentSlot slot : this.ORDERED_SLOTS) {
            ItemStack oldEquipment = entityLiving.getItemBySlot(slot);
            if (slot != EquipmentSlot.HEAD && rand.nextFloat() > pieceChance) {
               break;
            }
            if (oldEquipment.isEmpty()) {
               ItemStack newEquipment = this.selectEquipmentForSlot(slot, tier);
               if (!newEquipment.isEmpty()) {
                  entityLiving.setItemSlot(slot, newEquipment);
               }
            }
         }
         // 1.12 quirk kept: hand items are given when the roll is ABOVE the chance
         pieceChance = Config.BLIGHT_EQUIPMENT_HAND_PIECE_CHANCE;
         if (rand.nextFloat() > pieceChance) {
            ItemStack oldEquipment = entityLiving.getMainHandItem();
            if (oldEquipment.isEmpty()) {
               ItemStack newEquipment = this.selectEquipmentForSlot(EquipmentSlot.MAINHAND, tier);
               if (!newEquipment.isEmpty()) {
                  entityLiving.setItemSlot(EquipmentSlot.MAINHAND, newEquipment);
               }
            }
            if (rand.nextFloat() > pieceChance) {
               oldEquipment = entityLiving.getOffhandItem();
               if (oldEquipment.isEmpty()) {
                  ItemStack newEquipment = this.selectEquipmentForSlot(EquipmentSlot.OFFHAND, tier);
                  if (!newEquipment.isEmpty()) {
                     entityLiving.setItemSlot(EquipmentSlot.OFFHAND, newEquipment);
                  }
               }
            }
         }
         // EnchantmentHelper.addRandomEnchantment(rand, stack, 30, false): enchanting table enchantments at level 30
         RandomSource enchantRand = RandomSource.create(rand.nextLong());
         var tableEnchants = entityLiving.level().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getTag(EnchantmentTags.IN_ENCHANTING_TABLE);
         for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = entityLiving.getItemBySlot(slot);
            if (!stack.isEmpty() && !stack.isEnchanted()) {
               EnchantmentHelper.enchantItem(enchantRand, stack, 30, entityLiving.level().registryAccess(), tableEnchants);
            }
         }
         if (Config.Mob.Blight.superchargeCreepers && entityLiving instanceof Creeper && entityLiving.level() instanceof ServerLevel server) {
            // onStruckByLightning(new EntityLightningBolt(world, x, y, z, true)): an effect-only bolt that is never spawned
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(server);
            if (bolt != null) {
               bolt.moveTo(entityLiving.getX(), entityLiving.getY(), entityLiving.getZ());
               bolt.setVisualOnly(true);
               entityLiving.thunderHit(server, bolt);
            }
            entityLiving.clearFire();
            entityLiving.heal(5.0F);
         }
         NetworkHandler.sendToAllAround(new NetworkHandler.MessageMarkBlight(entityLiving, true), entityLiving, 128.0);
         NeoForge.EVENT_BUS.post(new BlightSpawnEvent.Post(entityLiving, entityLiving.level(), (float)entityLiving.getX(), (float)entityLiving.getY(),
            (float)entityLiving.getZ()));
      }
   }

   private static boolean entityBlacklistedFromHealthIncrease(LivingEntity entityLiving) {
      if (entityLiving == null) {
         return true;
      }
      boolean isBoss = !Compat112.isNonBoss(entityLiving);
      boolean isHostile = entityLiving instanceof Enemy;
      boolean isPassive = !isHostile;
      if ((!isHostile || Config.Mob.Health.hostileHealthMultiplier != 0.0F && Config.Mob.Health.allowHostile)
         && (!isPassive || Config.Mob.Health.peacefulHealthMultiplier != 0.0F && Config.Mob.Health.allowPeaceful)
         && (!isBoss || Config.Mob.Health.hostileHealthMultiplier != 0.0F && Config.Mob.Health.allowBoss)) {
         EntityMatchList blacklist = Config.Mob.Health.mobBlacklist;
         List<Integer> dimBlacklist = Config.Mob.Health.dimensionBlacklist;
         return blacklist != null && dimBlacklist != null
            ? blacklist.contains(entityLiving) || dimBlacklist.contains(Compat112.dimension(entityLiving.level()))
            : false;
      }
      return true;
   }

   private static boolean canIncreaseEntityHealth(LivingEntity entity) {
      if (entity != null && !isProcessed(entity) && entity.level().getGameRules().getBoolean(ScalingHealth.GAME_RULE_DIFFICULTY)) {
         AttributeModifier modifier = entity.getAttribute(Attributes.MAX_HEALTH).getModifier(ModifierHandler.MODIFIER_ID_HEALTH);
         return entity.tickCount > 1 && (modifier == null || modifier.amount() == 0.0 || Double.isNaN(modifier.amount()));
      }
      return false;
   }

   private static boolean entityBlacklistedFromBecomingBlight(LivingEntity entityLiving) {
      if (entityLiving != null && !BlightHandler.isBlight(entityLiving)) {
         EntityMatchList blacklist = Config.Mob.Blight.blacklist;
         boolean isBoss = !Compat112.isNonBoss(entityLiving);
         boolean isHostile = entityLiving instanceof Enemy;
         boolean isPassive = !isHostile;
         return blacklist != null
            && (blacklist.contains(entityLiving)
               || isHostile && Config.Mob.Blight.blacklistHostiles
               || isPassive && Config.Mob.Blight.blacklistPassives
               || isBoss && Config.Mob.Blight.blacklistBosses);
      }
      return true;
   }

   /** WorldTickEvent: 1.12 did not check the phase, so this ran at START and END of every server world tick. */
   @SubscribeEvent
   public void onWorldTickPre(LevelTickEvent.Pre event) {
      this.onWorldTick(event.getLevel());
   }

   @SubscribeEvent
   public void onWorldTickPost(LevelTickEvent.Post event) {
      this.onWorldTick(event.getLevel());
   }

   private void onWorldTick(Level world) {
      if (!world.isClientSide && world.getGameTime() % 20L == 0L) {
         ScalingHealthSavedData data = ScalingHealthSavedData.get(world);
         data.difficulty = data.difficulty + (double)Config.Difficulty.perSecond;
         data.markDirty();
      }
   }

   public void initDefaultEquipment() {
      this.mapHelmets.put(new ItemStack(Items.LEATHER_HELMET), 0);
      this.mapHelmets.put(new ItemStack(Items.GOLDEN_HELMET), 1);
      this.mapHelmets.put(new ItemStack(Items.CHAINMAIL_HELMET), 2);
      this.mapHelmets.put(new ItemStack(Items.IRON_HELMET), 3);
      this.mapHelmets.put(new ItemStack(Items.DIAMOND_HELMET), 4);
      this.mapChestplates.put(new ItemStack(Items.LEATHER_CHESTPLATE), 0);
      this.mapChestplates.put(new ItemStack(Items.GOLDEN_CHESTPLATE), 1);
      this.mapChestplates.put(new ItemStack(Items.CHAINMAIL_CHESTPLATE), 2);
      this.mapChestplates.put(new ItemStack(Items.IRON_CHESTPLATE), 3);
      this.mapChestplates.put(new ItemStack(Items.DIAMOND_CHESTPLATE), 4);
      this.mapLeggings.put(new ItemStack(Items.LEATHER_LEGGINGS), 0);
      this.mapLeggings.put(new ItemStack(Items.GOLDEN_LEGGINGS), 1);
      this.mapLeggings.put(new ItemStack(Items.CHAINMAIL_LEGGINGS), 2);
      this.mapLeggings.put(new ItemStack(Items.IRON_LEGGINGS), 3);
      this.mapLeggings.put(new ItemStack(Items.DIAMOND_LEGGINGS), 4);
      this.mapBoots.put(new ItemStack(Items.LEATHER_BOOTS), 0);
      this.mapBoots.put(new ItemStack(Items.GOLDEN_BOOTS), 1);
      this.mapBoots.put(new ItemStack(Items.CHAINMAIL_BOOTS), 2);
      this.mapBoots.put(new ItemStack(Items.IRON_BOOTS), 3);
      this.mapBoots.put(new ItemStack(Items.DIAMOND_BOOTS), 4);
   }

   private ItemStack selectEquipmentForSlot(EquipmentSlot slot, int tier) {
      tier = Mth.clamp(tier, 0, 4);
      switch (slot) {
         case CHEST:
            return this.mapChestplates.getRandom(tier);
         case FEET:
            return this.mapBoots.getRandom(tier);
         case HEAD:
            return this.mapHelmets.getRandom(tier);
         case LEGS:
            return this.mapLeggings.getRandom(tier);
         case MAINHAND:
            return this.mapMainhands.getRandom(tier);
         case OFFHAND:
            return this.mapOffhands.getRandom(tier);
         default:
            return ItemStack.EMPTY;
      }
   }
}
