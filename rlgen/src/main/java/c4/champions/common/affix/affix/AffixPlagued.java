package c4.champions.common.affix.affix;

import c4.champions.common.affix.core.AffixBase;
import c4.champions.common.affix.core.AffixCategory;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.config.ConfigHandler;
import c4.champions.common.init.ChampionsRegistry;
import c4.champions.common.potion.PotionPlague;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** 1.12 AffixPlagued: everything within 3 blocks in sight (and every attacked target) catches the Plague */
public class AffixPlagued extends AffixBase {
   public AffixPlagued() {
      super("plagued", AffixCategory.OFFENSE);
   }

   @Override
   public void onUpdate(Mob entity, IChampionship cap) {
      if (!entity.level().isClientSide) {
         for (Entity entity1 : entity.level().getEntities(entity, entity.getBoundingBox().inflate(ConfigHandler.affix.plagued.infectRange))) {
            if (entity1 instanceof LivingEntity target && canEntityBeInfected(entity, target)) {
               target.addEffect(new MobEffectInstance(ChampionsRegistry.PLAGUE, ConfigHandler.affix.plagued.duration));
            }
         }
         if (entity.hasEffect(PotionPlague.getInfectionPotion())) {
            entity.removeEffect(PotionPlague.getInfectionPotion());
         }
      }
   }

   @Override
   public void onAttack(Mob entity, IChampionship cap, LivingEntity target, DamageSource source, float amount, LivingIncomingDamageEvent evt) {
      target.addEffect(new MobEffectInstance(ChampionsRegistry.PLAGUE, ConfigHandler.affix.plagued.duration));
   }

   /** 1.12: no armor stands, and a ray trace between the centres (liquids stop it, blocks without a collision box do not) finds nothing */
   public static boolean canEntityBeInfected(LivingEntity host, LivingEntity target) {
      if (target instanceof ArmorStand) {
         return false;
      }
      Vec3 a = new Vec3(host.getX(), host.getY() + (double)(host.getBbHeight() / 2.0F), host.getZ());
      Vec3 b = new Vec3(target.getX(), target.getY() + (double)(target.getBbHeight() / 2.0F), target.getZ());
      return host.level().clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, host)).getType() == HitResult.Type.MISS;
   }
}
