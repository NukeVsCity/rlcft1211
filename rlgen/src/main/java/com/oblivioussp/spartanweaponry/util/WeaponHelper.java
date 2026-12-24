package com.oblivioussp.spartanweaponry.util;

import com.oblivioussp.spartanweaponry.api.WeaponProperties;
import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponProperty;
import com.oblivioussp.spartanweaponry.item.IBlockingWeapon;
import com.oblivioussp.spartanweaponry.item.ItemSwordBase;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.EventHooks;

/**
 * 1.12 WeaponHelper.inflictAttackDamage: the attack of every ItemWeaponBase (and the greatsword) when RLCombat is not installed, a copy
 * of 1.12 EntityPlayer.attackTargetEntityWithCurrentItem with Spartan's sweep (magnitude % of the damage, within the weapon reach),
 * armour piercing source and quick strike (target hurt resistance set to quickStrikeHurtResistTicks).
 */
public final class WeaponHelper {
   private WeaponHelper() {
   }

   public static boolean inflictAttackDamage(ItemSwordBase item, ItemStack stack, Player player, Entity targetEntity, float reach) {
      if (targetEntity != null && player != null && targetEntity.isAttackable() && !targetEntity.skipAttackInteraction(player)) {
         float damage = (float)player.getAttributeValue(Attributes.ATTACK_DAMAGE);
         if (damage <= 0.0F) {
            damage = 0.4F;
         }
         ItemStack weaponStack = player.getMainHandItem();
         if (!player.isShiftKeyDown() && weaponStack.getItem() instanceof IBlockingWeapon || !(weaponStack.getItem() instanceof ItemSwordBase)) {
            return false;
         }
         WeaponProperty amrPrcProp = item.getFirstWeaponPropertyWithType("armour_piercing");
         DamageSource dmgSrc = amrPrcProp != null ? DamageSourcesSW.armorPiercing(player, amrPrcProp.getMagnitude() / 100.0F) : player.damageSources().playerAttack(player);
         // EnchantmentHelper.getModifierForCreature (sharpness, smite, bane, ...)
         float dmgModifier = player.level() instanceof ServerLevel sl ? EnchantmentHelper.modifyDamage(sl, weaponStack, targetEntity, dmgSrc, damage) - damage : 0.0F;
         float cooledAtkStrength = player.getAttackStrengthScale(0.5F);
         damage *= 0.2F + cooledAtkStrength * cooledAtkStrength * 0.8F;
         dmgModifier *= cooledAtkStrength;
         player.resetAttackStrengthTicker();
         if (damage > 0.0F || dmgModifier > 0.0F) {
            boolean flag = cooledAtkStrength > 0.9F;
            boolean flag1 = false;
            int i = EnchHelper.level(weaponStack, Enchantments.KNOCKBACK);
            if (player.isSprinting() && flag) {
               player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, player.getSoundSource(), 1.0F, 1.0F);
               i++;
               flag1 = true;
            }
            boolean isCriticalHit = flag && player.fallDistance > 0.0F && !player.onGround() && !player.onClimbable() && !player.isInWater()
               && !player.hasEffect(MobEffects.BLINDNESS) && !player.isPassenger() && targetEntity instanceof LivingEntity && !player.isSprinting();
            var hitResult = CommonHooks.fireCriticalHit(player, targetEntity, isCriticalHit, isCriticalHit ? 1.5F : 1.0F);
            isCriticalHit = hitResult.isCriticalHit();
            if (isCriticalHit) {
               damage *= hitResult.getDamageMultiplier();
            }
            damage += dmgModifier;
            boolean flag3 = false;
            double d0 = player.walkDist - player.walkDistO;
            if (flag && !isCriticalHit && !flag1 && d0 < (double)player.getSpeed()) {
               ItemStack itemstack = player.getItemInHand(InteractionHand.MAIN_HAND);
               if (!itemstack.isEmpty() && itemstack.getItem() == item) {
                  flag3 = true;
               }
            }
            float f4 = 0.0F;
            boolean flag4 = false;
            int j = EnchHelper.level(weaponStack, Enchantments.FIRE_ASPECT);
            if (targetEntity instanceof LivingEntity living) {
               f4 = living.getHealth();
               if (j > 0 && !targetEntity.isOnFire()) {
                  flag4 = true;
                  targetEntity.igniteForSeconds(1.0F);
               }
            }
            Vec3 motion = targetEntity.getDeltaMovement();
            boolean attacked = targetEntity.hurt(dmgSrc, damage);
            if (attacked) {
               if (i > 0) {
                  if (targetEntity instanceof LivingEntity living) {
                     living.knockback(i * 0.5F, Mth.sin(player.getYRot() * (float)(Math.PI / 180.0)), -Mth.cos(player.getYRot() * (float)(Math.PI / 180.0)));
                  } else {
                     targetEntity.push(-Mth.sin(player.getYRot() * (float)(Math.PI / 180.0)) * i * 0.5F, 0.1, Mth.cos(player.getYRot() * (float)(Math.PI / 180.0)) * i * 0.5F);
                  }
                  player.setDeltaMovement(player.getDeltaMovement().multiply(0.6, 1.0, 0.6));
                  player.setSprinting(false);
               }
               WeaponProperty sweepProp = item.getFirstWeaponPropertyWithType("sweep_damage");
               if (flag3 && sweepProp != null) {
                  float sweepDamage = damage * (sweepProp.getMagnitude() / 100.0F);
                  for (LivingEntity e : player.level().getEntitiesOfClass(LivingEntity.class, targetEntity.getBoundingBox().inflate(1.0, 0.25, 1.0))) {
                     if (e != player && e != targetEntity && !player.isAlliedTo(e) && player.distanceToSqr(e) < (double)(reach * reach)) {
                        e.knockback(0.4F, Mth.sin(player.getYRot() * (float)(Math.PI / 180.0)), -Mth.cos(player.getYRot() * (float)(Math.PI / 180.0)));
                        e.hurt(player.damageSources().playerAttack(player), sweepDamage);
                     }
                  }
                  player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, player.getSoundSource(), 1.0F, 1.0F);
                  player.sweepAttack();
               }
               if (targetEntity instanceof ServerPlayer sp && targetEntity.hurtMarked) {
                  sp.connection.send(new ClientboundSetEntityMotionPacket(targetEntity));
                  targetEntity.hurtMarked = false;
                  targetEntity.setDeltaMovement(motion);
               }
               if (isCriticalHit) {
                  player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, player.getSoundSource(), 1.0F, 1.0F);
                  player.crit(targetEntity);
               }
               if (!isCriticalHit && !flag3) {
                  player.level().playSound(null, player.getX(), player.getY(), player.getZ(), flag ? SoundEvents.PLAYER_ATTACK_STRONG : SoundEvents.PLAYER_ATTACK_WEAK,
                     player.getSoundSource(), 1.0F, 1.0F);
               }
               if (dmgModifier > 0.0F) {
                  player.magicCrit(targetEntity);
               }
               if (!player.level().isClientSide && targetEntity instanceof Player entityplayer) {
                  ItemStack itemstack2 = player.getMainHandItem();
                  ItemStack itemstack3 = entityplayer.isUsingItem() ? entityplayer.getUseItem() : ItemStack.EMPTY;
                  if (!itemstack2.isEmpty() && !itemstack3.isEmpty()
                     && (itemstack2.getItem() instanceof AxeItem || itemstack2.getItem() == item && item.canDisableShield(itemstack2, itemstack3, entityplayer, player))
                     && itemstack3.getItem() instanceof ShieldItem) {
                     float f3 = 0.25F + EnchHelper.level(itemstack2, Enchantments.EFFICIENCY) * 0.05F;
                     if (flag1) {
                        f3 += 0.75F;
                     }
                     if (player.getRandom().nextFloat() < f3) {
                        entityplayer.getCooldowns().addCooldown(itemstack3.getItem(), 100);
                        entityplayer.stopUsingItem();
                        player.level().broadcastEntityEvent(entityplayer, (byte)30);
                     }
                  }
               }
               player.setLastHurtMob(targetEntity);
               if (player.level() instanceof ServerLevel sl) {
                  // applyThornEnchantments + applyArthropodEnchantments
                  EnchantmentHelper.doPostAttackEffects(sl, targetEntity, dmgSrc);
               }
               ItemStack itemstack1 = player.getMainHandItem();
               Entity entity = targetEntity;
               if (targetEntity instanceof PartEntity<?> part && part.getParent() instanceof LivingEntity) {
                  entity = part.getParent();
               }
               if (!itemstack1.isEmpty() && entity instanceof LivingEntity livingTarget) {
                  ItemStack copy = itemstack1.copy();
                  if (itemstack1.hurtEnemy(livingTarget, player)) {
                     itemstack1.postHurtEnemy(livingTarget, player);
                  }
                  if (itemstack1.isEmpty()) {
                     player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                     EventHooks.onPlayerDestroyItem(player, copy, InteractionHand.MAIN_HAND);
                  }
               }
               if (targetEntity instanceof LivingEntity living) {
                  float f5 = f4 - living.getHealth();
                  player.awardStat(Stats.DAMAGE_DEALT, Math.round(f5 * 10.0F));
                  if (j > 0) {
                     targetEntity.igniteForSeconds(j * 4);
                  }
                  if (player.level() instanceof ServerLevel sl && f5 > 2.0F) {
                     int k = (int)((double)f5 * 0.5);
                     sl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, targetEntity.getX(), targetEntity.getY() + targetEntity.getBbHeight() * 0.5F, targetEntity.getZ(), k, 0.1, 0.0, 0.1, 0.2);
                  }
               }
               player.causeFoodExhaustion(0.3F);
            } else {
               player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, player.getSoundSource(), 1.0F, 1.0F);
               if (flag4) {
                  targetEntity.clearFire();
               }
            }
            if (item.hasWeaponProperty(WeaponProperties.QUICK_STRIKE)) {
               targetEntity.invulnerableTime = ConfigHandler.quickStrikeHurtResistTicks;
            }
         }
      }
      return true;
   }
}
