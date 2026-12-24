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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantments;
import com.oblivioussp.spartanweaponry.util.EnchHelper;

/** 1.12 ItemBolt: crossbow ammo (base damage, range multiplier, armour piercing factor); the plain bolt is infinite with Infinity. */
public class ItemBolt extends ItemSW {
   protected float baseDamage;
   protected float rangeMultiplier;
   protected float armorPiercingFactor;

   public ItemBolt(String unlocName, float baseDmg, float rngMultiplier, float armPrcFactor) {
      super(unlocName);
      this.baseDamage = baseDmg;
      this.rangeMultiplier = rngMultiplier;
      this.armorPiercingFactor = armPrcFactor;
   }

   public EntityBolt createBolt(Level worldIn, ItemStack stack, LivingEntity shooter) {
      EntityBoltTipped bolt = new EntityBoltTipped(worldIn, shooter);
      bolt.setDamage(this.baseDamage);
      bolt.setPotionEffect(stack);
      return bolt;
   }

   public boolean isInfinite(ItemStack stack, ItemStack crossbow, Player player) {
      int enchant = EnchHelper.level(crossbow, Enchantments.INFINITY);
      return enchant > 0 && this.getClass() == ItemBolt.class;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flagIn) {
      tooltip.add(Component.literal(ChatFormatting.DARK_AQUA + StringHelper.translateFormattedString("projectile.base_damage", "tooltip", "spartanweaponry",
         ChatFormatting.GRAY + "" + this.baseDamage)));
      tooltip.add(Component.literal(ChatFormatting.DARK_AQUA + StringHelper.translateFormattedString("projectile.range_multiplier", "tooltip", "spartanweaponry",
         ChatFormatting.GRAY + "" + StringHelper.translateFormattedString("projectile.range_multiplier.value", "tooltip", "spartanweaponry", this.rangeMultiplier))));
      tooltip.add(Component.literal(ChatFormatting.DARK_AQUA + StringHelper.translateFormattedString("projectile.armor_piercing_factor", "tooltip", "spartanweaponry",
         ChatFormatting.GRAY + "" + StringHelper.translateFormattedString("projectile.armor_piercing_factor.value", "tooltip", "spartanweaponry", this.armorPiercingFactor * 100.0F))));
      tooltip.add(Component.empty());
   }

   public float getRangeMultiplier() {
      return this.rangeMultiplier;
   }

   public float getArmorPiercingFactor() {
      return this.armorPiercingFactor;
   }
}
