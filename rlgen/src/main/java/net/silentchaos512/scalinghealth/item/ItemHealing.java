package net.silentchaos512.scalinghealth.item;

import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.silentchaos512.scalinghealth.ScalingHealth;
import net.silentchaos512.scalinghealth.init.ModPotions;

/** 1.12 ItemHealing (scalinghealth:healingitem, meta 0 bandage, 1 medkit; the meta is the scalinghealth:metadata component). */
public class ItemHealing extends Item {
   private static final int USE_TIME = 100;

   public ItemHealing() {
      super(new Item.Properties().stacksTo(4));
   }

   @Override
   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.BOW;
   }

   @Override
   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return USE_TIME;
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level worldIn, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (player.getHealth() < player.getMaxHealth() && !player.hasEffect(ModPotions.bandaged)) {
         player.startUsingItem(hand);
         return InteractionResultHolder.success(stack);
      }
      return InteractionResultHolder.fail(stack);
   }

   @Override
   public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity entityLiving) {
      if (!world.isClientSide) {
         ItemHealing.Type healingType = ItemHealing.Type.clampMeta(ScalingHealth.getMetadata(stack));
         entityLiving.addEffect(new MobEffectInstance(ModPotions.bandaged, healingType.effectDuration, healingType.amplifier, false, false));
         stack.shrink(1);
      }
      return stack;
   }

   @Override
   public void onUseTick(Level level, LivingEntity player, ItemStack stack, int count) {
      if (count % 10 == 0) {
         player.playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.25F, (float)(1.1F + 0.05F * ScalingHealth.random.nextGaussian()));
      }
   }

   @Override
   public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> list, TooltipFlag flagIn) {
      ItemHealing.Type healingType = ItemHealing.Type.clampMeta(ScalingHealth.getMetadata(stack));
      list.add(Component.translatable("item.scalinghealth.healingitem.healingValue", (int)(healingType.healPercentage * 100.0F), healingType.effectDuration / 20));
      list.add(Component.translatable("item.scalinghealth.healingitem.howToUse", 5));
   }

   @Override
   public String getDescriptionId(ItemStack stack) {
      return "item.scalinghealth." + ItemHealing.Type.clampMeta(ScalingHealth.getMetadata(stack)).getItemName();
   }

   public enum Type {
      BANDAGE(0.3F, 1),
      MEDKIT(0.7F, 4);

      public final float healPercentage;
      public final int effectDuration;
      public final int amplifier;

      Type(float healPercentage, int speed) {
         this.healPercentage = healPercentage;
         this.effectDuration = (int)(healPercentage * 100.0F * 20.0F * 2.0F / (float)speed);
         this.amplifier = speed - 1;
      }

      public static ItemHealing.Type clampMeta(int unclampedMetadata) {
         return values()[Mth.clamp(unclampedMetadata, 0, values().length - 1)];
      }

      public String getItemName() {
         return this.name().toLowerCase(Locale.ROOT);
      }

      public int getItemDamage() {
         return this.ordinal();
      }
   }
}
