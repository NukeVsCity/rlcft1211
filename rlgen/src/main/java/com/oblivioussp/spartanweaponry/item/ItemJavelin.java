package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.WeaponProperties;
import com.oblivioussp.spartanweaponry.entity.projectile.EntityThrownWeapon;
import com.oblivioussp.spartanweaponry.entity.projectile.EntityThrownJavelin;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** 1.12 ItemJavelin (4 ammo, thrown damage x3.0F, velocity 2.4F) */
public class ItemJavelin extends ItemThrowingWeapon {
   public ItemJavelin(String unlocName, ToolMaterialEx material) {
      super(unlocName, material, ConfigHandler.damageBaseJavelin, ConfigHandler.damageMultiplierJavelin, ConfigHandler.meleeSpeedJavelin, 4,
         WeaponProperties.THROWABLE, WeaponProperties.EXTRA_DAMAGE_3_THROWN);
      this.throwDamageMultiplier = 3.0F;
      this.throwVelocity = 2.4F;
      this.displayName = "javelin_custom";
      this.maxChargeTicks = ConfigHandler.chargeTicksJavelin;
   }

   public ItemJavelin(String unlocName, String externalModId, ToolMaterialEx material) {
      this(unlocName, material);
      this.modId = externalModId;
   }

   @Override
   public EntityThrownWeapon createThrownWeaponEntity(Level world, Player player) {
      return new EntityThrownJavelin(world, player);
   }
}
