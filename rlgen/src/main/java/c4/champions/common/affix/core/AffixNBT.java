package c4.champions.common.affix.core;

import c4.champions.common.capability.IChampionship;
import c4.champions.network.PacketSyncAffix;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.network.PacketDistributor;

/** 1.12 AffixNBT: typed views of an affix's data compound; saving also syncs it to the tracking players */
public abstract class AffixNBT {
   private IChampionship championship;
   private String identifier;

   protected AffixNBT() {
   }

   public void readData(IChampionship championship, String identifier) {
      this.championship = championship;
      this.identifier = identifier;
      CompoundTag tag = championship.getAffixData(identifier);
      this.readFromNBT(tag == null ? new CompoundTag() : tag);
   }

   public abstract void readFromNBT(CompoundTag tag);

   public abstract CompoundTag writeToNBT();

   public void saveData(Mob living) {
      this.championship.setAffixData(this.identifier, this.writeToNBT());
      this.syncToTracking(living);
   }

   private void syncToTracking(Mob living) {
      if (!living.level().isClientSide && this.championship.getRank() != null) {
         PacketDistributor.sendToPlayersTrackingEntity(living, new PacketSyncAffix(living.getId(), this.championship.getRank().getTier(),
            this.championship.getAffixData(), this.championship.getName()));
      }
   }

   public static <T extends AffixNBT> T getData(@Nonnull IChampionship championship, String affix, Supplier<T> clazz) {
      T data = clazz.get();
      data.readData(championship, affix);
      return data;
   }

   public static class Boolean extends AffixNBT {
      public boolean mode;

      @Override
      public void readFromNBT(CompoundTag tag) {
         this.mode = tag.getBoolean("mode");
      }

      @Override
      public CompoundTag writeToNBT() {
         CompoundTag compound = new CompoundTag();
         compound.putBoolean("mode", this.mode);
         return compound;
      }
   }

   public static class Integer extends AffixNBT {
      public int num;

      @Override
      public void readFromNBT(CompoundTag tag) {
         this.num = tag.getInt("num");
      }

      @Override
      public CompoundTag writeToNBT() {
         CompoundTag compound = new CompoundTag();
         compound.putInt("num", this.num);
         return compound;
      }
   }

   public static class Text extends AffixNBT {
      public String text;

      @Override
      public void readFromNBT(CompoundTag tag) {
         this.text = tag.getString("text");
      }

      @Override
      public CompoundTag writeToNBT() {
         CompoundTag compound = new CompoundTag();
         compound.putString("text", this.text);
         return compound;
      }
   }
}
