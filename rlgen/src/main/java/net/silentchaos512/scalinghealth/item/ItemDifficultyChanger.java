package net.silentchaos512.scalinghealth.item;

import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.silentchaos512.scalinghealth.ScalingHealth;
import net.silentchaos512.scalinghealth.config.Config;
import net.silentchaos512.scalinghealth.init.ModSounds;
import net.silentchaos512.scalinghealth.lib.EnumModParticles;
import net.silentchaos512.scalinghealth.utils.SHPlayerDataHandler;

/** 1.12 ItemDifficultyChanger (meta 0 enchanted heart, 1 cursed heart; RLCraft: both change 0 and are hidden from JEI). */
public class ItemDifficultyChanger extends Item {
   public ItemDifficultyChanger() {
      super(new Item.Properties().rarity(Rarity.EPIC));
   }

   @Override
   public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> list, TooltipFlag flag) {
      int meta = ScalingHealth.getMetadata(stack);
      if (meta <= 1) {
         String amountStr = String.format("%d",
            meta == ItemDifficultyChanger.Type.ENCHANTED.ordinal() ? (int)Config.Items.enchantedHeartChange : (int)Config.Items.cursedHeartChange);
         if (amountStr.matches("^\\d+")) {
            amountStr = "+" + amountStr;
         }
         list.add(Component.translatable("item.scalinghealth.difficultychanger.effectDesc", amountStr).withStyle(ChatFormatting.WHITE));
      }
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      SHPlayerDataHandler.PlayerData data = SHPlayerDataHandler.get(player);
      if (data == null) {
         return InteractionResultHolder.pass(stack);
      }
      double particleX = player.getX();
      double particleY = player.getY() + (double)(0.65F * player.getBbHeight());
      double particleZ = player.getZ();
      switch (ItemDifficultyChanger.Type.getByMeta(ScalingHealth.getMetadata(stack))) {
         case ENCHANTED:
            if (!world.isClientSide) {
               data.incrementDifficulty((double)Config.Items.enchantedHeartChange);
               stack.shrink(1);
            }
            for (int i = 0; i < 20 - 5 * ScalingHealth.getParticleSettings(); i++) {
               double xSpeed = 0.08 * ScalingHealth.random.nextGaussian();
               double ySpeed = 0.05 * ScalingHealth.random.nextGaussian();
               double zSpeed = 0.08 * ScalingHealth.random.nextGaussian();
               ScalingHealth.spawnParticles(EnumModParticles.ENCHANTED_HEART, 1.0F, 1.0F, 0.5F, world, player, particleX, particleY, particleZ, xSpeed, ySpeed, zSpeed);
            }
            world.playSound(null, player.blockPosition(), ModSounds.ENCHANTED_HEART_USE.get(), SoundSource.PLAYERS, 0.4F, 1.7F);
            return InteractionResultHolder.success(stack);
         case CURSED:
            if (!world.isClientSide) {
               data.incrementDifficulty((double)Config.Items.cursedHeartChange);
               stack.shrink(1);
            }
            for (int i = 0; i < 20 - 5 * ScalingHealth.getParticleSettings(); i++) {
               double xSpeed = 0.08 * ScalingHealth.random.nextGaussian();
               double ySpeed = 0.05 * ScalingHealth.random.nextGaussian();
               double zSpeed = 0.08 * ScalingHealth.random.nextGaussian();
               ScalingHealth.spawnParticles(EnumModParticles.CURSED_HEART, 0.4F, 0.0F, 0.6F, world, player, particleX, particleY, particleZ, xSpeed, ySpeed, zSpeed);
            }
            world.playSound(null, player.blockPosition(), ModSounds.CURSED_HEART_USE.get(), SoundSource.PLAYERS, 0.3F,
               (float)(0.7F + 0.05F * ScalingHealth.random.nextGaussian()));
            return InteractionResultHolder.success(stack);
         default:
            return InteractionResultHolder.pass(stack);
      }
   }

   @Override
   public String getDescriptionId(ItemStack stack) {
      return "item.scalinghealth." + ItemDifficultyChanger.Type.getByMeta(ScalingHealth.getMetadata(stack)).getItemName();
   }

   public enum Type {
      ENCHANTED,
      CURSED;

      static ItemDifficultyChanger.Type getByMeta(int meta) {
         return values()[meta & 1];
      }

      public String getItemName() {
         return this.name().toLowerCase(Locale.ROOT) + "_heart";
      }

      public int getItemDamage() {
         return this.ordinal();
      }
   }
}
