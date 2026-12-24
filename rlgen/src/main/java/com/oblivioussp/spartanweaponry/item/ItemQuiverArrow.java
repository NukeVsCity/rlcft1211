package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.util.StringHelper;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** 1.12 ItemQuiverArrow: holds any ItemArrow */
public class ItemQuiverArrow extends ItemQuiverBase {
   public ItemQuiverArrow(String unlocName, int inventorySize) {
      super(unlocName, inventorySize);
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flagIn) {
      tooltip.add(Component.literal(StringHelper.translateString("quiver_arrow.desc", "tooltip", "spartanweaponry")));
      super.appendHoverText(stack, ctx, tooltip, flagIn);
   }

   @Override
   public boolean isAmmoValid(ItemStack ammo, ItemStack quiver) {
      return ammo.getItem() instanceof ArrowItem;
   }
}
