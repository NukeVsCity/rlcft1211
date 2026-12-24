package shieldbreak.handlers;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import shieldbreak.util.PotionEntry;

/**
 * 1.12 EventHandler. LivingAttackEvent is LivingIncomingDamageEvent (fired before the vanilla shield check, so cancelling it replaces the
 * vanilla block exactly like in 1.12).
 */
public class EventHandler {
   /** set by PlayerHurtMixin: the amount before the 1.21 difficulty scaling (what 1.12 LivingAttackEvent saw) */
   public static Player rawPlayer;
   public static DamageSource rawSource;
   public static float rawAmount;

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onLivingAttack(LivingIncomingDamageEvent event) {
      if (event.getEntity().level().isClientSide || event.isCanceled() || !(event.getEntity() instanceof Player player)
         || !(event.getSource().getEntity() instanceof LivingEntity attacker) || event.getAmount() <= 0.0F) {
         return;
      }
      Level world = player.level();
      DamageSource damageSource = event.getSource();
      float damageAmount = player == rawPlayer && damageSource == rawSource ? rawAmount : event.getAmount();
      if (!this.canPlayerBlockDamageSource(player, damageSource)) {
         return;
      }
      ItemStack playerItem = player.isUsingItem() ? player.getUseItem() : ItemStack.EMPTY;
      if (!(playerItem.getItem() instanceof ShieldItem)) {
         return;
      }
      ItemStack attackerItem = attacker.getItemInHand(attacker.getUsedItemHand());
      event.setCanceled(true);
      if (this.damageShield(player, playerItem, damageAmount)) {
         return;
      }
      if (!attackerItem.isEmpty() && attackerItem.getItem().canDisableShield(attackerItem, playerItem, player, attacker)) {
         Holder<Enchantment> sharp = world.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.SHARPNESS);
         float chance = ModConfig.server.shieldBypassChance + (float)EnchantmentHelper.getItemEnchantmentLevel(sharp, attackerItem) * 0.05F;
         if (world.random.nextFloat() < chance) {
            player.getCooldowns().addCooldown(playerItem.getItem(), ModConfig.server.shieldBypassCooldown);
            player.stopUsingItem();
            world.broadcastEntityEvent(player, (byte)30);
            this.doPotionEffects(attacker, player, false);
            return;
         }
      }
      int parryTicks = player.getTicksUsingItem();
      float shieldDurability = (float)(playerItem.getMaxDamage() > 0 ? playerItem.getMaxDamage() : ModConfig.server.unbreakableShieldDurability);
      float shieldProtection = Math.max(ModConfig.server.damageMinimumThreshold,
         Math.min(ModConfig.server.damageMaximumThreshold, shieldDurability / ModConfig.server.damageDurabilityScaling));
      float knockbackPower = ModConfig.server.knockbackNormal;
      boolean parry = false;
      boolean broken = false;
      if (parryTicks < ModConfig.server.parryTickRange + ModConfig.server.shieldRaiseTickDelay) {
         world.playSound(null, player.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.0F, 0.3F);
         knockbackPower = ModConfig.server.knockbackParry;
         parry = true;
      } else if (damageAmount > shieldProtection) {
         player.getCooldowns().addCooldown(playerItem.getItem(), (int)Math.max((float)ModConfig.server.cooldownTicksMinimum,
            Math.min((float)ModConfig.server.cooldownTicksMaximum, (damageAmount - shieldProtection) * ModConfig.server.cooldownTicksScaling)));
         player.stopUsingItem();
         world.broadcastEntityEvent(player, (byte)30);
         knockbackPower = ModConfig.server.knockbackBreak;
         broken = true;
      } else {
         world.broadcastEntityEvent(player, (byte)29);
      }
      if (!damageSource.is(DamageTypeTags.IS_PROJECTILE)) {
         attacker.knockback(knockbackPower, player.getX() - attacker.getX(), player.getZ() - attacker.getZ());
         if (attacker instanceof ServerPlayer sp) {
            sp.connection.send(new ClientboundSetEntityMotionPacket(attacker));
         }
         if (parry || broken) {
            this.doPotionEffects(attacker, player, parry);
         }
      }
      if (ModConfig.server.alwaysResetActiveHand) {
         player.stopUsingItem();
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onItemTooltip(ItemTooltipEvent event) {
      if (event.getItemStack().getItem() instanceof ShieldItem) {
         ItemStack itemStack = event.getItemStack();
         float shieldDurability = (float)(itemStack.getMaxDamage() > 0 ? itemStack.getMaxDamage() : ModConfig.server.unbreakableShieldDurability);
         float shieldProtection = Math.max(ModConfig.server.damageMinimumThreshold,
            Math.min(ModConfig.server.damageMaximumThreshold, shieldDurability / ModConfig.server.damageDurabilityScaling));
         double shieldProtectionRounded = (double)((int)(shieldProtection * 100.0F)) / 100.0;
         event.getToolTip().add(Component.translatable("tooltip.shieldbreak.shieldingpower").append(" " + shieldProtectionRounded)
            .withStyle(ChatFormatting.GREEN));
      }
   }

   private void doPotionEffects(LivingEntity attacker, LivingEntity defender, boolean parry) {
      List<PotionEntry> attackerEffect = parry ? ModConfig.server.getEffectAttackerParry() : ModConfig.server.getEffectAttackerBreak();
      List<PotionEntry> defenderEffect = parry ? ModConfig.server.getEffectDefenderParry() : ModConfig.server.getEffectDefenderBreak();
      if (attackerEffect != null) {
         for (PotionEntry entry : attackerEffect) {
            attacker.addEffect(new MobEffectInstance(entry.potion(), entry.duration(), entry.amplifier()));
         }
      }
      if (defenderEffect != null) {
         for (PotionEntry entry : defenderEffect) {
            defender.addEffect(new MobEffectInstance(entry.potion(), entry.duration(), entry.amplifier()));
         }
      }
   }

   private boolean canPlayerBlockDamageSource(Player playerIn, DamageSource damageSourceIn) {
      if (!damageSourceIn.is(DamageTypeTags.BYPASSES_SHIELD) && this.isActiveItemStackBlockingWithDelay(playerIn)) {
         Vec3 vec3d = damageSourceIn.getSourcePosition();
         if (vec3d != null) {
            Vec3 vec3d1 = playerIn.getViewVector(1.0F);
            Vec3 vec3d2 = vec3d.vectorTo(playerIn.position()).normalize();
            vec3d2 = new Vec3(vec3d2.x, 0.0, vec3d2.z);
            return vec3d2.dot(vec3d1) < 0.0;
         }
      }
      return false;
   }

   private boolean isActiveItemStackBlockingWithDelay(Player playerIn) {
      if (playerIn.isUsingItem() && !playerIn.getUseItem().isEmpty()) {
         ItemStack s = playerIn.getUseItem();
         return s.getItem().getUseAnimation(s) == UseAnim.BLOCK && playerIn.getTicksUsingItem() >= ModConfig.server.shieldRaiseTickDelay;
      }
      return false;
   }

   /** 1.12 damageShield: true when the shield broke */
   private boolean damageShield(Player playerIn, ItemStack shieldIn, float damage) {
      ItemStack shieldCopy = shieldIn.copy();
      int i = Math.max(1, (int)damage);
      if (playerIn.level() instanceof ServerLevel sl) {
         shieldIn.hurtAndBreak(i, sl, playerIn, item -> {
         });
      }
      if (playerIn.getUseItem().isEmpty()) {
         InteractionHand hand = playerIn.getUsedItemHand();
         EventHooks.onPlayerDestroyItem(playerIn, shieldCopy, hand);
         playerIn.setItemSlot(hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND, ItemStack.EMPTY);
         playerIn.stopUsingItem();
         playerIn.playSound(SoundEvents.SHIELD_BREAK, 0.8F, 0.8F + playerIn.level().random.nextFloat() * 0.4F);
         return true;
      }
      return false;
   }
}
