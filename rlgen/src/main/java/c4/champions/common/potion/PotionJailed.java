package c4.champions.common.potion;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** 1.12 PotionJailed: +1 knockback resistance (modifier 2e1d5db6-...), movement input cleared on the client */
public class PotionJailed extends MobEffect {
   public PotionJailed() {
      super(MobEffectCategory.HARMFUL, 0);
      this.addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, ResourceLocation.fromNamespaceAndPath("champions", "jailed"), 1.0,
         AttributeModifier.Operation.ADD_VALUE);
   }
}
