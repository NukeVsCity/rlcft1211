package com.oblivioussp.spartanweaponry.util;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 1.12 DamageSourcesSW and the armour piercing sources. 1.12 damage type names: "player"/"mob" (melee: minecraft:player_attack /
 * mob_attack), thrown weapons = indirect "player"/"mob" + setProjectile (spartanweaponry:thrown_player / thrown_mob, death message
 * death.attack.player / mob, in #minecraft:is_projectile), bolts = indirect "arrow" (minecraft:arrow).
 */
public final class DamageSourcesSW {
   public static final ResourceKey<DamageType> THROWN_PLAYER = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("spartanweaponry", "thrown_player"));
   public static final ResourceKey<DamageType> THROWN_MOB = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("spartanweaponry", "thrown_mob"));

   private DamageSourcesSW() {
   }

   public static Holder<DamageType> type(Level level, ResourceKey<DamageType> key) {
      return level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key);
   }

   public static DamageSource causeThrownWeaponPlayerDamage(Entity thrown, Player player) {
      return new DamageSource(type(thrown.level(), THROWN_PLAYER), thrown, player);
   }

   public static DamageSource causeThrownWeaponMobDamage(Entity thrown, Entity thrower) {
      return new DamageSource(type(thrown.level(), THROWN_MOB), thrown, thrower);
   }

   /** 1.12 EntityDamageSourceArmorPiercing("player"/"mob", attacker, percentage) */
   public static DamageSource armorPiercing(Entity attacker, float percentage) {
      return new ArmorPiercing(type(attacker.level(), attacker instanceof Player ? DamageTypes.PLAYER_ATTACK : DamageTypes.MOB_ATTACK), attacker, attacker, percentage);
   }

   /** 1.12 EntityDamageSourceIndirectArmorPiercing("arrow", bolt, shooter, percentage), a projectile */
   public static DamageSource indirectArmorPiercing(Entity source, Entity indirect, float percentage) {
      return new ArmorPiercing(type(source.level(), DamageTypes.ARROW), source, indirect, percentage);
   }

   public static class ArmorPiercing extends DamageSource implements IDamageSourceArmorPiercing {
      private final float percentage;

      public ArmorPiercing(Holder<DamageType> type, Entity direct, Entity causing, float percentage) {
         super(type, direct, causing);
         this.percentage = percentage;
      }

      @Override
      public float getPercentage() {
         return this.percentage;
      }
   }
}
