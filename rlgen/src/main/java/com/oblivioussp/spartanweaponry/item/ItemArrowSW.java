package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.util.StringHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 1.12 ItemArrowSW (an ItemArrow, so every bow fires it): base damage and range multiplier; createArrow is overridden per arrow type.
 * The base createArrow is 1.12's EntityTippedArrow.setPotionEffect with a non-vanilla stack: a plain vanilla arrow.
 */
public class ItemArrowSW extends ArrowItem {
   protected final String regName;
   protected float baseDamage;
   protected float rangeMultiplier;

   public ItemArrowSW(String unlocName, float baseDmg, float rngMultiplier) {
      super(new Item.Properties());
      this.regName = unlocName;
      this.baseDamage = baseDmg;
      this.rangeMultiplier = rngMultiplier;
   }

   @Override
   public String getDescriptionId() {
      return StringHelper.getItemUnlocalizedName(this.regName) + ".name";
   }

   @Override
   public AbstractArrow createArrow(Level worldIn, ItemStack stack, LivingEntity shooter, ItemStack weapon) {
      return new Arrow(worldIn, shooter, new ItemStack(Items.ARROW), weapon);
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flagIn) {
      tooltip.add(Component.literal(ChatFormatting.DARK_AQUA + StringHelper.translateFormattedString("projectile.base_damage", "tooltip", "spartanweaponry",
         ChatFormatting.GRAY + "" + this.baseDamage)));
      tooltip.add(Component.literal(ChatFormatting.DARK_AQUA + StringHelper.translateFormattedString("projectile.range_multiplier", "tooltip", "spartanweaponry",
         ChatFormatting.GRAY + StringHelper.translateFormattedString("modifiers.longbow.speed_multiplier.value", "tooltip", "spartanweaponry", this.rangeMultiplier))));
      tooltip.add(Component.empty());
   }

   public float getRangeMultiplier() {
      return this.rangeMultiplier;
   }
}
