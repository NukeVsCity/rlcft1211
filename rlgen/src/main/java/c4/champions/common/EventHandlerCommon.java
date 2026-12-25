package c4.champions.common;

import c4.champions.Champions;
import c4.champions.common.capability.CapabilityChampionship;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.config.ConfigHandler;
import c4.champions.common.init.ChampionsRegistry;
import c4.champions.common.util.ChampionHelper;
import c4.champions.mixin.ExplosionAccessor;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/** 1.12 EventHandlerCommon: death messages, loot (champions:champion_loot), xp, damage of attribute-less champions, creeper blasts, Injured */
public class EventHandlerCommon {
   private static final ResourceKey<LootTable> CHAMPION_LOOT = ResourceKey.create(Registries.LOOT_TABLE,
      ResourceLocation.fromNamespaceAndPath(Champions.MODID, "champion_loot"));

   @SubscribeEvent
   public void livingDeath(LivingDeathEvent evt) {
      LivingEntity entityLivingBase = evt.getEntity();
      if (entityLivingBase.level().isClientSide) {
         return;
      }
      boolean flag = entityLivingBase.level().getGameRules().getBoolean(GameRules.RULE_SHOWDEATHMESSAGES);
      Entity source = evt.getSource().getEntity();
      if (source instanceof Player && flag && ChampionHelper.isValidChampion(entityLivingBase)) {
         IChampionship chp = CapabilityChampionship.getChampionship((Mob)entityLivingBase);
         int messageTier = ConfigHandler.deathMessageTier;
         if (messageTier > 0 && chp != null && ChampionHelper.isElite(chp.getRank()) && chp.getRank().getTier() >= messageTier) {
            entityLivingBase.getServer().getPlayerList().broadcastSystemMessage(Component.translatable("champions.identifier").append(" ")
               .append(entityLivingBase.getCombatTracker().getDeathMessage()), false);
         }
      }
   }

   @SubscribeEvent
   public void livingDrops(LivingDropsEvent evt) {
      LivingEntity entity = evt.getEntity();
      if (entity.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)
         && (ConfigHandler.lootFake || !(evt.getSource().getEntity() instanceof FakePlayer))
         && ChampionHelper.isValidChampion(entity)) {
         IChampionship chp = CapabilityChampionship.getChampionship((Mob)entity);
         if (chp != null && ChampionHelper.isElite(chp.getRank()) && entity.level() instanceof ServerLevel world) {
            if (ConfigHandler.lootSource != ConfigHandler.LootSource.CONFIG) {
               LootTable table = world.getServer().reloadableRegistries().getLootTable(CHAMPION_LOOT);
               DamageSource source = evt.getSource();
               LootParams.Builder builder = new LootParams.Builder(world)
                  .withParameter(LootContextParams.THIS_ENTITY, entity)
                  .withParameter(LootContextParams.ORIGIN, entity.position())
                  .withParameter(LootContextParams.DAMAGE_SOURCE, source)
                  .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, source.getEntity())
                  .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, source.getDirectEntity());
               if (source.getEntity() instanceof Player player) {
                  builder = builder.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, player).withLuck(player.getLuck());
               }
               for (ItemStack stack : table.getRandomItems(builder.create(LootContextParamSets.ENTITY))) {
                  ItemEntity entityitem = new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), stack);
                  entityitem.setDefaultPickUpDelay();
                  evt.getDrops().add(entityitem);
               }
            }
            if (ConfigHandler.lootSource != ConfigHandler.LootSource.LOOT_TABLE) {
               List<ItemStack> loot = ChampionHelper.getLootDrops(world, chp.getRank().getTier());
               for (ItemStack lootStack : loot) {
                  if (!lootStack.isEmpty()) {
                     ItemEntity entityitemx = new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), lootStack);
                     entityitemx.setDefaultPickUpDelay();
                     evt.getDrops().add(entityitemx);
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void livingXP(LivingExperienceDropEvent evt) {
      LivingEntity entity = evt.getEntity();
      if (ChampionHelper.isValidChampion(entity)) {
         IChampionship chp = CapabilityChampionship.getChampionship((Mob)entity);
         if (chp != null && ChampionHelper.isElite(chp.getRank())) {
            evt.setDroppedExperience((int)((double)chp.getRank().getGrowthFactor() * ConfigHandler.growth.exp * (double)evt.getOriginalExperience()));
         }
      }
   }

   /** 1.12 LivingHurtEvent: champions without an attack damage attribute (ghasts, slimes, creepers...) hit harder by tier */
   @SubscribeEvent
   public void livingDamage(LivingIncomingDamageEvent evt) {
      if (evt.getSource().getEntity() instanceof Mob entity && Champions.reachesHurt(evt.getEntity(), evt.getSource(), evt.getAmount())) {
         if (entity.getAttribute(Attributes.ATTACK_DAMAGE) == null && ChampionHelper.isValidChampion(entity)) {
            IChampionship chp = CapabilityChampionship.getChampionship(entity);
            if (chp != null && ChampionHelper.isElite(chp.getRank())) {
               evt.setAmount(evt.getAmount() * (float)(1.0 + ConfigHandler.growth.attackDamage * (double)chp.getRank().getTier()));
            }
         }
      }
   }

   @SubscribeEvent
   public void onExplosion(ExplosionEvent.Start evt) {
      Explosion explosion = evt.getExplosion();
      LivingEntity entityLivingBase = explosion.getIndirectSourceEntity();
      if (entityLivingBase instanceof Creeper creeper && !entityLivingBase.level().isClientSide) {
         IChampionship chp = CapabilityChampionship.getChampionship(creeper);
         if (chp != null && ChampionHelper.isElite(chp.getRank())) {
            ((ExplosionAccessor)explosion).champions$setRadius(explosion.radius() + (float)(ConfigHandler.growth.creeperStrength * chp.getRank().getTier()));
         }
      }
   }

   @SubscribeEvent
   public void injuredPotionHealHandler(LivingHealEvent evt) {
      if (evt.getEntity().hasEffect(ChampionsRegistry.INJURED)) {
         evt.setAmount(evt.getAmount() * 0.6F);
      }
   }

   @SubscribeEvent
   public void injuredPotionHurtHandler(LivingDamageEvent.Pre evt) {
      if (evt.getEntity().hasEffect(ChampionsRegistry.INJURED)) {
         evt.setNewDamage(evt.getNewDamage() * 1.4F);
      }
   }
}
