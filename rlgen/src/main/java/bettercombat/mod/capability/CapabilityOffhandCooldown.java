package bettercombat.mod.capability;

import bettercombat.mod.network.PacketOffhandCooldown;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.network.PacketDistributor;

/** 1.12 CapabilityOffhandCooldown (bettercombatmod:TUTO_CAP), here the attachment bettercombatmod:offhand_cooldown on players. */
public class CapabilityOffhandCooldown implements INBTSerializable<CompoundTag> {
   private int offhandCooldown = 0;
   private int offhandBeginningCooldown = 0;
   private final Player player;

   public CapabilityOffhandCooldown(Player player) {
      this.player = player;
   }

   @Override
   public CompoundTag serializeNBT(HolderLookup.Provider provider) {
      CompoundTag compound = new CompoundTag();
      compound.putInt("offhandCooldown", this.offhandCooldown);
      compound.putInt("offhandBeginningCooldown", this.offhandBeginningCooldown);
      return compound;
   }

   @Override
   public void deserializeNBT(HolderLookup.Provider provider, CompoundTag compound) {
      this.offhandCooldown = compound.getInt("offhandCooldown");
      this.offhandBeginningCooldown = compound.getInt("offhandBeginningCooldown");
   }

   public void tick() {
      if (this.offhandCooldown > 0) {
         this.offhandCooldown--;
      }
      if (this.offhandCooldown <= 0) {
         this.offhandCooldown = 0;
         this.offhandBeginningCooldown = 0;
      }
   }

   public void setOffhandCooldown(int in) {
      this.offhandCooldown = in;
   }

   public int getOffhandCooldown() {
      return this.offhandCooldown;
   }

   public void setOffhandBeginningCooldown(int in) {
      this.offhandBeginningCooldown = in;
   }

   public int getOffhandBeginningCooldown() {
      return this.offhandBeginningCooldown;
   }

   /** 1.12: server -> its client, client -> server (the server takes the client's value, 1.12 quirk kept) */
   public void sync() {
      PacketOffhandCooldown packet = new PacketOffhandCooldown(this.offhandCooldown, this.offhandBeginningCooldown);
      if (!this.player.level().isClientSide) {
         if (this.player instanceof ServerPlayer sp && sp.connection != null) {
            PacketDistributor.sendToPlayer(sp, packet);
         }
      } else {
         PacketDistributor.sendToServer(packet);
      }
   }
}
