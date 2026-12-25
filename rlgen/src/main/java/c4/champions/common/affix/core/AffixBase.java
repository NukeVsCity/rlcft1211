package c4.champions.common.affix.core;

import c4.champions.common.affix.AffixRegistry;
import c4.champions.common.affix.IAffix;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.config.ConfigHandler;
import java.util.Random;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;

/** 1.12 AffixBase */
public abstract class AffixBase implements IAffix {
   protected static final Random rand = new Random();
   private final String identifier;
   private final AffixCategory category;
   private final int tier;

   public AffixBase(String identifier, AffixCategory category) {
      this(identifier, category, 1);
   }

   public AffixBase(String identifier, AffixCategory category, int tier) {
      this.identifier = identifier;
      this.category = category;
      this.tier = tier;
      AffixRegistry.registerAffix(identifier, this);
   }

   @Override
   public String getIdentifier() {
      return this.identifier;
   }

   @Override
   public AffixCategory getCategory() {
      return this.category;
   }

   @Override
   public void onInitialSpawn(Mob entity, IChampionship cap) {
   }

   @Override
   public void onSpawn(Mob entity, IChampionship cap) {
   }

   @Override
   public void onUpdate(Mob entity, IChampionship cap) {
   }

   @Override
   public void onAttack(Mob entity, IChampionship cap, LivingEntity target, DamageSource source, float amount, LivingIncomingDamageEvent evt) {
   }

   @Override
   public void onAttacked(Mob entity, IChampionship cap, DamageSource source, float amount, LivingIncomingDamageEvent evt) {
   }

   @Override
   public float onHurt(Mob entity, IChampionship cap, DamageSource source, float amount, float newAmount) {
      return newAmount;
   }

   @Override
   public float onDamaged(Mob entity, IChampionship cap, DamageSource source, float amount, float newAmount) {
      return newAmount;
   }

   @Override
   public float onHealed(Mob entity, IChampionship cap, float amount, float newAmount) {
      return newAmount;
   }

   @Override
   public void onKnockback(Mob entity, IChampionship cap, LivingKnockBackEvent evt) {
   }

   @Override
   public void onDeath(Mob entity, IChampionship cap, DamageSource source, LivingDeathEvent evt) {
   }

   @Override
   public boolean canApply(Mob entity) {
      return true;
   }

   @Override
   public boolean isCompatibleWith(IAffix affix) {
      return affix != this;
   }

   @Override
   public int getTier() {
      return this.tier;
   }

   public static boolean isValidAffixTarget(Mob mob, LivingEntity target, boolean checkSight) {
      if (target == null || !target.isAlive()) {
         return false;
      }
      if (checkSight && !canEntityBeSeen(mob, target)) {
         return false;
      }
      AttributeInstance iattributeinstance = mob.getAttribute(Attributes.FOLLOW_RANGE);
      double targetRange = iattributeinstance == null ? 16.0 : iattributeinstance.getValue();
      targetRange = ConfigHandler.affix.abilityRange == 0 ? targetRange : Math.min(targetRange, (double)ConfigHandler.affix.abilityRange);
      return (double)mob.distanceTo(target) <= targetRange;
   }

   /** 1.12 EntityLivingBase.canEntityBeSeen: eye to eye block ray trace */
   public static boolean canEntityBeSeen(LivingEntity from, LivingEntity to) {
      net.minecraft.world.phys.Vec3 a = new net.minecraft.world.phys.Vec3(from.getX(), from.getEyeY(), from.getZ());
      net.minecraft.world.phys.Vec3 b = new net.minecraft.world.phys.Vec3(to.getX(), to.getEyeY(), to.getZ());
      return from.level().clip(new net.minecraft.world.level.ClipContext(a, b, net.minecraft.world.level.ClipContext.Block.COLLIDER,
         net.minecraft.world.level.ClipContext.Fluid.NONE, from)).getType() == net.minecraft.world.phys.HitResult.Type.MISS;
   }
}
