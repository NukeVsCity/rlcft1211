package atomicstryker.infernalmobs.common.mods;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.LegacyHelper;
import atomicstryker.infernalmobs.common.MobModifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** 1.12 MM_Rust */
public class MM_Rust extends MobModifier {
   private static String[] suffix = new String[]{"ofDecay", "theEquipmentHaunter"};
   private static String[] prefix = new String[]{"rusting", "decaying"};

   public MM_Rust() {
   }

   public MM_Rust(MobModifier next) {
      super(next);
   }

   @Override
   public String getModName() {
      return "Rust";
   }

   @Override
   public float onHurt(LivingEntity mob, DamageSource source, float damage) {
      if (source.getEntity() instanceof Player p && !LegacyHelper.isIndirect(source)) {
         p.getInventory().getSelected().hurtAndBreak(4, p, EquipmentSlot.MAINHAND);
      }
      return super.onHurt(mob, source, damage);
   }

   @Override
   public float onAttack(LivingEntity entity, DamageSource source, float damage) {
      if (entity instanceof Player p) {
         LegacyHelper.damageArmor(p, damage * 3.0F);
      }
      return super.onAttack(entity, source, damage);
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
