package com.oblivioussp.spartanweaponry.item.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.oblivioussp.spartanweaponry.init.RecipeRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** 1.12 RecipeTippedProjectile: 8 projectiles around a lingering potion make 8 tipped ones (data recipes spartanweaponry:*_tipped). */
public class RecipeTippedProjectile extends CustomRecipe {
   protected final Item projectileIn;
   protected final Item projectileOut;

   public RecipeTippedProjectile(Item projIn, Item projOut) {
      super(CraftingBookCategory.MISC);
      this.projectileIn = projIn;
      this.projectileOut = projOut;
   }

   @Override
   public boolean matches(CraftingInput inv, Level worldIn) {
      if (inv.width() == 3 && inv.height() == 3) {
         for (int i = 0; i < inv.width(); i++) {
            for (int j = 0; j < inv.height(); j++) {
               Item item = inv.getItem(i, j).getItem();
               if (i == 1 && j == 1) {
                  if (item != Items.LINGERING_POTION) {
                     return false;
                  }
               } else if (item != this.projectileIn) {
                  return false;
               }
            }
         }
         return true;
      }
      return false;
   }

   @Override
   public ItemStack assemble(CraftingInput inv, HolderLookup.Provider registries) {
      ItemStack potion = inv.getItem(1, 1);
      if (potion.is(Items.LINGERING_POTION)) {
         ItemStack result = new ItemStack(this.projectileOut, 8);
         result.set(DataComponents.POTION_CONTENTS, potion.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY));
         return result;
      }
      return ItemStack.EMPTY;
   }

   @Override
   public boolean canCraftInDimensions(int width, int height) {
      return width >= 2 && height >= 2;
   }

   @Override
   public RecipeSerializer<?> getSerializer() {
      return RecipeRegistry.TIPPED_PROJECTILE.get();
   }

   public static class Serializer implements RecipeSerializer<RecipeTippedProjectile> {
      private static final MapCodec<RecipeTippedProjectile> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
         BuiltInRegistries.ITEM.byNameCodec().fieldOf("input").forGetter(r -> r.projectileIn),
         BuiltInRegistries.ITEM.byNameCodec().fieldOf("output").forGetter(r -> r.projectileOut)).apply(i, RecipeTippedProjectile::new));
      private static final StreamCodec<RegistryFriendlyByteBuf, RecipeTippedProjectile> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.registry(net.minecraft.core.registries.Registries.ITEM), r -> r.projectileIn,
         ByteBufCodecs.registry(net.minecraft.core.registries.Registries.ITEM), r -> r.projectileOut, RecipeTippedProjectile::new);

      @Override
      public MapCodec<RecipeTippedProjectile> codec() {
         return CODEC;
      }

      @Override
      public StreamCodec<RegistryFriendlyByteBuf, RecipeTippedProjectile> streamCodec() {
         return STREAM_CODEC;
      }
   }
}
