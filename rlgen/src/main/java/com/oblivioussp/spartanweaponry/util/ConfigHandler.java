package com.oblivioussp.spartanweaponry.util;

import java.util.Arrays;
import java.util.List;

/**
 * 1.12 ConfigHandler with the values of RLCraft 2.9.3's config/spartanweaponry.cfg hard coded (keys the cfg does not list keep the
 * 1.5.3 defaults). Disabled in RLCraft: parrying dagger. Modded materials: only the ones RLCraft has ingots for (bronze and steel from
 * Varied Commodities, silver from Ice and Fire; see ItemRegistrySW).
 */
public final class ConfigHandler {
   private ConfigHandler() {
   }

   // materials
   public static float damageMaterialCopper = 1.5F;
   public static float damageMaterialTin = 1.75F;
   public static float damageMaterialBronze = 2.0F;
   public static float damageMaterialSteel = 2.5F;
   public static float damageMaterialSilver = 1.5F;
   public static float damageMaterialInvar = 2.2F;
   public static float damageMaterialPlatinum = 3.5F;
   public static float damageMaterialElectrum = 2.0F;
   public static float damageMaterialNickel = 2.0F;
   public static float damageMaterialLead = 2.0F;
   public static int durabilityMaterialCopper = 200;
   public static int durabilityMaterialTin = 180;
   public static int durabilityMaterialBronze = 200;
   public static int durabilityMaterialSteel = 480;
   public static int durabilityMaterialSilver = 460;
   public static int durabilityMaterialInvar = 440;
   public static int durabilityMaterialPlatinum = 1024;
   public static int durabilityMaterialElectrum = 180;
   public static int durabilityMaterialNickel = 200;
   public static int durabilityMaterialLead = 240;
   public static int materialPrimaryColourBronze = 11758858;
   public static int materialSecondaryColourBronze = 13407798;
   public static int materialPrimaryColourSteel = 8750469;
   public static int materialSecondaryColourSteel = 12500670;
   public static int materialPrimaryColourSilver = 13487600;
   public static int materialSecondaryColourSilver = 16777215;

   // weapons (RLCraft cfg)
   public static float speedDagger = 2.5F, damageBaseDagger = 2.0F, damageMultiplierDagger = 0.5F;
   public static boolean disableParryingDagger = true;
   public static float speedParryingDagger = 2.5F, damageBaseParryingDagger = 2.0F, damageMultiplierParryingDagger = 0.5F;
   public static float speedLongsword = 1.3F, damageBaseLongsword = 7.5F, damageMultiplierLongsword = 1.5F;
   public static float speedKatana = 2.0F, damageBaseKatana = 4.5F, damageMultiplierKatana = 0.5F;
   public static float speedSaber = 1.6F, damageBaseSaber = 3.0F, damageMultiplierSaber = 0.5F;
   public static float speedRapier = 2.4F, damageBaseRapier = 1.5F, damageMultiplierRapier = 0.5F;
   public static float speedGreatsword = 1.2F, damageBaseGreatsword = 4.5F, damageMultiplierGreatsword = 1.5F;
   public static float speedCaestus = 3.5F, damageBaseCaestus = 2.0F, damageMultiplierCaestus = 1.0F;
   public static float speedClub = 1.3F, damageBaseClub = 4.0F, damageMultiplierClub = 1.0F;
   public static float speedHammer = 0.9F, damageBaseHammer = 7.5F, damageMultiplierHammer = 0.5F;
   public static float speedWarhammer = 1.1F, damageBaseWarhammer = 6.0F, damageMultiplierWarhammer = 1.5F;
   public static float speedSpear = 1.3F, damageBaseSpear = 5.0F, damageMultiplierSpear = 0.75F;
   public static float speedHalberd = 1.2F, damageBaseHalberd = 7.5F, damageMultiplierHalberd = 1.5F;
   public static float speedPike = 1.4F, damageBasePike = 5.0F, damageMultiplierPike = 1.5F;
   public static float speedLance = 1.0F, damageBaseLance = 2.0F, damageMultiplierLance = 1.0F;
   public static float speedBattleaxe = 1.1F, damageBaseBattleaxe = 7.0F, damageMultiplierBattleaxe = 2.0F;
   public static float speedMace = 1.2F, damageBaseMace = 3.0F, damageMultiplierMace = 1.5F;
   public static float speedGlaive = 1.0F, damageBaseGlaive = 5.0F, damageMultiplierGlaive = 2.0F;
   public static float speedQuarterstaff = 2.0F, damageBaseQuarterstaff = 5.5F, damageMultiplierQuarterstaff = 0.5F;

   // longbow
   public static float multiplierLongbow = 1.1F;
   public static float materialSpeedModifierLongbow = 0.05F;
   public static int materialDrawModifierLongbow = 1;

   // crossbow
   public static int crossbowTicksToLoad = 20;
   public static int crossbowTicksCooldown = 8;
   public static float crossbowBaseBoltSpeed = 1.5F;
   public static float crossbowMaterialBoltSpeedModifier = 0.05F;
   public static int crossbowMaterialLoadModifier = 1;
   public static int crossbowMaterialAimModifier = 1;
   public static float boltBaseDamage = 2.0F;
   public static float boltRangeMultiplier = 1.25F;
   public static float boltArmorPiercingFactor = 0.25F;
   public static float boltDiamondBaseDamage = 6.0F;
   public static float boltDiamondRangeMultiplier = 0.75F;
   public static float boltDiamondArmorPiercingFactor = 0.5F;
   public static List<String> enchantmentWhitelistCrossbow = Arrays.asList("minecraft:power", "minecraft:punch", "minecraft:flame", "minecraft:infinity",
      "somanyenchantments:advancedpower", "somanyenchantments:advancedpunch", "somanyenchantments:lfl", "somanyenchantments:afl", "somanyenchantments:sfl",
      "mujmajnkraftsbettersurvival:range", "somanyenchantments:rune_armorpiercing", "mujmajnkraftsbettersurvival:blast", "somanyenchantments:pulling",
      "somanyenchantments:adept", "somanyenchantments:powerless");

   // throwing weapons
   public static float meleeSpeedThrowingKnife = 2.5F, damageBaseThrowingKnife = 1.5F, damageMultiplierThrowingKnife = 1.0F;
   public static int chargeTicksThrowingKnife = 5;
   public static float meleeSpeedThrowingAxe = 0.9F, damageBaseThrowingAxe = 2.0F, damageMultiplierThrowingAxe = 2.0F;
   public static int chargeTicksThrowingAxe = 8;
   public static float meleeSpeedJavelin = 1.2F, damageBaseJavelin = 1.0F, damageMultiplierJavelin = 2.0F;
   public static int chargeTicksJavelin = 10;
   public static float meleeSpeedBoomerang = 1.4F, damageBaseBoomerang = 4.0F, damageMultiplierBoomerang = 1.5F;
   public static int chargeTicksBoomerang = 5;

   // arrows
   public static List<String> quiverBowBlacklist = Arrays.asList("botania:crystalbow", "ebwizardry:spectral_bow");
   public static float baseDamageArrowWood = 1.0F;
   public static float rangeMultiplierArrowWood = 0.75F;
   public static float baseDamageArrowIron = 2.0F;
   public static float rangeMultiplierArrowIron = 1.25F;
   public static float baseDamageArrowDiamond = 6.0F;
   public static float rangeMultiplierArrowDiamond = 0.75F;
   public static float explosionStrengthArrowExplosive = 2.0F;
   public static float rangeMultiplierArrowExplosive = 1.0F;

   // explosives
   public static boolean enableTerrainDamage = true;
   public static float explosionStrengthDynamite = 2.0F;
   public static int fuseTicksDynamite = 60;

   // weapon_properties
   public static float damageBonusChestMultiplier = 1.5F;
   public static float damageBonusRidingMultiplier = 3.0F;
   public static boolean damageBonusRidingCheckSpeed = true;
   public static float damageBonusRidingSpeedMax = 1.0F;
   public static float damageBonusThrowMultiplier = 2.0F;
   public static float damageBonusThrowJavelinMultiplier = 3.0F;
   public static float damageBonusUnarmoredMultiplier = 2.0F;
   public static boolean damageBonusCheckArmorValue = true;
   public static float damageBonusMaxArmorValue = 2.0F;
   public static float damageBonusUndeadMultiplier = 1.5F;
   public static float damageBonusBackstabMultiplier = 2.5F;
   public static float damageAbsorptionFactor = 0.25F;
   public static float twoHanded1Value = 0.25F;
   public static float twoHanded2Value = 0.5F;
   public static float reach1Value = 5.5F;
   public static float reach2Value = 6.0F;
   public static float sweep1Percentage = 50.0F;
   public static float sweep2Percentage = 100.0F;
   public static float armorPiercePercentage = 50.0F;
   public static int quickStrikeHurtResistTicks = 15;

   public static boolean forceDisableUncraftableTooltips = false;

   // client
   public static boolean disableFOVZoomIn = true;
   public static boolean disableNewCrosshairCrossbow = false;
   public static boolean disableNewCrosshairThrowingWeapon = false;
   public static boolean forceCompatibilityCrosshairs = false;
   public static String quiverHudAlignment = "bottom_center";
   public static int quiverHudOffsetX = -138;
   public static int quiverHudOffsetY = 65;
}
