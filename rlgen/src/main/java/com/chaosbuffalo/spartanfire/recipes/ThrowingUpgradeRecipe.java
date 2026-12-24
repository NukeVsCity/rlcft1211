package com.chaosbuffalo.spartanfire.recipes;

import com.chaosbuffalo.spartanfire.init.ItemRegistrySFire;
import com.github.alexthe666.iceandfire.core.ModItems;
import com.mojang.serialization.MapCodec;
import com.oblivioussp.spartanweaponry.util.NBTHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 1.12 FireIceThrowingRecipes ("fireice_throwing") and VenomThrowingRecipes ("venom_throwing"): exactly two stacks, the catalyst (fire /
 * ice dragon blood, myrmex stinger) and an undamaged original throwing weapon of the base material; the result is a new weapon (ammo and
 * enchantments are not carried over, as in 1.12).
 */
public class ThrowingUpgradeRecipe extends CustomRecipe {
   public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, "spartanfire");
   public static final DeferredHolder<RecipeSerializer<?>, Serializer> FIREICE = SERIALIZERS.register("fireice_throwing", () -> new Serializer(false));
   public static final DeferredHolder<RecipeSerializer<?>, Serializer> VENOM = SERIALIZERS.register("venom_throwing", () -> new Serializer(true));
   private static final String[] TYPES = {"throwing_axe", "throwing_knife", "javelin", "boomerang"};
   private final boolean venom;

   public ThrowingUpgradeRecipe(boolean venom) {
      super(CraftingBookCategory.EQUIPMENT);
      this.venom = venom;
   }

   private Item output(Item catalyst, Item weapon) {
      for (String t : TYPES) {
         if (this.venom) {
            for (String m : new String[]{"desert", "jungle"}) {
               if (catalyst == ModItems.myrmex_stinger && weapon == ItemRegistrySFire.get(t + "_" + m) && !t.equals("throwing_axe")) {
                  return ItemRegistrySFire.get(t + "_" + m + "_venom");
               }
            }
         } else if (weapon == ItemRegistrySFire.get(t + "_dragonbone")) {
            if (catalyst == ModItems.fire_dragon_blood) {
               return ItemRegistrySFire.get(t + "_fire_dragonbone");
            }
            if (catalyst == ModItems.ice_dragon_blood) {
               return ItemRegistrySFire.get(t + "_ice_dragonbone");
            }
         }
      }
      return null;
   }

   private boolean isCatalyst(Item item) {
      return this.venom ? item == ModItems.myrmex_stinger : item == ModItems.fire_dragon_blood || item == ModItems.ice_dragon_blood;
   }

   /** validInput: [catalyst, weapon] */
   private ItemStack[] validInput(CraftingInput inv) {
      List<ItemStack> stacks = new ArrayList<>();
      for (int i = 0; i < inv.size(); i++) {
         if (!inv.getItem(i).isEmpty()) {
            stacks.add(inv.getItem(i));
         }
      }
      if (stacks.size() != 2) {
         return null;
      }
      ItemStack catalyst = null;
      ItemStack weapon = null;
      for (ItemStack s : stacks) {
         if (this.isCatalyst(s.getItem())) {
            catalyst = s;
         } else if (!s.isDamaged() && NBTHelper.getBoolean(s, "Original")) {
            weapon = s;
         } else {
            return null;
         }
      }
      if (catalyst == null || weapon == null || this.output(catalyst.getItem(), weapon.getItem()) == null) {
         return null;
      }
      return new ItemStack[]{catalyst, weapon};
   }

   @Override
   public boolean matches(CraftingInput inv, Level worldIn) {
      return this.validInput(inv) != null;
   }

   @Override
   public ItemStack assemble(CraftingInput inv, HolderLookup.Provider registries) {
      ItemStack[] in = this.validInput(inv);
      return in == null ? ItemStack.EMPTY : new ItemStack(this.output(in[0].getItem(), in[1].getItem()));
   }

   @Override
   public boolean canCraftInDimensions(int width, int height) {
      return width * height >= 2;
   }

   @Override
   public RecipeSerializer<?> getSerializer() {
      return this.venom ? VENOM.get() : FIREICE.get();
   }

   public static class Serializer implements RecipeSerializer<ThrowingUpgradeRecipe> {
      private final MapCodec<ThrowingUpgradeRecipe> codec;
      private final StreamCodec<RegistryFriendlyByteBuf, ThrowingUpgradeRecipe> streamCodec;

      Serializer(boolean venom) {
         // one instance: StreamCodec.unit only encodes the very object it was given
         ThrowingUpgradeRecipe instance = new ThrowingUpgradeRecipe(venom);
         this.codec = MapCodec.unit(instance);
         this.streamCodec = StreamCodec.unit(instance);
      }

      @Override
      public MapCodec<ThrowingUpgradeRecipe> codec() {
         return this.codec;
      }

      @Override
      public StreamCodec<RegistryFriendlyByteBuf, ThrowingUpgradeRecipe> streamCodec() {
         return this.streamCodec;
      }
   }
}
