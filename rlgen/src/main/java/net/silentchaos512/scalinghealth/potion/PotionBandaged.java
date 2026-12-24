package net.silentchaos512.scalinghealth.potion;

import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.common.EffectCure;
import net.minecraft.world.effect.MobEffectInstance;
import net.silentchaos512.scalinghealth.ScalingHealth;
import net.silentchaos512.scalinghealth.config.Config;
import net.silentchaos512.scalinghealth.utils.SHPlayerDataHandler;

/**
 * 1.12 PotionBandaged: heals 0.5% of max health per level every second, -25% speed (total multiplier, not scaled by the level), no
 * curative items. 1.12 removed the effect inside performEffect once at full health (and still healed); 1.21 removes it on a false return.
 */
public class PotionBandaged extends MobEffect {
   private static final float BASE_HEAL_RATE = 0.005F;
   private static final double SPEED_MODIFIER = -0.25;

   public PotionBandaged() {
      super(MobEffectCategory.BENEFICIAL, 16243885);
      // 1.12 UUID 732486d8-f730-41a2-868f-eb988738986f; getAttributeModifierAmount ignores the amplifier
      this.addAttributeModifier(Attributes.MOVEMENT_SPEED, ResourceLocation.fromNamespaceAndPath(ScalingHealth.MOD_ID_LOWER, "bandaged_speed"),
         AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, amplifier -> SPEED_MODIFIER);
   }

   @Override
   public boolean applyEffectTick(LivingEntity entityLiving, int amplifier) {
      boolean keep = !(entityLiving.getHealth() >= entityLiving.getMaxHealth());
      float healAmount = BASE_HEAL_RATE * entityLiving.getMaxHealth() * (float)(amplifier + 1);
      SHPlayerDataHandler.heal(entityLiving, healAmount, Config.Items.healingItemFireEvent);
      return keep;
   }

   @Override
   public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
      return duration % 20 == 0;
   }

   @Override
   public void fillEffectCures(Set<EffectCure> cures, MobEffectInstance effectInstance) {
      // getCurativeItems: empty
   }
}
