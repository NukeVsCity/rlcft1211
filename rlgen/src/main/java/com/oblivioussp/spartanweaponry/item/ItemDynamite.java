package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.entity.projectile.EntityDynamite;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 1.12 ItemDynamite: throw a lit stick (velocity 0.75, inaccuracy 1). */
public class ItemDynamite extends ItemSW {
   public ItemDynamite(String unlocName) {
      super(unlocName);
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level worldIn, Player playerIn, InteractionHand handIn) {
      ItemStack itemstack = playerIn.getItemInHand(handIn);
      if (!playerIn.getAbilities().instabuild) {
         itemstack.shrink(1);
      }
      worldIn.playSound(null, playerIn.getX(), playerIn.getY(), playerIn.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.NEUTRAL, 0.5F,
         0.4F / (worldIn.getRandom().nextFloat() * 0.4F + 0.8F));
      worldIn.playSound(null, playerIn.getX(), playerIn.getY(), playerIn.getZ(), SoundEvents.TNT_PRIMED, SoundSource.NEUTRAL, 1.0F, 1.0F);
      if (!worldIn.isClientSide) {
         EntityDynamite dynamite = new EntityDynamite(worldIn, playerIn);
         dynamite.shoot(playerIn, playerIn.getXRot(), playerIn.getYRot(), 0.0F, 0.75F, 1.0F);
         worldIn.addFreshEntity(dynamite);
      }
      playerIn.awardStat(Stats.ITEM_USED.get(this));
      return InteractionResultHolder.success(itemstack);
   }
}
