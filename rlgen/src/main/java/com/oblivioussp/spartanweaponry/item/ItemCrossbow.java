package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.ModSpartanWeaponry;
import com.oblivioussp.spartanweaponry.api.IWeaponCallback;
import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.entity.projectile.EntityBolt;
import com.oblivioussp.spartanweaponry.init.EnchantmentRegistrySW;
import com.oblivioussp.spartanweaponry.init.ItemRegistrySW;
import com.oblivioussp.spartanweaponry.init.SoundRegistry;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;
import com.oblivioussp.spartanweaponry.util.EnchHelper;
import com.oblivioussp.spartanweaponry.util.NBTHelper;
import com.oblivioussp.spartanweaponry.util.Quaternion;
import com.oblivioussp.spartanweaponry.util.StringHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 1.12 ItemCrossbow: hold use to load a bolt (load time 20 - 4 * rapid load + harvest level ticks; the bolt is stored in the stack, NBT
 * ammoStack / isLoaded), then hold use again to aim (aim time 10 - 2 * sharpshooter + harvest level; releasing earlier adds up to 10
 * inaccuracy) and release to fire at (1.5 + 0.05 * harvest level) * 3. Spreadshot loads 3 bolts and fires 2 extra at +-10 degrees.
 */
public class ItemCrossbow extends ItemSW implements IHudLoadState, IHudQuiverDisplay {
   public static final String NBT_IS_LOADED = "isLoaded";
   public static final String nbtAmmoStack = "ammoStack";
   protected ToolMaterialEx material;
   protected String modId = null;
   protected String displayName = null;
   protected Boolean canBeCrafted = null;
   protected IWeaponCallback callback = null;

   public ItemCrossbow(String unlocName, ToolMaterialEx toolMaterial) {
      super(unlocName, new Item.Properties().durability((int)((float)toolMaterial.getMaxUses() * 1.5F)));
      this.material = toolMaterial;
   }

   public ItemCrossbow(String unlocName, String externalModId, ToolMaterialEx material) {
      this(unlocName, material);
      this.modId = externalModId;
      this.displayName = "crossbow_custom";
   }

   public ItemCrossbow(String unlocName, String externalModId, ToolMaterialEx material, IWeaponCallback weaponCallback) {
      this(unlocName, externalModId, material);
      this.callback = weaponCallback;
   }

   @Override
   public String getDescriptionId() {
      return this.modId != null ? StringHelper.getItemUnlocalizedName(this.regName, this.modId) + ".name" : super.getDescriptionId();
   }

   @Override
   public String getCreatorModId(ItemStack itemStack) {
      return this.modId != null ? this.modId : super.getCreatorModId(itemStack);
   }

   @Override
   public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
      return !ItemStack.isSameItemSameComponents(oldStack, newStack) || super.shouldCauseReequipAnimation(oldStack, newStack, slotChanged);
   }

   protected ItemStack findAmmo(Player player) {
      if (this.isBolt(player.getItemInHand(InteractionHand.OFF_HAND))) {
         return player.getItemInHand(InteractionHand.OFF_HAND);
      } else if (this.isBolt(player.getItemInHand(InteractionHand.MAIN_HAND))) {
         return player.getItemInHand(InteractionHand.MAIN_HAND);
      }
      for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
         ItemStack itemstack = player.getInventory().getItem(i);
         if (this.isBolt(itemstack)) {
            return itemstack;
         }
      }
      return ItemStack.EMPTY;
   }

   protected boolean isBolt(ItemStack stack) {
      return stack != null && stack.getItem() instanceof ItemBolt;
   }

   public static ItemStack loadedAmmo(Level level, ItemStack crossbow) {
      CompoundTag tag = NBTHelper.getTagCompound(crossbow, nbtAmmoStack);
      return tag == null || tag.isEmpty() ? ItemStack.EMPTY : ItemStack.parseOptional(level.registryAccess(), tag);
   }

   /** onItemUseFinish: the load finished, the bolt (3 with spreadshot) goes into the crossbow */
   @Override
   public ItemStack finishUsingItem(ItemStack stack, Level worldIn, LivingEntity entityLiving) {
      if (!NBTHelper.getBoolean(stack, NBT_IS_LOADED) && entityLiving instanceof Player player) {
         ItemStack bolt = this.findAmmo(player);
         if (bolt.isEmpty()) {
            bolt = new ItemStack(ItemRegistrySW.bolt.get());
         }
         boolean isCreativeOrArrowInfinite = player.getAbilities().instabuild || bolt.getItem() instanceof ItemBolt ib && ib.isInfinite(bolt, stack, player);
         int count = EnchHelper.level(stack, EnchantmentRegistrySW.CROSSBOW_SPREADSHOT) > 0 ? 3 : 1;
         ItemStack boltToStore = bolt.copyWithCount(count);
         NBTHelper.setTagCompound(stack, nbtAmmoStack, (CompoundTag)boltToStore.save(worldIn.registryAccess()));
         if (!isCreativeOrArrowInfinite) {
            bolt.shrink(1);
            if (bolt.isEmpty()) {
               player.getInventory().removeItem(bolt);
            }
         }
         worldIn.playSound(null, player.getX(), player.getY(), player.getZ(), SoundRegistry.CROSSBOW_LOAD.get(), SoundSource.NEUTRAL, 1.0F,
            1.0F / (worldIn.getRandom().nextFloat() * 0.4F + 1.2F) * 0.5F);
         player.getCooldowns().addCooldown(this, ConfigHandler.crossbowTicksCooldown);
         NBTHelper.setBoolean(stack, NBT_IS_LOADED, true);
      }
      return stack;
   }

   @Override
   public void releaseUsing(ItemStack stack, Level worldIn, LivingEntity entityLiving, int timeLeft) {
      if (entityLiving instanceof Player entityplayer) {
         boolean flag = entityplayer.getAbilities().instabuild || EnchHelper.level(stack, Enchantments.INFINITY) > 0;
         ItemStack itemstack = loadedAmmo(worldIn, stack);
         int i = this.getUseDuration(stack, entityLiving) - timeLeft;
         if (i < 0 || !NBTHelper.getBoolean(stack, NBT_IS_LOADED)) {
            return;
         }
         if (!itemstack.isEmpty() || flag) {
            if (itemstack.isEmpty()) {
               itemstack = new ItemStack(ItemRegistrySW.bolt.get());
            }
            float vel = this.getBoltSpeed();
            boolean flag1 = entityplayer.getAbilities().instabuild || itemstack.getItem() instanceof ItemBolt ib && ib.isInfinite(itemstack, stack, entityplayer);
            if (!worldIn.isClientSide) {
               ItemBolt itemBolt = itemstack.getItem() instanceof ItemBolt ib ? ib : ItemRegistrySW.bolt.get();
               int aimTicks = this.getAimTicks(stack);
               int inaccuracy = aimTicks - i;
               float inaccuracyModifier = 0.0F;
               if (i >= aimTicks) {
                  inaccuracy = 0;
               }
               if (inaccuracy != 0) {
                  inaccuracyModifier = 10.0F * ((float)inaccuracy / (float)aimTicks);
               }
               this.spawnProjectile(stack, itemBolt, itemstack, worldIn, entityplayer, flag1, inaccuracyModifier, 0.0F);
               if (itemstack.getCount() > 1) {
                  this.spawnProjectile(stack, itemBolt, itemstack, worldIn, entityplayer, true, inaccuracyModifier, -10.0F);
                  this.spawnProjectile(stack, itemBolt, itemstack, worldIn, entityplayer, true, inaccuracyModifier, 10.0F);
               }
               int damage = itemstack.getCount() > 1 ? 3 : 1;
               stack.hurtAndBreak(damage, entityplayer, LivingEntity.getSlotForHand(entityplayer.getUsedItemHand()));
               NBTHelper.setBoolean(stack, NBT_IS_LOADED, false);
               NBTHelper.setTagCompound(stack, nbtAmmoStack, new CompoundTag());
            }
            worldIn.playSound(null, entityplayer.getX(), entityplayer.getY(), entityplayer.getZ(), SoundRegistry.CROSSBOW_FIRE.get(), SoundSource.NEUTRAL, 1.0F,
               1.0F / (worldIn.getRandom().nextFloat() * 0.4F + 1.2F) + vel * 0.5F);
            entityplayer.awardStat(Stats.ITEM_USED.get(this));
         }
      }
   }

   public float getBoltSpeed() {
      return ConfigHandler.crossbowBaseBoltSpeed + (float)this.material.getHarvestLevel() * ConfigHandler.crossbowMaterialBoltSpeedModifier;
   }

   protected void spawnProjectile(ItemStack crossbow, ItemBolt boltItem, ItemStack boltStack, Level world, Player player, boolean noPickup,
                                  float inaccuracyModifier, float projectileAngle) {
      EntityBolt bolt = boltItem.createBolt(world, boltStack, player);
      bolt.setCritArrow(true);
      Vec3 lookVec = player.getViewVector(1.0F);
      Vec3 vector = lookVec;
      if (projectileAngle != 0.0F) {
         Vec3 playerUpVec = this.calculateEntityViewVector(player.getXRot() - 90.0F, player.getYRot());
         Quaternion quat = new Quaternion(playerUpVec, projectileAngle, true);
         vector = quat.transformVector(lookVec);
      }
      bolt.shoot(vector.x, vector.y, vector.z, this.getBoltSpeed() * 3.0F, inaccuracyModifier);
      int j = EnchHelper.level(crossbow, Enchantments.POWER);
      if (j > 0) {
         bolt.setDamage(bolt.getDamage() + (double)j * 0.5 + 0.5);
      }
      int k = EnchHelper.level(crossbow, Enchantments.PUNCH);
      if (k > 0) {
         bolt.setKnockbackStrength(k);
      }
      if (EnchHelper.level(crossbow, Enchantments.FLAME) > 0) {
         bolt.igniteForSeconds(100);
      }
      if (noPickup || projectileAngle != 0.0F) {
         bolt.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
      }
      world.addFreshEntity(bolt);
   }

   private Vec3 calculateEntityViewVector(float pitch, float yaw) {
      float degToRad = (float)(Math.PI / 180.0);
      float yawCos = Mth.cos(-yaw * degToRad - (float)Math.PI);
      float yawSin = Mth.sin(-yaw * degToRad - (float)Math.PI);
      float pitchCos = -Mth.cos(-pitch * degToRad - (float)Math.PI);
      float pitchSin = Mth.sin(-pitch * degToRad - (float)Math.PI);
      return new Vec3(yawSin * pitchCos, pitchSin, yawCos * pitchCos);
   }

   @Override
   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return !NBTHelper.getBoolean(stack, NBT_IS_LOADED) ? this.getFullLoadTicks(stack) : 72000;
   }

   @Override
   public UseAnim getUseAnimation(ItemStack stack) {
      return !NBTHelper.getBoolean(stack, NBT_IS_LOADED) ? UseAnim.NONE : UseAnim.BOW;
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level worldIn, Player playerIn, InteractionHand handIn) {
      ItemStack stack = playerIn.getItemInHand(handIn);
      boolean flag = !this.findAmmo(playerIn).isEmpty();
      if (!playerIn.getAbilities().instabuild && !NBTHelper.getBoolean(stack, NBT_IS_LOADED) && !flag && EnchHelper.level(stack, Enchantments.INFINITY) <= 0) {
         return InteractionResultHolder.fail(stack);
      }
      playerIn.startUsingItem(handIn);
      return InteractionResultHolder.success(stack);
   }

   @Override
   public int getEnchantmentValue() {
      return this.material == null ? 1 : this.material.getEnchantability();
   }

   @Override
   public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
      if (toRepair.isEmpty() || repair.isEmpty()) {
         return false;
      }
      return this.material.doesOreDictMatch(repair) || super.isValidRepairItem(toRepair, repair);
   }

   @Override
   public Component getName(ItemStack stack) {
      return this.displayName != null
         ? Component.translatable(String.format("item.%s:%s.name", "spartanweaponry", this.displayName), Component.translatable(this.material.getFullUnlocName()))
         : super.getName(stack);
   }

   /** canApplyAtEnchantingTable: the RLCraft whitelist (power, punch, flame, infinity, ...) plus the crossbow enchantments */
   @Override
   public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
      return enchantment.unwrapKey().map(k -> ConfigHandler.enchantmentWhitelistCrossbow.contains(k.location().toString())).orElse(false)
         || super.supportsEnchantment(stack, enchantment);
   }

   @Override
   public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
      return this.supportsEnchantment(stack, enchantment);
   }

   @Override
   public boolean isEnchantable(ItemStack stack) {
      return stack.getCount() == 1;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flagIn) {
      boolean isShiftPressed = ModSpartanWeaponry.proxy.isShiftKeyDown();
      if (this.canBeCrafted == null) {
         this.canBeCrafted = !this.material.getModId().equals("spartanweaponry") || this.material.oreExists();
      } else if (!ConfigHandler.forceDisableUncraftableTooltips && !this.canBeCrafted) {
         tooltip.add(Component.literal(ChatFormatting.RED + StringHelper.translateFormattedString("cantCraftMissingMaterial", "tooltip", "spartanweaponry",
            StringHelper.translateString(this.material.getOreDictForRepairMaterial(), "material", this.material.getModId()))));
      }
      ItemStack bolt = ctx.level() != null ? loadedAmmo(ctx.level(), stack) : ItemStack.EMPTY;
      if (!bolt.isEmpty()) {
         tooltip.add(Component.literal(StringHelper.translateFormattedString("crossbow.loaded_bolt", "tooltip", "spartanweaponry",
            String.format("[%s x%d]", ChatFormatting.AQUA + bolt.getHoverName().getString() + ChatFormatting.WHITE, bolt.getCount()))));
         tooltip.add(Component.empty());
      }
      if (this.callback != null) {
         this.callback.onTooltip(this.material, stack, ctx.level(), tooltip);
         tooltip.add(Component.empty());
      }
      tooltip.add(Component.literal(ChatFormatting.GOLD + StringHelper.translateFormattedString("description", "tooltip", "spartanweaponry",
         isShiftPressed ? ChatFormatting.DARK_GRAY + StringHelper.translateString("showingDescription", "tooltip", "spartanweaponry")
            : ChatFormatting.DARK_GRAY + StringHelper.translateFormattedString("showDescription", "tooltip", "spartanweaponry", ChatFormatting.AQUA + "SHIFT" + ChatFormatting.DARK_GRAY))));
      if (isShiftPressed) {
         tooltip.add(Component.literal(StringHelper.translateString("crossbow", "tooltip")));
         tooltip.add(Component.literal(StringHelper.translateString("crossbow.desc", "tooltip")));
         tooltip.add(Component.literal(StringHelper.translateString("crossbow.desc2", "tooltip")));
      }
      tooltip.add(Component.empty());
      tooltip.add(Component.literal(ChatFormatting.DARK_AQUA + StringHelper.translateFormattedString("modifiers.ammo.type", "tooltip", "spartanweaponry",
         ChatFormatting.GRAY + StringHelper.translateString("modifiers.ammo.bolt", "tooltip"))));
      tooltip.add(Component.literal(ChatFormatting.DARK_AQUA + StringHelper.translateFormattedString("modifiers.crossbow.load_time", "tooltip", "spartanweaponry",
         ChatFormatting.GRAY + "" + (float)this.getFullLoadTicks(stack) / 20.0F)));
      tooltip.add(Component.literal(ChatFormatting.DARK_AQUA + StringHelper.translateFormattedString("modifiers.crossbow.aim_time", "tooltip", "spartanweaponry",
         ChatFormatting.GRAY + "" + (float)this.getAimTicks(stack) / 20.0F)));
      tooltip.add(Component.literal(ChatFormatting.DARK_AQUA + StringHelper.translateFormattedString("modifiers.crossbow.speed_multiplier", "tooltip", "spartanweaponry",
         ChatFormatting.GRAY + StringHelper.translateFormattedString("modifiers.crossbow.speed_multiplier.value", "tooltip", "spartanweaponry", this.getBoltSpeed()))));
      tooltip.add(Component.empty());
   }

   @Override
   public void onCraftedBy(ItemStack stack, Level worldIn, Player playerIn) {
      if (this.callback != null) {
         this.callback.onCreateItem(this.material, stack);
      }
   }

   @Override
   public void inventoryTick(ItemStack stack, Level worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
      if (this.callback != null && entityIn instanceof LivingEntity living) {
         this.callback.onItemUpdate(this.material, stack, worldIn, living, itemSlot, isSelected);
      }
   }

   @Override
   public Class<? extends ItemQuiverBase> getRequiredQuiverClass() {
      return ItemQuiverBolt.class;
   }

   @Override
   public boolean isLoaded(ItemStack stack) {
      return NBTHelper.getBoolean(stack, NBT_IS_LOADED);
   }

   @Override
   public float getLoadProgress(ItemStack stack, LivingEntity entity) {
      int fullLoadTicks = this.getFullLoadTicks(stack);
      return entity.isUsingItem() && !NBTHelper.getBoolean(stack, NBT_IS_LOADED)
         ? ((float)fullLoadTicks == 0.0F ? 1.0F : 1.0F - Mth.clamp((float)entity.getUseItemRemainingTicks() / (float)fullLoadTicks, 0.0F, 1.0F))
         : 0.0F;
   }

   public int getFullLoadTicks(ItemStack stack) {
      int i = EnchHelper.level(stack, EnchantmentRegistrySW.CROSSBOW_CHARGE);
      return Math.max(ConfigHandler.crossbowTicksToLoad - 4 * i + this.material.getHarvestLevel() * ConfigHandler.crossbowMaterialLoadModifier, 1);
   }

   public int getAimTicks(ItemStack stack) {
      int i = EnchHelper.level(stack, EnchantmentRegistrySW.CROSSBOW_SHARPSHOOTER);
      return Math.max(10 - 2 * i + this.material.getHarvestLevel() * ConfigHandler.crossbowMaterialAimModifier, 1);
   }
}
