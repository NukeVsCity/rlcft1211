package c4.champions.common.affix;

import c4.champions.common.affix.core.AffixCategory;
import c4.champions.common.capability.IChampionship;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;

/** 1.12 IAffix (LivingAttackEvent is LivingIncomingDamageEvent) */
public interface IAffix {
   String getIdentifier();

   AffixCategory getCategory();

   void onInitialSpawn(Mob entity, IChampionship cap);

   void onSpawn(Mob entity, IChampionship cap);

   void onUpdate(Mob entity, IChampionship cap);

   void onAttack(Mob entity, IChampionship cap, LivingEntity target, DamageSource source, float amount, LivingIncomingDamageEvent evt);

   void onAttacked(Mob entity, IChampionship cap, DamageSource source, float amount, LivingIncomingDamageEvent evt);

   float onHurt(Mob entity, IChampionship cap, DamageSource source, float amount, float newAmount);

   float onHealed(Mob entity, IChampionship cap, float amount, float newAmount);

   float onDamaged(Mob entity, IChampionship cap, DamageSource source, float amount, float newAmount);

   void onDeath(Mob entity, IChampionship cap, DamageSource source, LivingDeathEvent evt);

   void onKnockback(Mob entity, IChampionship cap, LivingKnockBackEvent evt);

   boolean canApply(Mob entity);

   boolean isCompatibleWith(IAffix affix);

   int getTier();
}
