package com.elenai.elenaidodge.client;

import com.elenai.elenaidodge.ModConfig;
import com.elenai.elenaidodge.network.Messages;
import com.elenai.elenaidodge.network.PacketHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** The 1.12 client message handlers (C*Message.Handler.processMessage) and ClientDodgeEffects */
public class ClientHandlers implements PacketHandler.IClientHandlers {
   @Override
   public void velocity(Messages.CVelocity m) {
      Player p = Minecraft.getInstance().player;
      if (p == null) {
         return;
      }
      if (m.addVelocity()) {
         p.push(m.motionX(), m.motionY(), m.motionZ());
      } else {
         p.setDeltaMovement(m.motionX(), m.motionY(), m.motionZ());
      }
   }

   /** ClientDodgeEffects.run (tutorial progress left out) */
   @Override
   public void dodgeEffects() {
      Player p = Minecraft.getInstance().player;
      if (p != null && !p.isCreative() && !p.isSpectator()) {
         ClientStorage.dodgesDouble = 27.0;
      }
   }

   @Override
   public void updateConfig(Messages.CUpdateConfig m) {
      ClientStorage.regenSpeed = m.regenRate();
      ClientStorage.weightsEnabled = m.weightsEnabled();
      ClientStorage.weightValues = m.weights();
      ArmorTickEventListener.previousArmor.clear();
   }

   @Override
   public void initPlayer() {
      if (ModConfig.client.hud.tutorial) {
         ClientStorage.shownTutorial = false;
         ClientStorage.tutorialDodges = 0.0;
      }
   }

   @Override
   public void updateWeight(Messages.CUpdateWeight m) {
      if (m.weight() != 0.0) {
         ClientStorage.weight = m.weight();
      } else {
         ArmorTickEventListener.previousArmor.clear();
      }
   }

   @Override
   public void updateDodge(Messages.CUpdateDodge m) {
      ClientStorage.dodges = m.dodges();
   }

   /** CParticleMessage: tier 0 = CLOUD over the whole body (patron tiers not ported) */
   @Override
   public void particle(Messages.CParticle m) {
      Player p = Minecraft.getInstance().player;
      if (p == null) {
         return;
      }
      Level world = p.level();
      RandomSource rand = world.random;
      ParticleOptions particleType = switch (m.level()) {
         case 0 -> ParticleTypes.CLOUD;
         case 1 -> ParticleTypes.HEART;
         case 2 -> ParticleTypes.FLAME;
         case 5 -> ParticleTypes.END_ROD;
         default -> null;
      };
      if (particleType == null) {
         return;
      }
      for (int i = 0; i < 8; i++) {
         double d0 = rand.nextGaussian() * 0.02;
         double d1 = rand.nextGaussian() * 0.02;
         double d2 = rand.nextGaussian() * 0.02;
         double y = m.level() > 0 ? m.y() + 0.1 : m.y() + (double)(rand.nextFloat() * 1.8F) - d1 * 10.0;
         world.addParticle(particleType, m.x() + (double)(rand.nextFloat() * 0.6F * 2.0F) - 0.6F - d0 * 10.0, y,
            m.z() + (double)(rand.nextFloat() * 0.6F * 2.0F) - 0.6F - d2 * 10.0, d0, d1, d2);
      }
   }

   @Override
   public void updateRegen(Messages.CUpdateRegen m) {
      ClientStorage.regenModifier = m.regen();
   }

   @Override
   public void updateCooldown(Messages.CUpdateCooldown m) {
      ClientStorage.regenSpeed = m.regenRate();
      ArmorTickEventListener.previousArmor.clear();
   }
}
