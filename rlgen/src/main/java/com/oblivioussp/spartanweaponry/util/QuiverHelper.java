package com.oblivioussp.spartanweaponry.util;

import com.oblivioussp.spartanweaponry.init.ItemRegistrySW;
import com.oblivioussp.spartanweaponry.item.ItemBolt;
import com.oblivioussp.spartanweaponry.item.ItemCrossbow;
import com.oblivioussp.spartanweaponry.item.ItemQuiverArrow;
import com.oblivioussp.spartanweaponry.item.ItemQuiverBase;
import com.oblivioussp.spartanweaponry.item.ItemQuiverBolt;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/** 1.12 QuiverHelper (hotbar quivers; the Baubles body slot is not available) and the arrow pick up of EntityArrowMixin. */
public final class QuiverHelper {
   public static final List<IQuiverInfo> info = new ArrayList<>();

   private QuiverHelper() {
   }

   public static ItemStack findFirstOfType(Player player, IQuiverInfo info) {
      for (int i = 0; i < 9; i++) {
         ItemStack stack = player.getInventory().getItem(i);
         if (!stack.isEmpty() && info.isQuiver(stack)) {
            return stack;
         }
      }
      return ItemStack.EMPTY;
   }

   public static ItemStack findFirst(Player player) {
      for (int i = 0; i < 9; i++) {
         ItemStack stack = player.getInventory().getItem(i);
         if (!stack.isEmpty() && stack.getItem() instanceof ItemQuiverBase) {
            return stack;
         }
      }
      return ItemStack.EMPTY;
   }

   public static List<ItemStack> findValidQuivers(Player player) {
      List<ItemStack> result = new ArrayList<>();
      for (int i = 0; i < 9; i++) {
         ItemStack stack = player.getInventory().getItem(i);
         if (!stack.isEmpty() && stack.getItem() instanceof ItemQuiverBase) {
            result.add(stack);
         }
      }
      return result;
   }

   /**
    * 1.12 EntityArrowMixin.onCollideWithPlayer: an arrow lying on the ground goes into a collecting quiver (unless the same arrow item in
    * a hand still has room). Returns true when it was taken.
    */
   public static boolean collectArrow(AbstractArrow arrow, Player entityIn, ItemStack arrowStack) {
      if (arrow.level().isClientSide || arrow.pickup != AbstractArrow.Pickup.ALLOWED) {
         return false;
      }
      List<ItemStack> quivers = findValidQuivers(entityIn);
      ItemStack mainHand = entityIn.getMainHandItem();
      ItemStack offHand = entityIn.getOffhandItem();
      if (offHand.getItem() == arrowStack.getItem() && offHand.getCount() < offHand.getMaxStackSize()
         || mainHand.getItem() == arrowStack.getItem() && mainHand.getCount() < mainHand.getMaxStackSize()) {
         return false;
      }
      for (ItemStack quiver : quivers) {
         if (!arrowStack.isEmpty() && ((ItemQuiverBase)quiver.getItem()).isAmmoValid(arrowStack, quiver) && NBTHelper.getBoolean(quiver, ItemQuiverBase.NBT_AMMO_COLLECT)) {
            IItemHandler quiverHandler = ItemQuiverBase.handler(quiver);
            for (int i = 0; i < quiverHandler.getSlots(); i++) {
               arrowStack = quiverHandler.insertItem(i, arrowStack, false);
            }
         }
         if (arrowStack.isEmpty()) {
            entityIn.take(arrow, 1);
            arrow.discard();
            arrow.level().playSound(null, arrow.getX(), arrow.getY(), arrow.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F,
               (arrow.getRandom().nextFloat() - arrow.getRandom().nextFloat()) * 0.7F + 0.0F);
            return true;
         }
      }
      return false;
   }

   static {
      info.add(new IQuiverInfo() {
         @Override
         public boolean isQuiver(ItemStack stack) {
            return stack.getItem() instanceof ItemQuiverBolt;
         }

         @Override
         public boolean isWeapon(ItemStack stack) {
            return stack.getItem() instanceof ItemCrossbow;
         }

         @Override
         public boolean isAmmo(ItemStack stack) {
            return stack.getItem() instanceof ItemBolt;
         }
      });
      info.add(new IQuiverInfo() {
         @Override
         public boolean isQuiver(ItemStack stack) {
            return stack.getItem() instanceof ItemQuiverArrow;
         }

         @Override
         public boolean isWeapon(ItemStack stack) {
            return stack.getItem() instanceof BowItem;
         }

         @Override
         public boolean isAmmo(ItemStack stack) {
            return stack.getItem() instanceof ArrowItem;
         }
      });
   }

   public interface IQuiverInfo {
      boolean isQuiver(ItemStack stack);

      boolean isWeapon(ItemStack stack);

      boolean isAmmo(ItemStack stack);
   }
}
