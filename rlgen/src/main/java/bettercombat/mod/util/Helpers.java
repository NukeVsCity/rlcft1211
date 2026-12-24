package bettercombat.mod.util;

import bettercombat.mod.capability.CapabilityOffhandCooldown;
import bettercombat.mod.event.RLCombatCriticalHitEvent;
import bettercombat.mod.event.RLCombatModifyDamageEvent;
import bettercombat.mod.event.RLCombatSweepEvent;
import bettercombat.mod.handler.EventHandlers;
import java.util.ArrayList;
import java.util.List;
import meldexun.reachfix.util.ReachFixUtil;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;

/** 1.12 Helpers: RLCombat's replacement of EntityPlayer.attackTargetEntityWithCurrentItem for both hands. */
public final class Helpers {
   private Helpers() {
   }

   /** 1.12: item modifiers whose name contains attackDamage / attackSpeed / reachDistance; 1.21 modifiers are matched by attribute */
   private static boolean swapped(Holder<Attribute> attr, AttributeModifier mod) {
      // the Spartan reach modifier is not swapped: 1.12 Spartan items had no reachDistance modifier (ReachFix adds the reach per hand)
      if (mod.id().equals(meldexun.reachfix.util.ReachFixUtil.SPARTAN_ITEM_ID)) {
         return false;
      }
      return attr.is(Attributes.ATTACK_DAMAGE) || attr.is(Attributes.ATTACK_SPEED) || attr.is(Attributes.ENTITY_INTERACTION_RANGE)
         || attr.is(Attributes.BLOCK_INTERACTION_RANGE);
   }

   public static void clearOldModifiers(LivingEntity entity, ItemStack stack) {
      if (!stack.isEmpty() && entity != null) {
         stack.forEachModifier(EquipmentSlot.MAINHAND, (attr, mod) -> {
            if (swapped(attr, mod)) {
               AttributeInstance inst = entity.getAttribute(attr);
               if (inst != null) {
                  inst.removeModifier(mod.id());
               }
            }
         });
      }
   }

   public static void addNewModifiers(LivingEntity entity, ItemStack stack) {
      if (!stack.isEmpty() && entity != null) {
         stack.forEachModifier(EquipmentSlot.MAINHAND, (attr, mod) -> {
            if (swapped(attr, mod)) {
               AttributeInstance inst = entity.getAttribute(attr);
               if (inst != null && !inst.hasModifier(mod.id())) {
                  inst.addTransientModifier(mod);
               }
            }
         });
      }
   }

   public static float getOffhandDamage(Player player) {
      float attack = (float)player.getAttributeValue(Attributes.ATTACK_DAMAGE);
      return attack * (ConfigurationHandler.weakerOffhand ? ConfigurationHandler.offHandEfficiency : 1.0F);
   }

   public static int getOffhandCooldown(Player player) {
      float speed = (float)player.getAttributeValue(Attributes.ATTACK_SPEED);
      return (int)(1.0F / speed * 20.0F + 0.5F);
   }

   private static int enchLevel(Player player, ResourceKey<Enchantment> key) {
      Holder<Enchantment> h = player.level().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(key);
      return EnchantmentHelper.getEnchantmentLevel(h, player);
   }

   private static int itemEnchLevel(Player player, ResourceKey<Enchantment> key, ItemStack stack) {
      Holder<Enchantment> h = player.level().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(key);
      return EnchantmentHelper.getItemEnchantmentLevel(h, stack);
   }

   /** 1.12 EnchantmentHelper.getModifierForCreature(weapon, attribute): the damage enchantments of the weapon only */
   private static float creatureModifier(Player player, ItemStack weapon, Entity target, DamageSource src) {
      if (!(player.level() instanceof ServerLevel sl) || weapon.isEmpty()) {
         return 0.0F;
      }
      return EnchantmentHelper.modifyDamage(sl, weapon, target, src, 0.0F);
   }

   private static void playSound(Player player, net.minecraft.sounds.SoundEvent sound) {
      player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, player.getSoundSource(), 1.0F, 1.0F);
   }

   public static void attackTargetEntityItem(Player player, Entity targetEntity, boolean offhand, double motionX, double motionY, double motionZ) {
      ItemStack weapon = offhand ? player.getOffhandItem() : player.getMainHandItem();
      if (NeoForge.EVENT_BUS.post(new AttackEntityEvent(player, targetEntity)).isCanceled()) {
         return;
      }
      if (!weapon.isEmpty() && weapon.getItem().onLeftClickEntity(weapon, player, targetEntity)) {
         return;
      }
      if (!targetEntity.isAttackable() || targetEntity.skipAttackInteraction(player)) {
         return;
      }
      int cooldown = 0;
      float damage;
      double reach;
      if (offhand) {
         clearOldModifiers(player, player.getMainHandItem());
         addNewModifiers(player, player.getOffhandItem());
         damage = getOffhandDamage(player);
         cooldown = getOffhandCooldown(player);
         reach = ReachFixUtil.getEntityReach(player, InteractionHand.OFF_HAND);
         clearOldModifiers(player, player.getOffhandItem());
         addNewModifiers(player, player.getMainHandItem());
      } else {
         damage = (float)player.getAttributeValue(Attributes.ATTACK_DAMAGE);
         reach = ReachFixUtil.getEntityReach(player, InteractionHand.MAIN_HAND);
      }
      // 1.12 used the 1.12 player damage source for the enchantment bonus too
      float cMod = creatureModifier(player, weapon, targetEntity, player.damageSources().playerAttack(player));
      float cooledStr;
      if (offhand) {
         if (cooldown > 0) {
            cooledStr = 1.0F - (float)EventHandlers.offhand(player).getOffhandCooldown() / (float)cooldown;
         } else {
            cooledStr = 1.0F;
         }
      } else {
         cooledStr = player.getAttackStrengthScale(0.5F);
      }
      RLCombatModifyDamageEvent modifyResultPre = new RLCombatModifyDamageEvent.Pre(player, targetEntity, offhand, weapon, damage, cooledStr, motionX,
         motionY, motionZ);
      NeoForge.EVENT_BUS.post(modifyResultPre);
      damage += modifyResultPre.getDamageModifier();
      damage *= 0.2F + cooledStr * cooledStr * 0.8F;
      cMod *= cooledStr;
      if (offhand) {
         CapabilityOffhandCooldown coh = EventHandlers.offhand(player);
         coh.setOffhandCooldown(cooldown);
         coh.setOffhandBeginningCooldown(cooldown);
         if (!player.level().isClientSide) {
            coh.sync();
         }
      } else {
         player.resetAttackStrengthTicker();
      }
      if (!(damage > 0.0F) && !(cMod > 0.0F)) {
         return;
      }
      boolean isStrong = cooledStr > 0.9F;
      boolean knockback = false;
      int knockbackMod = enchLevel(player, Enchantments.KNOCKBACK);
      int fireAspect = enchLevel(player, Enchantments.FIRE_ASPECT);
      if (player.isSprinting() && isStrong) {
         playSound(player, SoundEvents.PLAYER_ATTACK_KNOCKBACK);
         knockbackMod++;
         knockback = true;
      }
      boolean isCrit;
      if (ConfigurationHandler.randomCrits) {
         isCrit = player.getRandom().nextFloat() < ConfigurationHandler.critChance && !player.isSprinting()
            && (!ConfigurationHandler.requireEnergyToRandomCrit || isStrong);
         if (!isCrit) {
            isCrit = (!ConfigurationHandler.requireEnergyToJumpCrit || isStrong)
               && player.distanceTo(targetEntity) < ConfigurationHandler.distanceToJumpCrit
               && player.fallDistance > 0.0F
               && !player.onGround()
               && !player.onClimbable()
               && !player.isInWater()
               && !player.hasEffect(MobEffects.BLINDNESS)
               && !player.isPassenger()
               && targetEntity instanceof LivingEntity
               && !player.isSprinting();
         }
      } else {
         isCrit = isStrong
            && player.fallDistance > 0.0F
            && !player.onGround()
            && !player.onClimbable()
            && !player.isInWater()
            && !player.hasEffect(MobEffects.BLINDNESS)
            && !player.isPassenger()
            && targetEntity instanceof LivingEntity
            && !player.isSprinting();
      }
      RLCombatCriticalHitEvent hitResult = new RLCombatCriticalHitEvent(player, targetEntity, isCrit ? 1.5F : 1.0F, isCrit, offhand);
      NeoForge.EVENT_BUS.post(hitResult);
      isCrit = hitResult.isCriticalHit();
      if (isCrit) {
         damage *= hitResult.getDamageMultiplier();
      }
      damage += cMod;
      RLCombatModifyDamageEvent.Post modifyResultPost = new RLCombatModifyDamageEvent.Post(player, targetEntity, offhand, weapon, damage, cooledStr,
         motionX, motionY, motionZ, player.damageSources().playerAttack(player));
      NeoForge.EVENT_BUS.post(modifyResultPost);
      damage += modifyResultPost.getDamageModifier();
      final float finalDamage = damage;
      DamageSource dmgSource = modifyResultPost.getDamageSource();
      boolean doSweepingIgnoreSword = false;
      boolean doSweeping = false;
      double tgtDistDelta = (double)(player.walkDist - player.walkDistO);
      if (isStrong && !isCrit && !knockback && player.onGround() && tgtDistDelta < (double)player.getSpeed()) {
         doSweepingIgnoreSword = true;
         // 1.12: instanceof ItemSword (also matches items that declare the 1.21 sword sweep ability)
         if (weapon.getItem() instanceof SwordItem || weapon.canPerformAction(ItemAbilities.SWORD_SWEEP)) {
            doSweeping = true;
         }
      }
      float tgtHealth = 0.0F;
      boolean burnInflicted = false;
      if (targetEntity instanceof LivingEntity living) {
         tgtHealth = living.getHealth();
         if (fireAspect > 0 && !targetEntity.isOnFire()) {
            targetEntity.igniteForSeconds(1.0F);
            burnInflicted = true;
         }
      }
      Vec3 tgtMotion = targetEntity.getDeltaMovement();
      boolean attacked;
      if (offhand) {
         Entity targetEntCap = targetEntity instanceof PartEntity<?> part ? part.getParent() : targetEntity;
         attacked = EventHandlers.secondHurtTimer(targetEntCap).attackEntityFromOffhand(targetEntity, dmgSource, finalDamage);
      } else {
         attacked = targetEntity.hurt(dmgSource, finalDamage);
      }
      if (!attacked) {
         playSound(player, SoundEvents.PLAYER_ATTACK_NODAMAGE);
         if (burnInflicted) {
            targetEntity.clearFire();
         }
      } else {
         float yawRad = player.getYRot() * (float)(Math.PI / 180.0);
         if (knockbackMod > 0) {
            if (targetEntity instanceof LivingEntity living) {
               living.knockback((float)knockbackMod * 0.5F, Mth.sin(yawRad), -Mth.cos(yawRad));
            } else {
               targetEntity.push(-Mth.sin(yawRad) * (float)knockbackMod * 0.5F, 0.1, Mth.cos(yawRad) * (float)knockbackMod * 0.5F);
            }
            player.setDeltaMovement(player.getDeltaMovement().multiply(0.6, 1.0, 0.6));
            if (!ConfigurationHandler.moreSprint) {
               player.setSprinting(false);
            }
         }
         // 1.12 EnchantmentSweepingEdge.getSweepingDamageRatio(level) = 1 - 1 / (level + 1)
         int sweepLevel = itemEnchLevel(player, Enchantments.SWEEPING_EDGE, player.getItemInHand(offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND));
         float sweepRatio = sweepLevel > 0 ? 1.0F - 1.0F / (float)(sweepLevel + 1) : 0.0F;
         RLCombatSweepEvent sweepResult = new RLCombatSweepEvent(player, targetEntity, finalDamage, offhand, weapon, doSweepingIgnoreSword, doSweeping,
            sweepRatio, targetEntity.getBoundingBox().inflate(1.0, 0.25, 1.0), player.damageSources().playerAttack(player));
         NeoForge.EVENT_BUS.post(sweepResult);
         doSweeping = sweepResult.getDoSweep();
         if (doSweeping) {
            float sweepingDamage = 1.0F + sweepResult.getSweepModifier() * finalDamage;
            AABB sweepingAABB = sweepResult.getSweepingAABB();
            DamageSource sweepingDamageSource = sweepResult.getSweepingDamageSource();
            List<LivingEntity> list = new ArrayList<>(player.level().getEntitiesOfClass(LivingEntity.class, sweepingAABB));
            for (LivingEntity living : list) {
               if (living != player && living != targetEntity && !player.isAlliedTo(living) && player.distanceToSqr(living) < reach * reach) {
                  living.knockback(0.4F, Mth.sin(yawRad), -Mth.cos(yawRad));
                  if (offhand) {
                     EventHandlers.secondHurtTimer(living).attackEntityFromOffhand(living, sweepingDamageSource, sweepingDamage);
                  } else {
                     living.hurt(sweepingDamageSource, sweepingDamage);
                  }
               }
            }
            playSound(player, SoundEvents.PLAYER_ATTACK_SWEEP);
            player.sweepAttack();
         }
         if (targetEntity instanceof ServerPlayer sp && targetEntity.hurtMarked) {
            sp.connection.send(new ClientboundSetEntityMotionPacket(targetEntity));
            targetEntity.hurtMarked = false;
            targetEntity.setDeltaMovement(tgtMotion);
         }
         if (isCrit) {
            if (offhand) {
               playSound(player, SoundEvents.PLAYER_ATTACK_CRIT);
            }
            player.crit(targetEntity);
         }
         boolean playSound = true;
         if (!weapon.isEmpty()) {
            if (weapon.getItem() instanceof ShovelItem) {
               playSound = false;
            }
            if (playSound) {
               if (ConfigurationHandler.hitSound && (!ConfigurationHandler.critSound || !isCrit)) {
                  playSound(player, Sounds.SWORD_SLASH.get());
               }
               if (ConfigurationHandler.critSound && isCrit) {
                  playSound(player, Sounds.CRITICAL_STRIKE.get());
               }
            }
         }
         if (!isCrit && !doSweeping) {
            playSound(player, isStrong ? SoundEvents.PLAYER_ATTACK_STRONG : SoundEvents.PLAYER_ATTACK_WEAK);
         }
         if (cMod > 0.0F) {
            player.magicCrit(targetEntity);
         }
         if (!player.level().isClientSide && targetEntity instanceof Player entityplayer) {
            ItemStack activeItem = entityplayer.isUsingItem() ? entityplayer.getUseItem() : ItemStack.EMPTY;
            if (weapon.getItem() instanceof AxeItem && activeItem.getItem() instanceof ShieldItem) {
               float efficiency = 0.25F + (float)enchLevel(player, Enchantments.EFFICIENCY) * 0.05F;
               if (knockback) {
                  efficiency += 0.75F;
               }
               if (player.getRandom().nextFloat() < efficiency) {
                  entityplayer.getCooldowns().addCooldown(activeItem.getItem(), 100);
                  player.level().broadcastEntityEvent(entityplayer, (byte)30);
               }
            }
         }
         player.setLastHurtMob(targetEntity);
         Entity entity = targetEntity;
         if (targetEntity instanceof PartEntity<?> part && part.getParent() instanceof LivingEntity parent) {
            entity = parent;
         }
         // 1.12 applyThornEnchantments + applyArthropodEnchantments; the 1.21 post-attack effects (thorns, bane slowness, fire aspect)
         // with the main-hand item, as the 1.12 enchantment lookups read the main hand also for off-hand hits
         if (player.level() instanceof ServerLevel sl) {
            EnchantmentHelper.doPostAttackEffectsWithItemSource(sl, targetEntity, dmgSource, player.getMainHandItem());
         }
         if (!weapon.isEmpty() && entity instanceof LivingEntity livingEntity) {
            ItemStack beforeHitCopy = weapon.copy();
            if (weapon.hurtEnemy(livingEntity, player)) {
               weapon.postHurtEnemy(livingEntity, player);
            }
            if (weapon.isEmpty()) {
               InteractionHand hand = offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
               player.setItemInHand(hand, ItemStack.EMPTY);
               EventHooks.onPlayerDestroyItem(player, beforeHitCopy, hand);
            }
         }
         if (targetEntity instanceof LivingEntity living) {
            float healthDelta = tgtHealth - living.getHealth();
            player.awardStat(Stats.DAMAGE_DEALT, Math.round(healthDelta * 10.0F));
            if (fireAspect > 0) {
               targetEntity.igniteForSeconds((float)(fireAspect * 4));
            }
            if (player.level() instanceof ServerLevel sl && healthDelta > 2.0F) {
               int k = (int)((double)healthDelta * 0.5);
               sl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, targetEntity.getX(), targetEntity.getY(0.5), targetEntity.getZ(), k, 0.1, 0.0, 0.1,
                  0.2);
            }
         }
         player.causeFoodExhaustion(0.3F);
      }
      if (BetterCombatMod.spartanLoaded) {
         SpartanWeaponryHandler.handleSpartanQuickStrike(weapon, targetEntity);
      }
   }
}
