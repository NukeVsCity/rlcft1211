package bettercombat.mod.event;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** 1.12 RLCombatModifyDamageEvent (Pre before the cooldown scaling, Post before the hit, can swap the DamageSource). */
public class RLCombatModifyDamageEvent extends PlayerEvent {
   private final Entity targetEntity;
   private final float baseDamage;
   private final boolean offhand;
   private final ItemStack stack;
   private final float cooledStrength;
   private float damageModifier;
   private final double motionX;
   private final double motionY;
   private final double motionZ;

   private RLCombatModifyDamageEvent(Player player, Entity targetEntity, boolean offhand, ItemStack stack, float damage, float cooledStrength,
      double motionX, double motionY, double motionZ) {
      super(player);
      this.targetEntity = targetEntity;
      this.offhand = offhand;
      this.baseDamage = damage;
      this.stack = stack;
      this.cooledStrength = cooledStrength;
      this.damageModifier = 0.0F;
      this.motionX = motionX;
      this.motionY = motionY;
      this.motionZ = motionZ;
   }

   /** 1.12 PlayerEvent.getEntityPlayer() */
   public Player getEntityPlayer() {
      return this.getEntity();
   }

   public Entity getTarget() {
      return this.targetEntity;
   }

   public float getBaseDamage() {
      return this.baseDamage;
   }

   public boolean getOffhand() {
      return this.offhand;
   }

   public ItemStack getStack() {
      return this.stack;
   }

   public float getCooledStrength() {
      return this.cooledStrength;
   }

   public float getDamageModifier() {
      return this.damageModifier;
   }

   public void setDamageModifier(float modifier) {
      this.damageModifier = modifier;
   }

   public double getMotionX() {
      return this.motionX;
   }

   public double getMotionY() {
      return this.motionY;
   }

   public double getMotionZ() {
      return this.motionZ;
   }

   public static class Post extends RLCombatModifyDamageEvent {
      private DamageSource dmgSource;

      public Post(Player player, Entity targetEntity, boolean offhand, ItemStack stack, float damage, float cooledStrength, double motionX,
         double motionY, double motionZ, DamageSource dmgSource) {
         super(player, targetEntity, offhand, stack, damage, cooledStrength, motionX, motionY, motionZ);
         this.dmgSource = dmgSource;
      }

      public void setDamageSource(DamageSource dmgSource) {
         this.dmgSource = dmgSource;
      }

      public DamageSource getDamageSource() {
         return this.dmgSource;
      }
   }

   public static class Pre extends RLCombatModifyDamageEvent {
      public Pre(Player player, Entity targetEntity, boolean offhand, ItemStack stack, float damage, float cooledStrength, double motionX,
         double motionY, double motionZ) {
         super(player, targetEntity, offhand, stack, damage, cooledStrength, motionX, motionY, motionZ);
      }
   }
}
