package com.elenai.elenaidodge.event;

import com.elenai.elenaidodge.ElenaiDodge;
import com.elenai.elenaidodge.ModConfig;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** 1.12 InvincibilityEventListener (LivingAttackEvent). RLCraft sets Invincibility Ticks to 0, so it never cancels. */
public class InvincibilityEventListener {
   @SubscribeEvent
   public void onHit(LivingIncomingDamageEvent event) {
      if (event.getEntity() instanceof Player player && (event.getSource().is(DamageTypeTags.IS_PROJECTILE)
         || event.getSource().getMsgId().contains("player") || event.getSource().getMsgId().contains("mob"))) {
         if (ElenaiDodge.caps(player).invincibility > 0 && ModConfig.common.balance.invincibilityTicks > 0) {
            event.setCanceled(true);
         }
      }
   }
}
