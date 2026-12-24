package lumien.bloodmoon.server;

import lumien.bloodmoon.config.BloodmoonConfig;
import lumien.bloodmoon.network.PacketHandler;
import lumien.bloodmoon.network.PacketHandler.MessageBloodmoonStatus;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * 1.12 BloodmoonHandler (WorldSavedData "Bloodmoon" in the overworld): at time 12000 a blood moon starts with "Chance" (RLCraft 1%) or
 * when forced; while it lasts the BloodmoonSpawner runs "SpawnSpeed" (4) extra spawn passes per tick; it ends at dawn (time 0..11999).
 */
public class BloodmoonHandler extends SavedData {
   public static BloodmoonHandler INSTANCE;
   private final BloodmoonSpawner bloodMoonSpawner = new BloodmoonSpawner();
   boolean bloodMoon = false;
   boolean forceBloodMoon = false;
   int nightCounter;
   /** The overworld this handler belongs to (1.12 sent to dimension 0 through FML). */
   ServerLevel overworld;

   public BloodmoonHandler() {
   }

   public void playerJoinedWorld(EntityJoinLevelEvent event) {
      if (!event.getLevel().isClientSide && event.getEntity() instanceof Player && this.bloodMoon && event.getEntity() instanceof ServerPlayer sp) {
         PacketHandler.sendTo(new MessageBloodmoonStatus(this.bloodMoon), sp);
      }
   }

   public void endWorldTick(Level world) {
      if (!world.isClientSide && world.dimension() == Level.OVERWORLD) {
         int time = (int)(world.getDayTime() % 24000L);
         if (this.isBloodmoonActive()) {
            if (!BloodmoonConfig.GENERAL.RESPECT_GAMERULE || world.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
               for (int i = 0; i < BloodmoonConfig.SPAWNING.SPAWN_SPEED; i++) {
                  this.bloodMoonSpawner.findChunksForSpawning((ServerLevel)world, world.getDifficulty() != Difficulty.PEACEFUL, false, false);
               }
            }
            if (time >= 0 && time < 12000) {
               this.setBloodmoon(false);
            }
         } else if (time == 12000) {
            if (BloodmoonConfig.SCHEDULE.NTH_NIGHT != 0) {
               this.nightCounter--;
               if (this.nightCounter < 0) {
                  this.nightCounter = BloodmoonConfig.SCHEDULE.NTH_NIGHT;
               }
               this.setDirty();
            }
            if (this.forceBloodMoon
               || Math.random() < BloodmoonConfig.SCHEDULE.CHANCE
               || BloodmoonConfig.SCHEDULE.FULLMOON && world.getMoonBrightness() == 1.0F
               || BloodmoonConfig.SCHEDULE.NTH_NIGHT != 0 && this.nightCounter == 0) {
               this.forceBloodMoon = false;
               this.setBloodmoon(true);
               if (BloodmoonConfig.GENERAL.SEND_MESSAGE) {
                  for (Player player : world.players()) {
                     player.sendSystemMessage(Component.translatable("text.bloodmoon.notify").withStyle(ChatFormatting.RED));
                  }
               }
               if (this.nightCounter == 0 && BloodmoonConfig.SCHEDULE.NTH_NIGHT != 0) {
                  this.nightCounter = BloodmoonConfig.SCHEDULE.NTH_NIGHT;
                  this.setDirty();
               }
            }
         }
      }
   }

   private void setBloodmoon(boolean bloodMoon) {
      if (this.bloodMoon != bloodMoon) {
         if (this.overworld != null) {
            PacketHandler.sendToDimension(new MessageBloodmoonStatus(bloodMoon), this.overworld);
         }
         this.setDirty();
      }
      this.bloodMoon = bloodMoon;
   }

   public void updateClients() {
      if (this.overworld != null) {
         PacketHandler.sendToDimension(new MessageBloodmoonStatus(this.bloodMoon), this.overworld);
      }
   }

   public void force() {
      this.forceBloodMoon = true;
      this.setDirty();
   }

   public boolean isBloodmoonActive() {
      return this.bloodMoon;
   }

   public static BloodmoonHandler load(CompoundTag nbt, HolderLookup.Provider registries) {
      BloodmoonHandler h = new BloodmoonHandler();
      h.bloodMoon = nbt.getBoolean("bloodMoon");
      h.forceBloodMoon = nbt.getBoolean("forceBloodMoon");
      h.nightCounter = nbt.getInt("nightCounter");
      return h;
   }

   @Override
   public CompoundTag save(CompoundTag nbt, HolderLookup.Provider registries) {
      nbt.putBoolean("bloodMoon", this.bloodMoon);
      nbt.putBoolean("forceBloodMoon", this.forceBloodMoon);
      nbt.putInt("nightCounter", this.nightCounter);
      return nbt;
   }

   public void setOverworld(ServerLevel overworld) {
      this.overworld = overworld;
   }

   public boolean isBloodmoonScheduled() {
      return this.forceBloodMoon;
   }

   public void stop() {
      this.setBloodmoon(false);
   }
}
