package c4.champions.common.affix.affix;

import c4.champions.common.affix.core.AffixBase;
import c4.champions.common.affix.core.AffixCategory;
import c4.champions.common.affix.core.AffixNBT;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.config.ConfigHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** 1.12 AffixVortex: while on (toggled every 2 s, 40%/70%), pulls the visible target towards the champion */
public class AffixVortex extends AffixBase {
   public AffixVortex() {
      super("vortex", AffixCategory.CC);
   }

   @Override
   public void onUpdate(Mob entity, IChampionship cap) {
      if (!entity.level().isClientSide) {
         LivingEntity target = entity.getTarget();
         if (isValidAffixTarget(entity, target, true)) {
            AffixNBT.Boolean vortex = AffixNBT.getData(cap, this.getIdentifier(), AffixNBT.Boolean::new);
            if (entity.tickCount % 40 == 0) {
               float chance = vortex.mode ? 0.7F : 0.4F;
               if (entity.getRandom().nextFloat() < chance) {
                  vortex.mode = !vortex.mode;
                  vortex.saveData(entity);
               }
            }
            if (vortex.mode) {
               double strength = ConfigHandler.affix.vortex.strength;
               Vec3 vec = new Vec3(entity.getX(), entity.getY(), entity.getZ()).subtract(target.getX(), target.getY(), target.getZ()).normalize().scale(strength);
               target.setDeltaMovement(target.getDeltaMovement().add(vec));
               if (target instanceof Player) {
                  target.hurtMarked = true;
               }
            }
         }
      }
   }
}
