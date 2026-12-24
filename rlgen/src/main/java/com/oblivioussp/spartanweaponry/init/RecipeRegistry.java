package com.oblivioussp.spartanweaponry.init;

import com.oblivioussp.spartanweaponry.item.crafting.QuiverUpgradeRecipe;
import com.oblivioussp.spartanweaponry.item.crafting.RecipeTippedProjectile;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 1.12 RecipeRegistry: the code recipes (tipped projectiles, quiver upgrades) as recipe serializers used by data recipes. */
public final class RecipeRegistry {
   public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, "spartanweaponry");
   public static final DeferredHolder<RecipeSerializer<?>, RecipeTippedProjectile.Serializer> TIPPED_PROJECTILE = SERIALIZERS.register("tipped_projectile",
      RecipeTippedProjectile.Serializer::new);
   public static final DeferredHolder<RecipeSerializer<?>, QuiverUpgradeRecipe.Serializer> QUIVER_UPGRADE = SERIALIZERS.register("quiver_upgrade",
      QuiverUpgradeRecipe.Serializer::new);

   private RecipeRegistry() {
   }
}
