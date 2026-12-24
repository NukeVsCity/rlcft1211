package com.oblivioussp.spartanweaponry.mixin;

import com.oblivioussp.spartanweaponry.util.IDamageSourceArmorPiercing;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 1.12 EntityLivingBaseMixin.applyArmorCalculations: the armour piercing part of the damage skips armour. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
   @Shadow
   protected abstract void hurtArmor(DamageSource source, float damage);

   @Inject(method = "getDamageAfterArmorAbsorb", at = @At("HEAD"), cancellable = true)
   private void spartanweaponry$armorPiercing(DamageSource source, float damage, CallbackInfoReturnable<Float> cir) {
      if (source instanceof IDamageSourceArmorPiercing piercing && !source.is(DamageTypeTags.BYPASSES_ARMOR)) {
         LivingEntity self = (LivingEntity)(Object)this;
         this.hurtArmor(source, damage);
         float percentage = Mth.clamp(piercing.getPercentage(), 0.0F, 1.0F);
         float armorPiercingDamage = damage * percentage;
         float regularDamage = damage - armorPiercingDamage;
         float reducedDamage = CombatRules.getDamageAfterAbsorb(self, regularDamage, source, (float)self.getArmorValue(),
            (float)self.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
         cir.setReturnValue(armorPiercingDamage + reducedDamage);
      }
   }
}
