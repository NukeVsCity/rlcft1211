package net.silentchaos512.scalinghealth.world;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.silentchaos512.scalinghealth.config.Config;

/**
 * 1.12 ScalingHealthSavedData ("ScalingHealth_Difficulty", per dimension storage). A fresh one holds -1 until loaded or saved (clamped
 * then), like 1.12. The client has no world storage in 1.21: the synced copy is kept in {@link #CLIENT}.
 */
public final class ScalingHealthSavedData extends SavedData {
   private static final String DATA_NAME = "ScalingHealth_Difficulty";
   private static final String NBT_DIFFICULTY = "Difficulty";
   /** MessageWorldDataSync target on the client (1.12: the client world's MapStorage). */
   public static final ScalingHealthSavedData CLIENT = new ScalingHealthSavedData();
   public double difficulty = -1.0;

   private ScalingHealthSavedData() {
   }

   public void readFromNBT(CompoundTag nbt) {
      this.difficulty = nbt.getDouble(NBT_DIFFICULTY);
      this.difficulty = Mth.clamp(this.difficulty, (double)Config.Difficulty.minValue, (double)Config.Difficulty.maxValue);
   }

   public CompoundTag writeToNBT(CompoundTag nbt) {
      this.difficulty = Mth.clamp(this.difficulty, (double)Config.Difficulty.minValue, (double)Config.Difficulty.maxValue);
      nbt.putDouble(NBT_DIFFICULTY, this.difficulty);
      return nbt;
   }

   @Override
   public CompoundTag save(CompoundTag nbt, HolderLookup.Provider registries) {
      return this.writeToNBT(nbt);
   }

   private static ScalingHealthSavedData load(CompoundTag nbt, HolderLookup.Provider registries) {
      ScalingHealthSavedData data = new ScalingHealthSavedData();
      data.readFromNBT(nbt);
      return data;
   }

   public static ScalingHealthSavedData get(Level world) {
      if (world instanceof ServerLevel server) {
         return server.getDataStorage().computeIfAbsent(new SavedData.Factory<>(ScalingHealthSavedData::new, ScalingHealthSavedData::load, null), DATA_NAME);
      }
      return CLIENT;
   }

   public void markDirty() {
      this.setDirty();
   }
}
