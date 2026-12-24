package c4.champions.common.affix.affix;

import c4.champions.common.affix.core.AffixBase;
import c4.champions.common.affix.core.AffixCategory;
import c4.champions.common.affix.core.AffixNBT;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.config.ConfigHandler;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** 1.12 AffixShielding: every 2 s a 50% chance to toggle a shield that cancels all attacks (white SPELL_MOB particles while up) */
public class AffixShielding extends AffixBase {
   public AffixShielding() {
      super("shielding", AffixCategory.DEFENSE);
   }

   @Override
   public void onUpdate(Mob entity, IChampionship cap) {
      AffixNBT.Boolean shielding = AffixNBT.getData(cap, this.getIdentifier(), AffixNBT.Boolean::new);
      if (!entity.level().isClientSide) {
         if (entity.tickCount % 40 == 0 && entity.getRandom().nextFloat() < 0.5F) {
            shielding.mode = !shielding.mode;
            shielding.saveData(entity);
         }
      } else if (shielding.mode) {
         entity.level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 1.0F, 1.0F, 1.0F),
            entity.getX() + (entity.getRandom().nextDouble() - 0.5) * (double)entity.getBbWidth(),
            entity.getY() + entity.getRandom().nextDouble() * (double)entity.getBbHeight(),
            entity.getZ() + (entity.getRandom().nextDouble() - 0.5) * (double)entity.getBbWidth(), 1.0, 1.0, 1.0);
      }
   }

   @Override
   public void onAttacked(Mob entity, IChampionship cap, DamageSource source, float amount, LivingIncomingDamageEvent evt) {
      AffixNBT.Boolean shielding = AffixNBT.getData(cap, this.getIdentifier(), AffixNBT.Boolean::new);
      if (shielding.mode) {
         entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, entity.getSoundSource(), 1.0F, 1.0F);
         evt.setCanceled(true);
      }
   }
}
