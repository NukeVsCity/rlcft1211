package c4.champions.common.affix.affix;

import c4.champions.common.affix.core.AffixBase;
import c4.champions.common.affix.core.AffixCategory;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.config.ConfigHandler;
import c4.champions.common.init.ChampionsRegistry;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * 1.12 AffixReflecting: 10-50% (RLCraft) of the damage taken goes back to the attacker. 1.12 renamed the attack's own damage source to
 * "reflecting" and marked it as thorns before reusing it; here a champions:reflecting source with the same attacker and direct entity
 * is used (death message "death.attack.reflecting").
 */
public class AffixReflecting extends AffixBase {
   public AffixReflecting() {
      super("reflecting", AffixCategory.OFFENSE);
      NeoForge.EVENT_BUS.register(this);
   }

   @SubscribeEvent
   public void onDamagedEvent(LivingDamageEvent.Pre evt) {
      if (!ConfigHandler.affix.reflecting.killingBlow && evt.getSource().is(ChampionsRegistry.REFLECTING_DAMAGE)) {
         LivingEntity living = evt.getEntity();
         float currentDamage = evt.getNewDamage();
         if (currentDamage >= living.getHealth()) {
            evt.setNewDamage(living.getHealth() - 1.0F);
         }
      }
   }

   @Override
   public float onDamaged(Mob entity, IChampionship cap, DamageSource source, float amount, float newAmount) {
      if (source.getEntity() instanceof LivingEntity entityLivingBase) {
         // 1.12 also skipped indirect thorns sources, which vanilla never makes
         if (source.is(ChampionsRegistry.REFLECTING_DAMAGE)) {
            return newAmount;
         }
         float min = (float)ConfigHandler.affix.reflecting.minimumPerc;
         DamageSource reflected = new DamageSource(entity.level().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE)
            .getHolderOrThrow(ChampionsRegistry.REFLECTING_DAMAGE), source.getDirectEntity(), source.getEntity());
         entityLivingBase.hurt(reflected, (float)Math.min(
            (double)amount * ((double)entity.getRandom().nextFloat() * (ConfigHandler.affix.reflecting.maximumPerc - (double)min) + (double)min),
            ConfigHandler.affix.reflecting.maxDamage));
      }
      return newAmount;
   }
}
