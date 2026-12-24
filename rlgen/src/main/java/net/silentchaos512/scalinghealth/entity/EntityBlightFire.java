package net.silentchaos512.scalinghealth.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import net.silentchaos512.scalinghealth.init.ModEntities;

/**
 * 1.12 EntityBlightFire (scalinghealth:blightfire, tracker 64 / 20 / velocity updates): follows its blight at 2/3 of its height and dies
 * with it. The parent is only an entity id, so 1.12 fires died after a reload and the blight spawned a new one; here fires are
 * simply not saved (same result, no fire briefly attached to whatever entity got the old id).
 */
public class EntityBlightFire extends Entity implements IEntityWithComplexSpawn {
   private static final String NBT_PARENT = "ParentBlight";
   private LivingEntity parent;

   public EntityBlightFire(EntityType<? extends EntityBlightFire> type, Level worldIn) {
      super(type, worldIn);
   }

   public EntityBlightFire(LivingEntity parent) {
      super(ModEntities.BLIGHT_FIRE.get(), parent.level());
      this.parent = parent;
   }

   @Override
   public void tick() {
      if (this.level().isClientSide || this.parent != null && this.parent.isAlive()) {
         if (this.parent instanceof Player) {
            this.discard();
         }
         if (this.parent != null) {
            this.setPosRaw(this.parent.getX(), this.parent.getY() + (double)this.parent.getBbHeight() / 1.5, this.parent.getZ());
         }
      } else {
         this.discard();
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag compound) {
      if (compound.contains(NBT_PARENT)) {
         Entity entity = this.level().getEntity(compound.getInt(NBT_PARENT));
         if (entity instanceof LivingEntity living) {
            this.parent = living;
         }
      }
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag compound) {
      if (this.parent != null) {
         compound.putInt(NBT_PARENT, this.parent.getId());
      }
   }

   public LivingEntity getParent() {
      return this.parent;
   }

   @Override
   public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
      buffer.writeInt(this.parent == null ? -1 : this.parent.getId());
   }

   @Override
   public void readSpawnData(RegistryFriendlyByteBuf additionalData) {
      int id = additionalData.readInt();
      if (id != -1) {
         Entity entity = this.level().getEntity(id);
         if (entity instanceof LivingEntity living) {
            this.parent = living;
         }
      }
   }
}
