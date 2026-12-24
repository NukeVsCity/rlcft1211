package com.oblivioussp.spartanweaponry.event;

import com.oblivioussp.spartanweaponry.api.IWeaponPropertyContainer;
import com.oblivioussp.spartanweaponry.api.weaponproperty.IPropertyCallback;
import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponProperty;
import com.oblivioussp.spartanweaponry.entity.projectile.EntityThrownWeapon;
import com.oblivioussp.spartanweaponry.init.EnchantmentRegistrySW;
import com.oblivioussp.spartanweaponry.item.ItemQuiverBase;
import com.oblivioussp.spartanweaponry.item.ItemThrowingWeapon;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;
import com.oblivioussp.spartanweaponry.util.EnchHelper;
import com.oblivioussp.spartanweaponry.util.NBTHelper;
import com.oblivioussp.spartanweaponry.util.QuiverHelper;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.items.IItemHandler;

/** 1.12 EventHandlerCommon */
public final class EventHandlerCommon {
   public static Random rand = new Random();
   /** LootingLevelEvent: the lucky throw level of the thrown weapon that killed, while its drops are rolled */
   private static final ThreadLocal<Integer> THROWN_LOOTING = new ThreadLocal<>();

   private EventHandlerCommon() {
   }

   private static boolean isMeleeType(DamageSource source) {
      return source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK);
   }

   /** 1.12 LivingHurtEvent: weapon property damage callbacks of the attacker's held weapon, then damage taken callbacks of the victim's */
   @SubscribeEvent
   public static void onLivingHurt(LivingIncomingDamageEvent ev) {
      DamageSource source = ev.getSource();
      float dmgDealt = ev.getAmount();
      LivingEntity victim = ev.getEntity();
      if (dmgDealt != 0.0F && !source.is(DamageTypeTags.IS_PROJECTILE) && !source.is(DamageTypeTags.IS_FIRE) && !source.is(DamageTypeTags.IS_EXPLOSION)
         && !source.is(DamageTypeTags.WITCH_RESISTANT_TO) && isMeleeType(source)) {
         if (source.getDirectEntity() == source.getEntity() && source.getEntity() instanceof LivingEntity attacker && victim != null) {
            ItemStack stack = attacker.getMainHandItem();
            ItemStack victimStack = victim.getMainHandItem();
            if (!stack.isEmpty()) {
               if (stack.getItem() instanceof IWeaponPropertyContainer container) {
                  float directDamage = container.getDirectAttackDamage();
                  for (WeaponProperty prop : container.getAllWeaponProperties()) {
                     IPropertyCallback callback = prop.getCallback();
                     if (callback != null) {
                        dmgDealt = callback.modifyDamageDealt(container.getMaterialEx(), dmgDealt, directDamage + 1.0F, source, attacker, victim);
                     }
                  }
                  for (WeaponProperty prop : container.getMaterialEx().getAllWeaponProperties()) {
                     IPropertyCallback callback = prop.getCallback();
                     if (callback != null) {
                        dmgDealt = callback.modifyDamageDealt(container.getMaterialEx(), dmgDealt, directDamage + 1.0F, source, attacker, victim);
                     }
                  }
               }
               if (stack.getItem() instanceof ItemThrowingWeapon tw && NBTHelper.hasTag(stack) && ItemThrowingWeapon.ammoUsed(stack) >= tw.getMaxAmmo(stack)) {
                  dmgDealt = 1.0F;
               }
            }
            if (!victimStack.isEmpty() && victimStack.getItem() instanceof IWeaponPropertyContainer container) {
               for (WeaponProperty prop : container.getAllWeaponProperties()) {
                  IPropertyCallback callback = prop.getCallback();
                  if (callback != null) {
                     dmgDealt = callback.modifyDamageTaken(container.getMaterialEx(), dmgDealt, source, attacker, victim);
                  }
               }
               for (WeaponProperty prop : container.getMaterialEx().getAllWeaponProperties()) {
                  IPropertyCallback callback = prop.getCallback();
                  if (callback != null) {
                     dmgDealt = callback.modifyDamageTaken(container.getMaterialEx(), dmgDealt, source, attacker, victim);
                  }
               }
            }
            if (dmgDealt != ev.getAmount()) {
               if (attacker.level() instanceof ServerLevel sl) {
                  if (dmgDealt > ev.getAmount()) {
                     sl.sendParticles(ParticleTypes.ENCHANTED_HIT, victim.getX(), victim.getY() + victim.getBbHeight() / 2.0F, victim.getZ(), 16, 0.2, 0.2, 0.2, 0.0);
                  } else {
                     sl.sendParticles(ParticleTypes.LARGE_SMOKE, victim.getX(), victim.getY() + victim.getBbHeight() / 2.0F, victim.getZ(), 16, 0.2, 0.2, 0.2, 0.0);
                  }
               }
               ev.setAmount(dmgDealt);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onDeath(LivingDeathEvent ev) {
      if (ev.getSource().getDirectEntity() instanceof EntityThrownWeapon thrown) {
         THROWN_LOOTING.set(EnchHelper.level(thrown.getWeaponStack(), EnchantmentRegistrySW.THROWING_LUCK));
      }
   }

   @SubscribeEvent
   public static void onDrops(LivingDropsEvent ev) {
      THROWN_LOOTING.remove();
   }

   /** 1.12 LootingLevelEvent: a kill by a thrown weapon uses its lucky throw level as the looting level */
   @SubscribeEvent
   public static void onLootLevel(GetEnchantmentLevelEvent ev) {
      Integer luck = THROWN_LOOTING.get();
      if (luck != null && ev.getTargetEnchant() != null && ev.getTargetEnchant().is(Enchantments.LOOTING)) {
         ev.getLookup().get(Enchantments.LOOTING).ifPresent(h -> ev.getEnchantments().set(h, luck));
      }
   }

   @SubscribeEvent
   public static void onEquipmentChange(LivingEquipmentChangeEvent ev) {
      if ((ev.getSlot() == EquipmentSlot.MAINHAND || ev.getSlot() == EquipmentSlot.OFFHAND) && ev.getEntity() instanceof Player player && !player.level().isClientSide) {
         ItemStack fromStack = ev.getFrom();
         ItemStack toStack = ev.getTo();
         EquipmentSlot oppositeHand = ev.getSlot() == EquipmentSlot.OFFHAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
         ItemStack oppositeStack = player.getItemBySlot(oppositeHand);
         if (!ItemStack.isSameItem(toStack, fromStack)) {
            if (!oppositeStack.isEmpty()) {
               boolean toStackBlacklisted = ConfigHandler.quiverBowBlacklist.contains(BuiltInRegistries.ITEM.getKey(toStack.getItem()).toString());
               for (QuiverHelper.IQuiverInfo quiverInfo : QuiverHelper.info) {
                  if (quiverInfo.isWeapon(fromStack) && (!quiverInfo.isWeapon(toStack) || toStackBlacklisted) && quiverInfo.isAmmo(oppositeStack)) {
                     ItemStack quiver = QuiverHelper.findFirstOfType(player, quiverInfo);
                     placeAmmoIntoQuiver(player, quiver, oppositeHand);
                     oppositeStack = player.getItemBySlot(oppositeHand);
                     if (oppositeStack.isEmpty() && !quiver.isEmpty()) {
                        CompoundTag nbt = NBTHelper.getTagCompound(quiver, ItemQuiverBase.NBT_OFFHAND_MOVED);
                        if (nbt != null) {
                           String itemId = nbt.getString("id");
                           int itemSlot = nbt.getInt("slot");
                           ItemStack offhandStack = player.getInventory().getItem(itemSlot);
                           if (BuiltInRegistries.ITEM.getKey(offhandStack.getItem()).toString().equals(itemId)) {
                              player.setItemSlot(oppositeHand, offhandStack);
                              player.getInventory().setItem(itemSlot, ItemStack.EMPTY);
                           }
                        }
                        NBTHelper.edit(quiver, t -> t.remove(ItemQuiverBase.NBT_OFFHAND_MOVED));
                        break;
                     }
                  }
               }
            }
            if (ConfigHandler.quiverBowBlacklist.contains(BuiltInRegistries.ITEM.getKey(toStack.getItem()).toString())) {
               return;
            }
            for (QuiverHelper.IQuiverInfo quiverInfo : QuiverHelper.info) {
               if (quiverInfo.isWeapon(toStack)) {
                  ItemStack quiver = QuiverHelper.findFirstOfType(player, quiverInfo);
                  if (!quiver.isEmpty()) {
                     IItemHandler quiverHandler = ItemQuiverBase.handler(quiver);
                     boolean isQuiverEmpty = true;
                     for (int i = 0; i < quiverHandler.getSlots(); i++) {
                        if (!quiverHandler.getStackInSlot(i).isEmpty()) {
                           isQuiverEmpty = false;
                           break;
                        }
                     }
                     if (!isQuiverEmpty && !oppositeStack.isEmpty() && !quiverInfo.isAmmo(oppositeStack)) {
                        int emptySlot = -1;
                        for (int i = 0; i < player.getInventory().items.size(); i++) {
                           if (player.getInventory().items.get(i).isEmpty()) {
                              emptySlot = i;
                              break;
                           }
                        }
                        if (emptySlot != -1) {
                           String itemId = BuiltInRegistries.ITEM.getKey(oppositeStack.getItem()).toString();
                           final int es = emptySlot;
                           NBTHelper.edit(quiver, t -> {
                              CompoundTag nbt = new CompoundTag();
                              nbt.putString("id", itemId);
                              nbt.putInt("slot", es);
                              t.put(ItemQuiverBase.NBT_OFFHAND_MOVED, nbt);
                           });
                           player.getInventory().setItem(emptySlot, oppositeStack);
                           player.setItemSlot(oppositeHand, ItemStack.EMPTY);
                        }
                     }
                     if (player.getItemBySlot(oppositeHand).isEmpty()) {
                        takeAmmoFromQuiver(player, quiver, oppositeHand);
                     }
                     oppositeStack = player.getItemBySlot(oppositeHand);
                     if (!oppositeStack.isEmpty()) {
                        break;
                     }
                  }
               }
            }
         }
      }
   }

   protected static void placeAmmoIntoQuiver(Player player, ItemStack quiver, EquipmentSlot oppositeHandSlot) {
      if (!quiver.isEmpty() && quiver.getItem() instanceof ItemQuiverBase) {
         IItemHandler quiverHandler = ItemQuiverBase.handler(quiver);
         ItemStack arrowStack = player.getItemBySlot(oppositeHandSlot);
         for (int j = 0; j < quiverHandler.getSlots(); j++) {
            arrowStack = quiverHandler.insertItem(j, arrowStack, false);
            if (arrowStack.isEmpty()) {
               break;
            }
         }
         player.setItemSlot(oppositeHandSlot, arrowStack);
      }
   }

   protected static void takeAmmoFromQuiver(Player player, ItemStack quiver, EquipmentSlot oppositeHandSlot) {
      if (!quiver.isEmpty() && quiver.getItem() instanceof ItemQuiverBase) {
         IItemHandler quiverHandler = ItemQuiverBase.handler(quiver);
         for (int j = 0; j < quiverHandler.getSlots(); j++) {
            ItemStack arrowStack = quiverHandler.extractItem(j, 64, false);
            if (!arrowStack.isEmpty()) {
               player.setItemSlot(oppositeHandSlot, arrowStack);
               break;
            }
         }
      }
   }

   /** 1.12 EntityItemPickupEvent: ammo into collecting quivers, thrown weapon copies merged into their original stack */
   @SubscribeEvent
   public static void onPlayerPickupEvent(ItemEntityPickupEvent.Pre ev) {
      ItemEntity itemEntity = ev.getItemEntity();
      if (itemEntity.hasPickUpDelay() || itemEntity.level().isClientSide) {
         return;
      }
      ItemStack pickedUpStack = itemEntity.getItem().copy();
      int beforeCount = pickedUpStack.getCount();
      Player player = ev.getPlayer();
      List<ItemStack> quivers = QuiverHelper.findValidQuivers(player);
      if (!quivers.isEmpty()) {
         for (ItemStack quiver : quivers) {
            if (!pickedUpStack.isEmpty() && ((ItemQuiverBase)quiver.getItem()).isAmmoValid(pickedUpStack, quiver)
               && NBTHelper.getBoolean(quiver, ItemQuiverBase.NBT_AMMO_COLLECT)) {
               IItemHandler quiverHandler = ItemQuiverBase.handler(quiver);
               for (int i = 0; i < quiverHandler.getSlots(); i++) {
                  pickedUpStack = quiverHandler.insertItem(i, pickedUpStack, false);
                  if (pickedUpStack.isEmpty()) {
                     break;
                  }
               }
            }
            if (pickedUpStack.isEmpty()) {
               break;
            }
         }
         int afterCount = pickedUpStack.getCount();
         if (afterCount < beforeCount) {
            player.take(itemEntity, beforeCount - afterCount);
            itemEntity.getItem().setCount(afterCount);
            player.level().playSound(null, itemEntity.getX(), itemEntity.getY(), itemEntity.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F,
               (rand.nextFloat() - rand.nextFloat()) * 0.7F + 0.0F);
         }
      }
      if (pickedUpStack.getItem() instanceof ItemThrowingWeapon) {
         boolean pickUpAsNewItem = true;
         boolean removeItems = false;
         UUID pickedId = NBTHelper.getUUID(pickedUpStack, ItemThrowingWeapon.NBT_UUID);
         for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack slotStack = player.getInventory().getItem(i);
            if (ItemStack.isSameItem(slotStack, pickedUpStack) && pickedId != null && pickedId.equals(NBTHelper.getUUID(slotStack, ItemThrowingWeapon.NBT_UUID))) {
               int maxAmmo = ((ItemThrowingWeapon)slotStack.getItem()).getMaxAmmo(slotStack);
               int currentAmmo = maxAmmo - ItemThrowingWeapon.ammoUsed(slotStack);
               boolean currentNotOriginalStack = !NBTHelper.getBoolean(slotStack, ItemThrowingWeapon.NBT_ORIGINAL);
               boolean pickedUpOriginalStack = NBTHelper.getBoolean(pickedUpStack, ItemThrowingWeapon.NBT_ORIGINAL);
               if (currentAmmo < maxAmmo || currentNotOriginalStack && pickedUpOriginalStack) {
                  int itemDamage = slotStack.getDamageValue() + pickedUpStack.getDamageValue();
                  if (itemDamage > slotStack.getMaxDamage()) {
                     player.onEquippedItemBroken(pickedUpStack.getItem(), EquipmentSlot.MAINHAND);
                     itemDamage -= slotStack.getMaxDamage() + 1;
                  } else {
                     int pickupMaxAmmo = ((ItemThrowingWeapon)pickedUpStack.getItem()).getMaxAmmo(pickedUpStack);
                     currentAmmo += pickupMaxAmmo - ItemThrowingWeapon.ammoUsed(pickedUpStack);
                     int newMaxAmmo = Math.max(maxAmmo, pickupMaxAmmo);
                     currentAmmo = Mth.clamp(currentAmmo, 0, newMaxAmmo);
                     NBTHelper.setInt(slotStack, ItemThrowingWeapon.NBT_AMMO_USED, newMaxAmmo - currentAmmo);
                     if (currentNotOriginalStack && pickedUpOriginalStack) {
                        NBTHelper.setBoolean(slotStack, ItemThrowingWeapon.NBT_ORIGINAL, true);
                        if (pickedUpStack.isEnchanted()) {
                           slotStack.set(DataComponents.ENCHANTMENTS, pickedUpStack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY));
                        }
                     }
                  }
                  slotStack.setDamageValue(itemDamage);
                  pickUpAsNewItem = false;
                  removeItems = true;
                  break;
               }
            }
         }
         if (pickUpAsNewItem) {
            removeItems = player.getInventory().add(pickedUpStack);
         }
         if (removeItems) {
            player.take(itemEntity, 1);
            player.level().playSound(null, itemEntity.getX(), itemEntity.getY(), itemEntity.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F,
               (rand.nextFloat() - rand.nextFloat()) * 0.7F + 0.0F);
            itemEntity.getItem().setCount(0);
            itemEntity.discard();
         }
      }
   }

   /** 1.12 LootTableLoadEvent: spartanweaponry:inject/village_blacksmith into the village blacksmith chest (1.21 weaponsmith) */
   @SubscribeEvent
   public static void onLootTableLoad(LootTableLoadEvent ev) {
      if (ev.getName().toString().equals("minecraft:chests/village/village_weaponsmith")) {
         ResourceKey<net.minecraft.world.level.storage.loot.LootTable> inject = ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath("spartanweaponry", "inject/village_blacksmith"));
         ev.getTable().addPool(LootPool.lootPool().name("spartanweaponry_inject_pool").setRolls(ConstantValue.exactly(1.0F))
            .setBonusRolls(UniformGenerator.between(0.0F, 1.0F)).add(NestedLootTable.lootTableReference(inject)).build());
      }
   }

   /** 1.12 AnvilUpdateEvent: two throwing weapons of the same kind combine their ammo (the left one must be an original) */
   @SubscribeEvent
   public static void handleAnvilUpdate(AnvilUpdateEvent ev) {
      ItemStack left = ev.getLeft();
      ItemStack right = ev.getRight();
      if (left.getItem() instanceof ItemThrowingWeapon throwingWeapon && NBTHelper.getBoolean(left, ItemThrowingWeapon.NBT_ORIGINAL) && ItemStack.isSameItem(left, right)) {
         int leftAmmo = ItemThrowingWeapon.ammoUsed(left);
         int rightAmmo = ItemThrowingWeapon.ammoUsed(right);
         if (leftAmmo == 0) {
            return;
         }
         int maxAmmo = throwingWeapon.getMaxAmmo(left);
         int durability = left.getDamageValue() + right.getDamageValue();
         int combinedAmmo = Mth.clamp(maxAmmo - leftAmmo + (maxAmmo - rightAmmo), 0, throwingWeapon.getMaxAmmo(left));
         if (durability > left.getMaxDamage()) {
            combinedAmmo = Math.max(combinedAmmo - 1, 0);
            durability -= left.getMaxDamage();
         }
         ItemStack resultStack = left.copy();
         NBTHelper.setInt(resultStack, ItemThrowingWeapon.NBT_AMMO_USED, maxAmmo - combinedAmmo);
         resultStack.setDamageValue(durability);
         int cost = 2;
         for (var e : left.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).entrySet()) {
            cost += e.getIntValue();
         }
         ev.setCost(cost);
         ev.setOutput(resultStack);
      }
   }
}
