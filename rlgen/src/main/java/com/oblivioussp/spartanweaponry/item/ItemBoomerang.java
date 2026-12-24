package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.WeaponProperties;
import com.oblivioussp.spartanweaponry.entity.projectile.EntityBoomerang;
import com.oblivioussp.spartanweaponry.entity.projectile.EntityThrownWeapon;
import com.oblivioussp.spartanweaponry.init.EnchantmentRegistrySW;
import com.oblivioussp.spartanweaponry.init.SoundRegistry;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;
import com.oblivioussp.spartanweaponry.util.EnchHelper;
import com.oblivioussp.spartanweaponry.util.NBTHelper;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

/**
 * 1.12 ItemBoomerang: 1 ammo, durability = material uses, no melee attribute modifiers (getItemAttributeModifiers returns an empty
 * map), throw charge 5 ticks, velocity 2, flight distance charge / 5 * 2 + 3 + 3 per propulsion level.
 */
public class ItemBoomerang extends ItemThrowingWeapon {
   public ItemBoomerang(String unlocName, ToolMaterialEx toolMaterial) {
      super(unlocName, toolMaterial, toolMaterial.getMaxUses(), false, ConfigHandler.damageBaseBoomerang, ConfigHandler.damageMultiplierBoomerang,
         ConfigHandler.meleeSpeedBoomerang, 1, WeaponProperties.THROWABLE);
      this.displayName = "boomerang_custom";
      this.maxChargeTicks = ConfigHandler.chargeTicksBoomerang;
   }

   public ItemBoomerang(String unlocName, String externalModId, ToolMaterialEx material) {
      this(unlocName, material);
      this.modId = externalModId;
   }

   @Override
   public EntityThrownWeapon createThrownWeaponEntity(Level world, Player player) {
      return new EntityBoomerang(world, player);
   }

   @Override
   public void releaseUsing(ItemStack stack, Level worldIn, LivingEntity entityLiving, int timeLeft) {
      if (entityLiving instanceof Player player) {
         int maxAmmo = this.getMaxAmmo(stack);
         int ammoCount = maxAmmo - ammoUsed(stack);
         this.throwVelocity = 2.0F;
         int charge = this.getUseDuration(stack, entityLiving) - timeLeft;
         if (charge >= 5) {
            charge = 5;
         }
         if (!worldIn.isClientSide && charge > 2) {
            EntityBoomerang thrown = (EntityBoomerang)this.createThrownWeaponEntity(worldIn, player);
            thrown.setWeapon(stack);
            int i = EnchHelper.level(stack, EnchantmentRegistrySW.THROWING_RANGE);
            thrown.shoot(player, player.getXRot(), player.getYRot(), 0.0F, this.throwVelocity * ((float)i * 0.2F + 1.0F) * ((float)charge / 10.0F + 0.5F), 0.5F);
            thrown.setPos(player.getX(), player.getY() + (double)player.getEyeHeight() * 0.9 - 0.1F, player.getZ());
            thrown.setDamage((double)this.getDirectAttackDamage() + 1.0);
            thrown.setMaxDistance((double)charge / 5.0 * 2.0 + 3.0 + (double)i * 3.0);
            int j = EnchHelper.level(stack, EnchantmentRegistrySW.THROWING_DAMAGE);
            if (j > 0) {
               thrown.setDamage(thrown.getDamage() + (double)j * 0.5 + 0.5);
            }
            int k = EnchHelper.level(stack, Enchantments.KNOCKBACK);
            if (k > 0) {
               thrown.setKnockbackStrength(k);
            }
            if (EnchHelper.level(stack, EnchantmentRegistrySW.THROWING_FIRE) > 0) {
               thrown.igniteForSeconds(100);
            }
            if (player.getAbilities().instabuild) {
               thrown.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            } else if (thrown.isValidThrowingWeapon()) {
               ammoCount--;
               NBTHelper.setInt(stack, NBT_AMMO_USED, maxAmmo - ammoCount);
               if (ammoCount == 0 && !NBTHelper.getBoolean(stack, NBT_ORIGINAL)) {
                  stack.shrink(1);
                  if (stack.isEmpty()) {
                     player.getInventory().removeItem(stack);
                  }
               }
            }
            if (thrown.isValidThrowingWeapon()) {
               stack.setDamageValue(0);
               worldIn.playSound(null, player.getX(), player.getY(), player.getZ(), SoundRegistry.BOOMERANG_THROW.get(), SoundSource.NEUTRAL, 0.5F,
                  0.4F / (worldIn.getRandom().nextFloat() * 0.4F + 0.8F));
               worldIn.addFreshEntity(thrown);
            }
         }
         player.awardStat(Stats.ITEM_USED.get(this));
      }
   }
}
