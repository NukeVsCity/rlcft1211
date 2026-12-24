package meldexun.reachfix.util;

import meldexun.reachfix.ReachFix;
import meldexun.reachfix.config.ReachFixConfig;
import meldexun.reachfix.integration.SpartanWeaponry;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

/** 1.12 ReachFixUtil. */
public class ReachFixUtil {
   private static final ResourceLocation REACH_ID = ResourceLocation.fromNamespaceAndPath("reachfix", "base_reach");
   private static final ResourceLocation ENTITY_REACH_ID = ResourceLocation.fromNamespaceAndPath("reachfix", "base_entity_reach");
   private static final ResourceLocation SPARTAN_ID = ResourceLocation.fromNamespaceAndPath("reachfix", "spartan_reach");
   /** 1.21 vanilla: creative mode adds 0.5 block and 2.0 entity interaction range on top of the bases 4.5 and 3.0 */
   private static final double VANILLA_BLOCK = 4.5;
   private static final double VANILLA_ENTITY = 3.0;
   private static final double VANILLA_CREATIVE_BLOCK = 0.5;
   private static final double VANILLA_CREATIVE_ENTITY = 2.0;

   public static void updateBaseReachModifier(Player player) {
      updateBaseReachModifier(player, player.isCreative());
   }

   /**
    * 1.12: REACH_DISTANCE (base 5) + modifier (reach - 5). Entity reach was block reach + (entityReach - reach). Here: the two 1.21
    * attributes get the modifiers that give the same totals, plus the main-hand Spartan reach bonus on both.
    */
   public static void updateBaseReachModifier(Player player, boolean creative) {
      ReachFixConfig config = ReachFixConfig.getInstance();
      double block = (creative ? config.reachCreative - VANILLA_CREATIVE_BLOCK : config.reach) - VANILLA_BLOCK;
      double entity = (creative ? config.entityReachCreative - VANILLA_CREATIVE_ENTITY : config.entityReach) - VANILLA_ENTITY;
      double spartan = ReachFix.isSpartanWeaponryInstalled ? SpartanWeaponry.getReachBonus(player, InteractionHand.MAIN_HAND) : 0.0;
      set(player, Attributes.BLOCK_INTERACTION_RANGE, REACH_ID, block);
      set(player, Attributes.ENTITY_INTERACTION_RANGE, ENTITY_REACH_ID, entity);
      set(player, Attributes.BLOCK_INTERACTION_RANGE, SPARTAN_ID, spartan);
      set(player, Attributes.ENTITY_INTERACTION_RANGE, SPARTAN_ID, spartan);
   }

   private static void set(Player player, Holder<Attribute> attr, ResourceLocation id, double value) {
      AttributeInstance inst = player.getAttribute(attr);
      if (inst == null) {
         return;
      }
      AttributeModifier old = inst.getModifier(id);
      if (old != null && old.amount() == value) {
         return;
      }
      inst.removeModifier(id);
      if (value != 0.0) {
         inst.addTransientModifier(new AttributeModifier(id, value, AttributeModifier.Operation.ADD_VALUE));
      }
   }

   /** the main-hand Spartan bonus is in the attribute; for the off hand swap it for the off-hand item's */
   private static double handCorrection(Player player, InteractionHand hand) {
      if (hand == InteractionHand.MAIN_HAND || !ReachFix.isSpartanWeaponryInstalled) {
         return 0.0;
      }
      return SpartanWeaponry.getReachBonus(player, InteractionHand.OFF_HAND) - SpartanWeaponry.getReachBonus(player, InteractionHand.MAIN_HAND);
   }

   public static double getBlockReach(Player player, InteractionHand hand) {
      return player.blockInteractionRange() + handCorrection(player, hand);
   }

   public static double getEntityReach(Player player, InteractionHand hand) {
      return Math.max(player.entityInteractionRange() + handCorrection(player, hand), 0.0);
   }
}
