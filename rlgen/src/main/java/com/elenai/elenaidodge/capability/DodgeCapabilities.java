package com.elenai.elenaidodge.capability;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.INBTSerializable;

/**
 * The eleven 1.12 player capabilities of Elenai Dodge 2.1 (elenaidodge:joined, weight, invincibility, particles, regen, enabled,
 * airborne, walljumps, ledgegrabs, ledgegrabcooldown, walljumpcooldown) in one attachment, elenaidodge:player. Getter/setter names
 * follow the 1.12 interfaces (IJoined.hasJoined, IEnabled.isEnabled, ...). Only joined, enabled and airborne survive death
 * (CapabilityHandler.onPlayerCloned).
 */
public class DodgeCapabilities implements INBTSerializable<CompoundTag> {
   public boolean joined = false;
   public double weight = 0.0;
   public int invincibility = 0;
   public int particles = 0;
   public int regen = 0;
   public boolean enabled = true;
   public boolean airborne = false;
   public int wallJumps = 0;
   public int ledgeGrabs = 0;
   public int ledgeGrabCooldown = 0;
   public int wallJumpCooldown = 0;

   @Override
   public CompoundTag serializeNBT(HolderLookup.Provider provider) {
      CompoundTag t = new CompoundTag();
      t.putBoolean("joined", this.joined);
      t.putDouble("weight", this.weight);
      t.putInt("invincibility", this.invincibility);
      t.putInt("particles", this.particles);
      t.putInt("regen", this.regen);
      t.putBoolean("enabled", this.enabled);
      t.putBoolean("airborne", this.airborne);
      t.putInt("walljumps", this.wallJumps);
      t.putInt("ledgegrabs", this.ledgeGrabs);
      t.putInt("ledgegrabcooldown", this.ledgeGrabCooldown);
      t.putInt("walljumpcooldown", this.wallJumpCooldown);
      return t;
   }

   @Override
   public void deserializeNBT(HolderLookup.Provider provider, CompoundTag t) {
      this.joined = t.getBoolean("joined");
      this.weight = t.getDouble("weight");
      this.invincibility = t.getInt("invincibility");
      this.particles = t.getInt("particles");
      this.regen = t.getInt("regen");
      this.enabled = !t.contains("enabled") || t.getBoolean("enabled");
      this.airborne = t.getBoolean("airborne");
      this.wallJumps = t.getInt("walljumps");
      this.ledgeGrabs = t.getInt("ledgegrabs");
      this.ledgeGrabCooldown = t.getInt("ledgegrabcooldown");
      this.wallJumpCooldown = t.getInt("walljumpcooldown");
   }
}
