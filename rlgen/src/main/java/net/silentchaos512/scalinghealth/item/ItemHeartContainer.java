package net.silentchaos512.scalinghealth.item;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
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
import net.silentchaos512.scalinghealth.network.NetworkHandler;
import net.silentchaos512.scalinghealth.utils.SHPlayerDataHandler;

/**
 * 1.12 ItemHeartContainer: +2 max health (up to 40 in RLCraft) for 1 XP level. Quirk kept: the level is taken with
 * {@code experienceLevel -= n}, which the client only learns from the next Scaling Health data sync.
 */
public class ItemHeartContainer extends Item {
   public ItemHeartContainer() {
      super(new Item.Properties().rarity(Rarity.RARE));
   }

   @Override
   public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> list, TooltipFlag flag) {
      list.add(Component.translatable("item.scalinghealth.heartcontainer.desc"));
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (!world.isClientSide) {
         SHPlayerDataHandler.PlayerData data = SHPlayerDataHandler.get(player);
         if (data == null) {
            return InteractionResultHolder.pass(stack);
         }
         boolean healthIncreaseAllowed = isHealthIncreaseAllowed(data);
         int levelRequirement = getLevelsRequiredToUse(player, stack, healthIncreaseAllowed);
         if (player.experienceLevel < levelRequirement) {
            player.displayClientMessage(Component.translatable("item.scalinghealth.heartcontainer.notEnoughXP", levelRequirement), true);
            return InteractionResultHolder.pass(stack);
         }
         boolean consumed = Config.Items.Heart.healthRestored > 0 && player.getHealth() < player.getMaxHealth();
         if (consumed) {
            doExtraHealing(player);
         }
         if (!healthIncreaseAllowed) {
            return this.useAsHealingItem(world, player, stack, levelRequirement, consumed);
         }
         this.useForHealthIncrease(world, player, stack, data, levelRequirement);
      }
      return InteractionResultHolder.success(stack);
   }

   private static void doExtraHealing(Player player) {
      int current = (int)player.getHealth();
      SHPlayerDataHandler.heal(player, (float)Config.Items.Heart.healthRestored, Config.Items.Heart.healingEvent);
      int newHealth = (int)player.getHealth();
      if (current + Config.Items.Heart.healthRestored != newHealth) {
         ScalingHealth.LOGGER.warn("Another mod seems to have canceled healing from a heart container (player {})", player.getName().getString());
      }
   }

   private void incrementUseStat(Player player) {
      player.awardStat(Stats.ITEM_USED.get(this));
   }

   private InteractionResultHolder<ItemStack> useAsHealingItem(Level world, Player player, ItemStack stack, int levelRequirement, boolean consumed) {
      if (consumed) {
         world.playSound(null, player.blockPosition(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.5F,
            1.0F + 0.1F * (float)ScalingHealth.random.nextGaussian());
         stack.shrink(1);
         consumeLevels(player, levelRequirement);
         this.incrementUseStat(player);
         return InteractionResultHolder.success(stack);
      }
      return InteractionResultHolder.pass(stack);
   }

   private void useForHealthIncrease(Level world, Player player, ItemStack stack, SHPlayerDataHandler.PlayerData data, int levelRequirement) {
      data.incrementMaxHealth(2.0F);
      stack.shrink(1);
      spawnParticlesAndPlaySound(world, player);
      consumeLevels(player, levelRequirement);
      this.incrementUseStat(player);
      NetworkHandler.sendTo(NetworkHandler.dataSync(data, player), (ServerPlayer)player);
   }

   private static int getLevelsRequiredToUse(Player player, ItemStack stack, boolean healthIncreaseAllowed) {
      return player.getAbilities().instabuild ? 0 : Config.Items.Heart.xpCost;
   }

   private static void consumeLevels(Player player, int amount) {
      player.experienceLevel -= amount;
   }

   private static boolean isHealthIncreaseAllowed(SHPlayerDataHandler.PlayerData data) {
      return Config.Items.Heart.increaseHealth && (Config.Player.Health.maxHealth == 0 || data.getMaxHealth() < (float)Config.Player.Health.maxHealth);
   }

   private static void spawnParticlesAndPlaySound(Level world, Player player) {
      double particleX = player.getX();
      double particleY = player.getY() + (double)(0.65F * player.getBbHeight());
      double particleZ = player.getZ();
      for (int i = 0; i < 40 - 10 * ScalingHealth.getParticleSettings(); i++) {
         double xSpeed = 0.08 * ScalingHealth.random.nextGaussian();
         double ySpeed = 0.05 * ScalingHealth.random.nextGaussian();
         double zSpeed = 0.08 * ScalingHealth.random.nextGaussian();
         ScalingHealth.spawnParticles(EnumModParticles.HEART_CONTAINER, 1.0F, 0.0F, 0.0F, world, player, particleX, particleY, particleZ, xSpeed, ySpeed, zSpeed);
      }
      ScalingHealth.playSoundOnClient(player, ModSounds.HEART_CONTAINER_USE.get(), 0.5F, 1.0F + 0.1F * (float)ScalingHealth.random.nextGaussian());
   }
}
