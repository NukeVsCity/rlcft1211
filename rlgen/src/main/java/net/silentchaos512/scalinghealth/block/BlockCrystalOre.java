package net.silentchaos512.scalinghealth.block;

import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.core.HolderLookup;
import net.silentchaos512.scalinghealth.ScalingHealth;
import net.silentchaos512.scalinghealth.config.Config;
import net.silentchaos512.scalinghealth.init.ModItems;

/**
 * 1.12 ModBlocks.crystalOre: SilentLib BlockOreSL(crystalShard, harvest level 2, 1, 1, xp 1..5) with hardness 3, resistance 15,
 * "Quantity Dropped" shards (RLCraft 1), fortune bonus (fortune - 1) * rand - 1 (so Fortune III gives 1 or 2), silk touch drops the ore.
 */
public class BlockCrystalOre extends Block {
   private final int xpMin = 1;
   private final int xpMax = 5;

   public BlockCrystalOre() {
      // 1.12 setHardness(3) then setResistance(15): blockResistance 45, explosion resistance 45 / 5 = 9
      super(Block.Properties.of().mapColor(MapColor.STONE).strength(3.0F, 9.0F).sound(SoundType.STONE).requiresCorrectToolForDrops());
   }

   public int quantityDropped(Random random) {
      return Config.HEART_CRYSTAL_ORE_QUANTITY_DROPPED;
   }

   public float bonusAmount(int fortune, Random random) {
      return (float)(fortune - 1) * random.nextFloat() - 1.0F;
   }

   /** BlockOreSL.quantityDroppedWithBonus */
   public int quantityDroppedWithBonus(int fortune, Random random) {
      int quantity = this.quantityDropped(random);
      if (fortune > 0) {
         float bonus = this.bonusAmount(fortune, random);
         if (bonus < 0.0F) {
            bonus = 0.0F;
         }
         quantity = Math.round((float)quantity * (bonus + 1.0F));
      }
      return Mth.clamp(quantity, 0, 64);
   }

   private static int level(HolderLookup.Provider registries, net.minecraft.resources.ResourceKey<Enchantment> key, ItemStack tool) {
      if (tool == null || tool.isEmpty()) {
         return 0;
      }
      Holder<Enchantment> holder = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
      return EnchantmentHelper.getItemEnchantmentLevel(holder, tool);
   }

   @Override
   protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
      ItemStack tool = params.getOptionalParameter(LootContextParams.TOOL);
      HolderLookup.Provider registries = params.getLevel().registryAccess();
      if (level(registries, Enchantments.SILK_TOUCH, tool) > 0) {
         return List.of(new ItemStack(this));
      }
      int count = this.quantityDroppedWithBonus(level(registries, Enchantments.FORTUNE, tool), ScalingHealth.random);
      return count > 0 ? List.of(new ItemStack(ModItems.crystalShard.get(), count)) : List.of();
   }

   @Override
   public int getExpDrop(BlockState state, LevelAccessor level, BlockPos pos, @Nullable BlockEntity blockEntity, @Nullable Entity breaker, ItemStack tool) {
      if (level(level.registryAccess(), Enchantments.SILK_TOUCH, tool) > 0) {
         return 0;
      }
      return this.xpMin + ScalingHealth.random.nextInt(this.xpMax - this.xpMin + 1);
   }
}
