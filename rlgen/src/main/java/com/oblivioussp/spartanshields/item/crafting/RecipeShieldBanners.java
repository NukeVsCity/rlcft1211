package com.oblivioussp.spartanshields.item.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 1.12 RecipeShieldBanners: a tower shield without patterns + a banner = the shield with the banner's colour and patterns. */
public class RecipeShieldBanners extends CustomRecipe {
   public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, "spartanshields");
   public static final DeferredHolder<RecipeSerializer<?>, Serializer> SERIALIZER = SERIALIZERS.register("shield_banners", Serializer::new);
   protected final Item shieldItem;

   public RecipeShieldBanners(Item shield) {
      super(CraftingBookCategory.EQUIPMENT);
      this.shieldItem = shield;
   }

   private static boolean hasPatterns(ItemStack s) {
      BannerPatternLayers l = s.get(DataComponents.BANNER_PATTERNS);
      return s.has(DataComponents.BASE_COLOR) || l != null && !l.layers().isEmpty();
   }

   @Override
   public boolean matches(CraftingInput inv, Level worldIn) {
      ItemStack shield = ItemStack.EMPTY;
      ItemStack banner = ItemStack.EMPTY;
      for (int i = 0; i < inv.size(); i++) {
         ItemStack s = inv.getItem(i);
         if (!s.isEmpty()) {
            if (s.getItem() instanceof BannerItem) {
               if (!banner.isEmpty()) {
                  return false;
               }
               banner = s;
            } else {
               if (s.getItem() != this.shieldItem || !shield.isEmpty() || hasPatterns(s)) {
                  return false;
               }
               shield = s;
            }
         }
      }
      return !shield.isEmpty() && !banner.isEmpty();
   }

   @Override
   public ItemStack assemble(CraftingInput inv, HolderLookup.Provider registries) {
      ItemStack banner = ItemStack.EMPTY;
      ItemStack shield = ItemStack.EMPTY;
      for (int i = 0; i < inv.size(); i++) {
         ItemStack s = inv.getItem(i);
         if (s.getItem() instanceof BannerItem) {
            banner = s;
         } else if (s.getItem() == this.shieldItem) {
            shield = s.copy();
         }
      }
      if (shield.isEmpty() || banner.isEmpty()) {
         return shield;
      }
      shield.set(DataComponents.BANNER_PATTERNS, banner.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY));
      shield.set(DataComponents.BASE_COLOR, ((BannerItem)banner.getItem()).getColor());
      return shield;
   }

   @Override
   public boolean canCraftInDimensions(int width, int height) {
      return width * height >= 2;
   }

   @Override
   public RecipeSerializer<?> getSerializer() {
      return SERIALIZER.get();
   }

   public static class Serializer implements RecipeSerializer<RecipeShieldBanners> {
      private static final MapCodec<RecipeShieldBanners> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
         BuiltInRegistries.ITEM.byNameCodec().fieldOf("shield").forGetter(r -> r.shieldItem)).apply(i, RecipeShieldBanners::new));
      private static final StreamCodec<RegistryFriendlyByteBuf, RecipeShieldBanners> STREAM_CODEC = ByteBufCodecs.registry(Registries.ITEM)
         .map(RecipeShieldBanners::new, r -> r.shieldItem);

      @Override
      public MapCodec<RecipeShieldBanners> codec() {
         return CODEC;
      }

      @Override
      public StreamCodec<RegistryFriendlyByteBuf, RecipeShieldBanners> streamCodec() {
         return STREAM_CODEC;
      }
   }
}
