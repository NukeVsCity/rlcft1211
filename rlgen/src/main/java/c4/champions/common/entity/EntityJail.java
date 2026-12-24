package c4.champions.common.entity;

import c4.champions.common.init.ChampionsRegistry;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;

/** 1.12 EntityJail: keeps the Jailed effect on its prisoner for 3 s while the prisoner stays within 1 block; a ring of red swirls */
public class EntityJail extends Entity {
   private int duration = 60;
   private LivingEntity prisoner;
   private UUID prisonerUniqueId;

   public EntityJail(EntityType<? extends EntityJail> type, Level world) {
      super(type, world);
      this.noPhysics = true;
   }

   public EntityJail(Level world, double x, double y, double z) {
      this(ChampionsRegistry.ENTITY_JAIL.get(), world);
      this.setPos(x, y, z);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.level().isClientSide) {
         float f5 = (float)Math.PI;
         for (int k1 = 0; (float)k1 < f5; k1++) {
            float f6 = this.random.nextFloat() * (float)(Math.PI * 2);
            float f7 = Mth.sqrt(this.random.nextFloat());
            float f8 = Mth.cos(f6) * f7;
            float f9 = Mth.sin(f6) * f7;
            // java.awt.Color.red = (255, 0, 0); 1.12 spawnAlwaysVisibleParticle(SPELL_MOB, ..., r, g, b)
            this.level().addAlwaysVisibleParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 1.0F, 0.0F, 0.0F),
               this.getX() + (double)f8, this.getY(), this.getZ() + (double)f9, 1.0, 0.0, 0.0);
         }
      } else {
         if (this.prisoner == null || this.prisoner.distanceTo(this) > 1.0F || this.tickCount > this.duration) {
            this.discard();
            return;
         }
         this.prisoner.addEffect(new MobEffectInstance(ChampionsRegistry.JAILED, 5, 0, false, false));
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
   }

   public void setPrisoner(@Nullable LivingEntity ownerIn) {
      this.prisoner = ownerIn;
      this.prisonerUniqueId = ownerIn == null ? null : ownerIn.getUUID();
   }

   @Nullable
   public LivingEntity getPrisoner() {
      if (this.prisoner == null && this.prisonerUniqueId != null && this.level() instanceof ServerLevel sl) {
         Entity entity = sl.getEntity(this.prisonerUniqueId);
         if (entity instanceof LivingEntity l) {
            this.prisoner = l;
         }
      }
      return this.prisoner;
   }

   @Override
   protected void readAdditionalSaveData(@Nonnull CompoundTag compound) {
      this.duration = compound.getInt("Duration");
      if (compound.hasUUID("PrisonerUUID")) {
         this.prisonerUniqueId = compound.getUUID("PrisonerUUID");
      }
   }

   @Override
   protected void addAdditionalSaveData(@Nonnull CompoundTag compound) {
      compound.putInt("Duration", this.duration);
      if (this.prisonerUniqueId != null) {
         compound.putUUID("PrisonerUUID", this.prisonerUniqueId);
      }
   }

   @Nonnull
   @Override
   public PushReaction getPistonPushReaction() {
      return PushReaction.IGNORE;
   }
}
