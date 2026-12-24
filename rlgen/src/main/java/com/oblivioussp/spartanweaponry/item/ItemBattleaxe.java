package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.WeaponProperties;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;
import java.util.List;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.component.Tool;

/**
 * 1.12 ItemBattleaxe: an axe (setHarvestLevel("axe", material level)): material efficiency on axe blocks and on wood/plants/vines, 1
 * elsewhere.
 */
public class ItemBattleaxe extends ItemWeaponBase {
   public ItemBattleaxe(String unlocName, ToolMaterialEx material) {
      super(unlocName, material, material.getMaterial(), new Tool(List.of(Tool.Rule.deniesDrops(material.getMaterial().getIncorrectBlocksForDrops()),
            Tool.Rule.minesAndDrops(BlockTags.MINEABLE_WITH_AXE, material.getEfficiency()), Tool.Rule.overrideSpeed(BlockTags.SWORD_EFFICIENT, material.getEfficiency())),
            1.0F, 2),
         ConfigHandler.damageBaseBattleaxe, ConfigHandler.damageMultiplierBattleaxe, ConfigHandler.speedBattleaxe, WeaponProperties.TWO_HANDED_1,
         WeaponProperties.VERSATILE);
      this.displayName = "battleaxe_custom";
   }

   public ItemBattleaxe(String unlocName, String externalModId, ToolMaterialEx material) {
      this(unlocName, material);
      this.modId = externalModId;
   }
}
