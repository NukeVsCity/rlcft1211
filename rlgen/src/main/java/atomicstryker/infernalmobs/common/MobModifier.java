package atomicstryker.infernalmobs.common;

import java.util.Collection;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;

/** 1.12 MobModifier: one link of a modifier chain (the head holds the next modifier). */
public abstract class MobModifier {
   private static final int TARGETING_TICKS_BEFORE_ATTACK = 30;
   protected MobModifier nextMod;
   private boolean healthHacked;
   private float actualHealth;
   private String[] bufferedNames;
   private float actualMaxHealth;
   private LivingEntity attackTarget;
   private LivingEntity previousAttackTarget;
   private int targetingTicksSteadyTarget = 0;
   private int bufferedSize;
   private String bufferedEntityName;

   public MobModifier() {
      this.healthHacked = false;
      this.actualHealth = 100.0F;
      this.actualMaxHealth = -1.0F;
      this.bufferedSize = 0;
   }

   protected MobModifier(MobModifier nxtMod) {
      this();
      this.nextMod = nxtMod;
   }

   public abstract String getModName();

   /** client only (I18n) */
   public String getLinkedModName() {
      return I18n.get("translation.infernalmobs:mod." + this.getModName()) + " " + (this.nextMod != null ? this.nextMod.getLinkedModName() : "");
   }

   public String getLinkedModNameUntranslated() {
      return this.getModName() + " " + (this.nextMod != null ? this.nextMod.getLinkedModNameUntranslated() : "");
   }

   public String[] getDisplayNames() {
      if (this.bufferedNames == null) {
         String[] allMods = this.getLinkedModName().split(" ");
         int index = 0;
         int j = 0;
         this.bufferedNames = new String[3];
         this.bufferedNames[index] = "";
         for (String m : allMods) {
            this.bufferedNames[index] = this.bufferedNames[index] + " " + m;
            if (++j % 5 == 0 && index + 1 < this.bufferedNames.length) {
               index++;
               this.bufferedNames[index] = "";
            }
         }
      }
      return this.bufferedNames;
   }

   public boolean containsModifierClass(Class<?> checkfor) {
      return checkfor.equals(this.getClass()) || this.nextMod != null && this.nextMod.containsModifierClass(checkfor);
   }

   public void onSpawningComplete(LivingEntity entity) {
      String oldTag = entity.getPersistentData().getString(InfernalMobsCore.instance().getNBTTag());
      if (!oldTag.isEmpty() && !oldTag.equals(this.getLinkedModNameUntranslated())) {
         InfernalMobsCore.LOGGER.info("Infernal Mobs tag mismatch!! Was [{}], now trying to set [{}]", oldTag, this.getLinkedModNameUntranslated());
      }
      entity.getPersistentData().putString(InfernalMobsCore.instance().getNBTTag(), this.getLinkedModNameUntranslated());
   }

   public boolean onDeath() {
      this.attackTarget = null;
      return this.nextMod != null && this.nextMod.onDeath();
   }

   public void onDropItems(LivingEntity moddedMob, DamageSource killSource, Collection<ItemEntity> drops, int lootingLevel, boolean recentlyHit,
         int specialDropValue) {
      if (recentlyHit) {
         InfernalMobsCore.instance().dropLootForEnt(moddedMob, this);
      }
   }

   public void onSetAttackTarget(LivingEntity target) {
      this.previousAttackTarget = this.attackTarget;
      this.attackTarget = target;
      if (this.previousAttackTarget != target) {
         this.targetingTicksSteadyTarget = 0;
      }
      if (this.nextMod != null) {
         this.nextMod.onSetAttackTarget(target);
      }
   }

   public float onAttack(LivingEntity entity, DamageSource source, float amount) {
      return this.nextMod != null ? this.nextMod.onAttack(entity, source, amount) : amount;
   }

   public float onHurt(LivingEntity mob, DamageSource source, float amount) {
      if (this.nextMod != null) {
         amount = this.nextMod.onHurt(mob, source, amount);
      }
      // 1.12: else if the attacker is a client-side player, ask for health (never true on the server)
      return amount;
   }

   public boolean onFall(float distance) {
      return this.nextMod != null && this.nextMod.onFall(distance);
   }

   public void onJump(LivingEntity entityLiving) {
      if (this.nextMod != null) {
         this.nextMod.onJump(entityLiving);
      }
   }

   public boolean onUpdate(LivingEntity mob) {
      if (this.nextMod != null) {
         return this.nextMod.onUpdate(mob);
      }
      if (this.attackTarget == null) {
         this.attackTarget = LegacyHelper.getClosestPlayerToEntity(mob, 7.5);
      }
      if (this.attackTarget != null && (!this.attackTarget.isAlive() || this.attackTarget.distanceTo(mob) > 15.0F)) {
         this.attackTarget = null;
      }
      return false;
   }

   public boolean hasSteadyTarget() {
      if (this.attackTarget != null) {
         this.targetingTicksSteadyTarget++;
         if (this.targetingTicksSteadyTarget > TARGETING_TICKS_BEFORE_ATTACK) {
            return true;
         }
      }
      return false;
   }

   public float getActualHealth(LivingEntity mob) {
      if (!mob.level().isClientSide) {
         this.increaseHealthForMob(mob);
      }
      return this.actualHealth;
   }

   public void setHealthAlreadyHacked(LivingEntity mob) {
      if (!mob.level().isClientSide) {
         this.actualMaxHealth = this.getActualMaxHealth(mob);
         this.healthHacked = true;
      }
   }

   private void increaseHealthForMob(LivingEntity mob) {
      if (!this.healthHacked) {
         this.actualMaxHealth = this.getActualMaxHealth(mob);
         this.actualHealth = this.actualMaxHealth;
         InfernalMobsCore.instance().setEntityHealthPastMax(mob, this.actualHealth);
         this.healthHacked = true;
      }
   }

   public float getActualMaxHealth(LivingEntity mob) {
      if (this.actualMaxHealth < 0.0F) {
         this.actualMaxHealth = (float)(InfernalMobsCore.instance().getMobClassMaxHealth(mob) * (float)this.getModSize()
            * InfernalMobsCore.instance().getMobModHealthFactor());
      }
      return this.actualMaxHealth;
   }

   public void setActualHealth(float health, float maxHealth) {
      this.actualHealth = health;
      this.actualMaxHealth = maxHealth;
   }

   protected LivingEntity getMobTarget() {
      return this.attackTarget;
   }

   public Class<?>[] getBlackListMobClasses() {
      return null;
   }

   public Class<?>[] getModsNotToMixWith() {
      return null;
   }

   @Override
   public boolean equals(Object o) {
      return o instanceof MobModifier && ((MobModifier)o).getModName().equals(this.getModName());
   }

   @Override
   public int hashCode() {
      return this.getModName().hashCode();
   }

   public int getModSize() {
      if (this.bufferedSize == 0) {
         this.bufferedSize = 1;
         for (MobModifier nextmod = this.nextMod; nextmod != null; nextmod = nextmod.nextMod) {
            this.bufferedSize++;
         }
      }
      return this.bufferedSize;
   }

   protected String[] getModNamePrefix() {
      return null;
   }

   protected String[] getModNameSuffix() {
      return null;
   }

   /** client only: "Rare/Ultra/Infernal" + random prefix + 1.12 entity name + random suffix */
   public String getEntityDisplayName(LivingEntity target) {
      if (this.bufferedEntityName == null) {
         String buffer = LegacyNames.entityString(target);
         String[] subStrings = buffer.split("\\.");
         if (subStrings.length > 1) {
            buffer = subStrings[subStrings.length - 1];
         }
         buffer = buffer.replaceFirst("Entity", "");
         String entLoc = "translation.infernalmobs:entity." + buffer;
         String entTrans = I18n.get(entLoc);
         if (!entLoc.equals(entTrans)) {
            buffer = entTrans;
         }

         int size = this.getModSize();
         int randomMod = target.getRandom().nextInt(this.getModSize());
         MobModifier mod = this;
         while (randomMod > 0) {
            mod = mod.nextMod;
            randomMod--;
         }

         String modprefix = "";
         if (mod.getModNamePrefix() != null) {
            modprefix = mod.getModNamePrefix()[target.getRandom().nextInt(mod.getModNamePrefix().length)];
            modprefix = I18n.get("translation.infernalmobs:prefix." + modprefix);
         }

         String prefix = size <= 5
            ? ChatFormatting.AQUA + I18n.get("translation.infernalmobs:rareClass")
            : (size <= 10 ? ChatFormatting.YELLOW + I18n.get("translation.infernalmobs:ultraClass")
               : ChatFormatting.GOLD + I18n.get("translation.infernalmobs:infernalClass"));
         buffer = prefix + modprefix + buffer;
         if (size > 1) {
            mod = mod.nextMod != null ? mod.nextMod : this;
            if (mod.getModNameSuffix() != null) {
               String pickedSuffix = mod.getModNameSuffix()[target.getRandom().nextInt(mod.getModNameSuffix().length)];
               pickedSuffix = I18n.get("translation.infernalmobs:suffix." + pickedSuffix);
               buffer = buffer + pickedSuffix;
            }
         }
         this.bufferedEntityName = buffer;
      }
      return this.bufferedEntityName;
   }

   public void resetModifiedVictim(Player victim) {
   }
}
