package atomicstryker.infernalmobs.common;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** 1.12 vanilla calls the Infernal Mobs code used, on the 1.21 API. */
public final class LegacyHelper {
   private LegacyHelper() {
   }

   /** 1.12 World.getClosestPlayerToEntity(entity, distance): nearest non-spectator player */
   public static Player getClosestPlayerToEntity(Entity entity, double distance) {
      double best = -1.0;
      Player found = null;
      for (Player p : entity.level().players()) {
         if (!p.isSpectator()) {
            double d = p.distanceToSqr(entity.getX(), entity.getY(), entity.getZ());
            if ((distance < 0.0 || d < distance * distance) && (best == -1.0 || d < best)) {
               best = d;
               found = p;
            }
         }
      }
      return found;
   }

   /** 1.12 EntityLivingBase.canEntityBeSeen: eye to eye block ray trace (no fluids) */
   public static boolean canEntityBeSeen(LivingEntity from, Entity to) {
      Vec3 a = new Vec3(from.getX(), from.getEyeY(), from.getZ());
      Vec3 b = new Vec3(to.getX(), to.getEyeY(), to.getZ());
      return from.level().clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, from)).getType() == HitResult.Type.MISS;
   }

   /** 1.12 world.playSound(null, new BlockPos(mob), sound, HOSTILE, volume, pitch) */
   public static void playSound(Entity at, SoundEvent sound, float volume, float pitch) {
      BlockPos p = at.blockPosition();
      at.level().playSound(null, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, sound, SoundSource.HOSTILE, volume, pitch);
   }

   /** 1.12 world.playSound(null, new BlockPos(x, y, z), sound, HOSTILE, volume, pitch) */
   public static void playSound(double x, double y, double z, Entity in, SoundEvent sound, float volume, float pitch) {
      BlockPos p = BlockPos.containing(x, y, z);
      in.level().playSound(null, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, sound, SoundSource.HOSTILE, volume, pitch);
   }

   /** 1.12 InventoryPlayer.damageArmor(damage) */
   public static void damageArmor(Player player, float damage) {
      damage /= 4.0F;
      if (damage < 1.0F) {
         damage = 1.0F;
      }
      for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD}) {
         ItemStack stack = player.getItemBySlot(slot);
         if (stack.getItem() instanceof ArmorItem) {
            stack.hurtAndBreak((int)damage, player, slot);
         }
      }
   }

   /** 1.12 {@code source instanceof EntityDamageSourceIndirect}: the direct entity is not the attacker (arrows, potions, fireballs) */
   public static boolean isIndirect(net.minecraft.world.damagesource.DamageSource source) {
      return source.getDirectEntity() != source.getEntity();
   }

   /** 1.12 Entity.addVelocity (+ velocityChanged so the server tells the client) */
   public static void addVelocity(Entity e, double x, double y, double z) {
      e.setDeltaMovement(e.getDeltaMovement().add(x, y, z));
      e.hasImpulse = true;
   }
}
