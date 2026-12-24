package com.oblivioussp.spartanshields.network;

import com.oblivioussp.spartanshields.item.ItemShieldBase;
import com.oblivioussp.spartanshields.util.ConfigHandler;
import com.oblivioussp.spartanweaponry.util.EnchHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 1.12 PacketShieldBash: while blocking and the shield has no cooldown, knock the target back (1 + knockback level), hit it for 1 and use 5
 * durability; the shield then goes on cooldown (30 ticks in RLCraft).
 */
public record PacketShieldBash(int hand, int entityId, boolean attackEntity) implements CustomPacketPayload {
   public static final Type<PacketShieldBash> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("spartanshields", "shield_bash"));
   public static final StreamCodec<ByteBuf, PacketShieldBash> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, PacketShieldBash::hand, ByteBufCodecs.VAR_INT,
      PacketShieldBash::entityId, ByteBufCodecs.BOOL, PacketShieldBash::attackEntity, PacketShieldBash::new);

   @Override
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void register(RegisterPayloadHandlersEvent ev) {
      ev.registrar("spartanshields").playToServer(TYPE, CODEC, PacketShieldBash::handle);
   }

   private static void handle(PacketShieldBash message, IPayloadContext ctx) {
      ctx.enqueueWork(() -> {
         if (!(ctx.player() instanceof ServerPlayer player)) {
            return;
         }
         InteractionHand shieldHand = InteractionHand.values()[Mth.clamp(message.hand(), 0, 1)];
         Entity victim = player.level().getEntity(message.entityId());
         if (player.isBlocking()) {
            ItemStack shield = player.getItemInHand(shieldHand);
            if (!shield.isEmpty() && !player.getCooldowns().isOnCooldown(shield.getItem()) && shield.getItem() instanceof ItemShieldBase) {
               if (message.attackEntity() && victim instanceof LivingEntity living && player.distanceToSqr(victim) < 64.0) {
                  int knockLvl = EnchHelper.level(shield, Enchantments.KNOCKBACK);
                  victim.invulnerableTime = 0;
                  living.knockback(1.0F + (float)knockLvl, Mth.sin(player.getYRot() * (float)(Math.PI / 180.0)), -Mth.cos(player.getYRot() * (float)(Math.PI / 180.0)));
                  victim.hurt(player.damageSources().playerAttack(player), 1.0F);
                  shield.hurtAndBreak(5, player, LivingEntity.getSlotForHand(shieldHand));
                  player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SHIELD_BLOCK, player.getSoundSource(), 1.0F, 1.0F);
                  player.crit(victim);
               } else {
                  player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, player.getSoundSource(), 0.5F, 0.01F);
               }
               player.stopUsingItem();
               player.swing(shieldHand, true);
               player.getCooldowns().addCooldown(shield.getItem(), ConfigHandler.cooldownShieldBash);
            }
         }
      });
   }
}
