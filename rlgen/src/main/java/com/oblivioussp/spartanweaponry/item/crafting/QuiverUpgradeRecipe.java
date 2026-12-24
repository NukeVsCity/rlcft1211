package com.oblivioussp.spartanweaponry.item.crafting;

import com.mojang.serialization.MapCodec;
import com.oblivioussp.spartanweaponry.init.RecipeRegistry;
import com.oblivioussp.spartanweaponry.item.ItemQuiverBase;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.neoforged.neoforge.items.IItemHandler;

/** 1.12 QuiverUpgradeRecipe: a shaped recipe whose result quiver keeps the ammo of the input quiver (slot by slot). */
public class QuiverUpgradeRecipe extends ShapedRecipe {
   public QuiverUpgradeRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result, boolean notify) {
      super(group, category, pattern, result, notify);
   }

   @Override
   public ItemStack assemble(CraftingInput inv, HolderLookup.Provider registries) {
      ItemStack resultStack = super.assemble(inv, registries);
      ItemStack quiverStack = ItemStack.EMPTY;
      for (int i = 0; i < inv.size(); i++) {
         ItemStack stack = inv.getItem(i);
         if (stack.getItem() instanceof ItemQuiverBase) {
            quiverStack = stack;
            break;
         }
      }
      if (!quiverStack.isEmpty() && resultStack.getItem() instanceof ItemQuiverBase) {
         IItemHandler itemHandler = ItemQuiverBase.handler(quiverStack);
         IItemHandler resultItemHandler = ItemQuiverBase.handler(resultStack);
         for (int ix = 0; ix < itemHandler.getSlots(); ix++) {
            ItemStack stack = itemHandler.getStackInSlot(ix);
            if (!stack.isEmpty()) {
               resultItemHandler.insertItem(ix, stack.copy(), false);
            }
         }
         if (quiverStack.has(DataComponents.CUSTOM_DATA)) {
            resultStack.set(DataComponents.CUSTOM_DATA, quiverStack.get(DataComponents.CUSTOM_DATA));
         }
      }
      return resultStack;
   }

   @Override
   public RecipeSerializer<?> getSerializer() {
      return RecipeRegistry.QUIVER_UPGRADE.get();
   }

   private static QuiverUpgradeRecipe of(ShapedRecipe r) {
      return new QuiverUpgradeRecipe(r.getGroup(), r.category(), r.pattern, r.getResultItem(null), r.showNotification());
   }

   public static class Serializer implements RecipeSerializer<QuiverUpgradeRecipe> {
      private static final MapCodec<QuiverUpgradeRecipe> CODEC = ShapedRecipe.Serializer.CODEC.xmap(QuiverUpgradeRecipe::of, r -> r);
      private static final StreamCodec<RegistryFriendlyByteBuf, QuiverUpgradeRecipe> STREAM_CODEC = ShapedRecipe.Serializer.STREAM_CODEC.map(QuiverUpgradeRecipe::of, r -> r);

      @Override
      public MapCodec<QuiverUpgradeRecipe> codec() {
         return CODEC;
      }

      @Override
      public StreamCodec<RegistryFriendlyByteBuf, QuiverUpgradeRecipe> streamCodec() {
         return STREAM_CODEC;
      }
   }
}
