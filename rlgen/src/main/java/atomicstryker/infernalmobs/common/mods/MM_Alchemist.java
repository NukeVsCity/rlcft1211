package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.phys.Vec3;

/** 1.12 MM_Alchemist */
public class MM_Alchemist extends MobModifier {
   private static String[] suffix = new String[]{"theWitchkin", "theBrewmaster", "theSinged"};
   private static String[] prefix = new String[]{"witchkin", "brewing", "singed"};

   public MM_Alchemist() {
   }

   public MM_Alchemist(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "Alchemist";
   }

   private long nextAbilityUse = 0L;
   private static final long coolDown = 6000L;
   private static final float MIN_DISTANCE = 2.0F;

   @Override
   public boolean onUpdate(LivingEntity mob) {
      if (this.hasSteadyTarget()) {
         long time = System.currentTimeMillis();
         if (time > this.nextAbilityUse) {
            this.nextAbilityUse = time + coolDown;
            this.tryAbility(mob, LegacyHelper.getClosestPlayerToEntity(mob, 12.0));
         }
      }
      return super.onUpdate(mob);
   }

   private void tryAbility(LivingEntity mob, LivingEntity target) {
      if (target != null && LegacyHelper.canEntityBeSeen(mob, target)) {
         // 1.12 compares the squared distance with MIN_DISTANCE
         if (mob.distanceToSqr(target) > MIN_DISTANCE) {
            Vec3 tm = target.getDeltaMovement();
            double diffX = target.getX() + tm.x - mob.getX();
            double diffY = target.getY() + (double)target.getEyeHeight() - 1.1F - mob.getY();
            double diffZ = target.getZ() + tm.z - mob.getZ();
            float distance = (float)Math.sqrt(diffX * diffX + diffZ * diffZ);
            Holder<Potion> potiontype = Potions.HARMING;
            if (distance >= 8.0F && !target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
               potiontype = Potions.SLOWNESS;
            } else if (target.getHealth() >= 8.0F && !target.hasEffect(MobEffects.POISON)) {
               potiontype = Potions.POISON;
            } else if (distance <= 3.0F && !target.hasEffect(MobEffects.WEAKNESS) && mob.getRandom().nextFloat() < 0.25F) {
               potiontype = Potions.WEAKNESS;
            }
            ThrownPotion potion = new ThrownPotion(mob.level(), mob);
            potion.setItem(PotionContents.createItemStack(Items.SPLASH_POTION, potiontype));
            potion.setXRot(potion.getXRot() + 20.0F);
            potion.shoot(diffX, diffY + (double)(distance * 0.2F), diffZ, 0.75F, 8.0F);
            mob.level().addFreshEntity(potion);
         }
      }
   }

   @Override
   protected String[] getModNameSuffix() {
      return suffix;
   }

   @Override
   protected String[] getModNamePrefix() {
      return prefix;
   }
}
