package bettercombat.mod.combat;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.IntTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.entity.PartEntity;

/**
 * 1.12 DefaultImplSecondHurtTimer (bettercombatmod:ISecondHurtTimer, attachment on every entity): off-hand hits have their own 10 tick
 * hurt timer, so a main-hand and an off-hand hit can land in the same window. The attacker's hands are swapped during the hit so the
 * DamageSource weapon is the off-hand item.
 */
public class DefaultImplSecondHurtTimer implements INBTSerializable<IntTag> {
   private int hurtTime;

   public int getHurtTimerBCM() {
      return this.hurtTime;
   }

   public void setHurtTimerBCM(int hurtTimer) {
      this.hurtTime = hurtTimer;
   }

   public void tick() {
      if (this.hurtTime > 0) {
         this.hurtTime--;
      }
   }

   public boolean attackEntityFromOffhand(Entity target, DamageSource dmgSrc, float amount) {
      if (!target.isInvulnerableTo(dmgSrc) && this.hurtTime <= 0 && !target.level().isClientSide
         && (target instanceof LivingEntity || target instanceof PartEntity<?> p && p.getParent() instanceof LivingEntity)) {
         LivingEntity targetMain = target instanceof PartEntity<?> part ? (LivingEntity)part.getParent() : (LivingEntity)target;
         if (targetMain.getHealth() <= 0.0F) {
            return false;
         }
         boolean successfulAttack = false;
         if (this.hurtTime <= 0) {
            Entity trueSrc = dmgSrc.getEntity();
            if (trueSrc instanceof Player player) {
               ItemStack buf = player.getMainHandItem();
               player.setItemInHand(InteractionHand.MAIN_HAND, player.getOffhandItem());
               player.setItemInHand(InteractionHand.OFF_HAND, buf);
            }
            int mainHurtTime = targetMain.hurtTime;
            int mainHurtResistance = targetMain.invulnerableTime;
            targetMain.hurtTime = 0;
            targetMain.invulnerableTime = 0;
            successfulAttack = target.hurt(dmgSrc, amount);
            if (successfulAttack) {
               this.hurtTime = 10;
            }
            targetMain.hurtTime = mainHurtTime;
            targetMain.invulnerableTime = mainHurtResistance;
            if (trueSrc instanceof Player player) {
               ItemStack buf = player.getOffhandItem();
               player.setItemInHand(InteractionHand.OFF_HAND, player.getMainHandItem());
               player.setItemInHand(InteractionHand.MAIN_HAND, buf);
            }
         }
         return successfulAttack;
      }
      return false;
   }

   @Override
   public IntTag serializeNBT(HolderLookup.Provider provider) {
      return IntTag.valueOf(this.hurtTime);
   }

   @Override
   public void deserializeNBT(HolderLookup.Provider provider, IntTag nbt) {
      this.hurtTime = nbt.getAsInt();
   }
}
