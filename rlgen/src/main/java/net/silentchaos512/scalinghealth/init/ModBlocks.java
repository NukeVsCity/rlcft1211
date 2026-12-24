package net.silentchaos512.scalinghealth.init;

import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.scalinghealth.ScalingHealth;
import net.silentchaos512.scalinghealth.block.BlockCrystalOre;

/** 1.12 ModBlocks */
public class ModBlocks {
   public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ScalingHealth.MOD_ID_LOWER);
   public static final DeferredBlock<BlockCrystalOre> crystalOre = BLOCKS.register("crystalore", BlockCrystalOre::new);
}
