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

/** 1.12 ItemBoltDiamond */
public class ItemBoltDiamond extends ItemBolt {
   public ItemBoltDiamond(String unlocName) {
      super(unlocName, ConfigHandler.boltDiamondBaseDamage, ConfigHandler.boltDiamondRangeMultiplier, ConfigHandler.boltDiamondArmorPiercingFactor);
   }

   @Override
   public EntityBolt createBolt(Level worldIn, ItemStack stack, LivingEntity shooter) {
      EntityBoltTipped bolt = new EntityBoltDiamond(worldIn, shooter);
      bolt.setDamage(this.baseDamage);
      bolt.setPotionEffect(stack);
      return bolt;
   }

   @Override
   public boolean isInfinite(ItemStack stack, ItemStack crossbow, Player player) {
      return false;
   }
}
