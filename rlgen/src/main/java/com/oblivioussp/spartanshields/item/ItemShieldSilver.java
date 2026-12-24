package com.oblivioussp.spartanshields.item;

import com.oblivioussp.spartanshields.util.StringHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 1.12 ItemShieldSilver: undead attackers take 2 damage when they hit the blocking player (3+ damage). */
public class ItemShieldSilver extends ItemShieldExtraMaterial implements IDamageShield {
   public ItemShieldSilver(String unlocName, int maxDamage, int enchantability, String materialOreDictName) {
      super(unlocName, maxDamage, enchantability, materialOreDictName);
   }

   @Override
   public void addEffectsTooltip(ItemStack stack, List<Component> tooltip) {
      tooltip.add(Component.literal(ChatFormatting.GOLD + StringHelper.translateFormattedString("onBlock", "tooltip", StringHelper.translateString("shieldSilver.desc", "tooltip"))));
   }

   @Override
   public void damageShield(ItemStack shieldStack, Player player, Entity attacker, float damage) {
      if (attacker instanceof LivingEntity living && living.getType().is(EntityTypeTags.UNDEAD)) {
         living.hurt(player.damageSources().playerAttack(player), 2.0F);
      }
   }
}
