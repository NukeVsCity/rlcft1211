package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.entity.projectile.*;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;
import com.oblivioussp.spartanweaponry.util.StringHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;

/** 1.12 ItemArrowTipped: "Tipped <arrow> of <potion>" (item.spartanweaponry:proj_tipped.<potion>), potion tooltip at 1/8 duration. */
public class ItemArrowTipped extends ItemArrowSW {
   protected String baseName;

   public ItemArrowTipped(String unlocName, String baseUnlocName, float baseDmg, float rngMultiplier) {
      super(unlocName, baseDmg, rngMultiplier);
      this.baseName = baseUnlocName;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flagIn) {
      super.appendHoverText(stack, ctx, tooltip, flagIn);
      PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
      if (contents != null) {
         contents.addPotionTooltip(tooltip::add, 0.125F, ctx.tickRate());
      }
   }

   @Override
   public Component getName(ItemStack stack) {
      return tippedName(stack, this.baseName);
   }

   public static Component tippedName(ItemStack stack, String baseName) {
      PotionContents contents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
      String potion = contents.potion().map(h -> Potion.getName(contents.potion(), "")).orElse("empty");
      return Component.translatableWithFallback(String.format("item.%s:proj_tipped.%s", "spartanweaponry", potion), "Tipped %s",
         Component.translatable("item.spartanweaponry:" + baseName + ".name"));
   }
}
