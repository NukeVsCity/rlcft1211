package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.ModSpartanWeaponry;
import com.oblivioussp.spartanweaponry.api.IWeaponPropertyContainer;
import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.weaponproperty.IPropertyCallback;
import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponProperty;
import com.oblivioussp.spartanweaponry.entity.projectile.EntityThrownWeapon;
import com.oblivioussp.spartanweaponry.init.EnchantmentRegistrySW;
import com.oblivioussp.spartanweaponry.init.SoundRegistry;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;
import com.oblivioussp.spartanweaponry.util.EnchHelper;
import com.oblivioussp.spartanweaponry.util.NBTHelper;
import com.oblivioussp.spartanweaponry.util.StringHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 1.12 ItemThrowingWeapon: a stack of max 1 holding maxAmmo "ammo" (NBT AmmoUsed); each throw spawns a projectile carrying a copy with
 * one ammo; breaking costs one ammo instead of the item; caught/picked up copies merge back into the stack with the same UUID.
 * Durability = material uses / 4. Melee attributes as ItemSwordBase.
 */
public class ItemThrowingWeapon extends Item implements IWeaponPropertyContainer {
   public static final String NBT_AMMO = "Ammo";
   public static final String NBT_AMMO_USED = "AmmoUsed";
   public static final String NBT_UUID = "UUID";
   public static final String NBT_ORIGINAL = "Original";
   protected float attackDamage;
   protected double attackSpeed;
   protected List<WeaponProperty> properties;
   protected ToolMaterialEx materialEx;
   protected String modId = null;
   protected String displayName = null;
   protected final String regName;
   protected Boolean canBeCrafted = null;
   protected int maxAmmo;
   protected int maxChargeTicks = 5;
   protected float throwVelocity;
   protected float throwDamageMultiplier;

   public ItemThrowingWeapon(String unlocName, ToolMaterialEx material, float weaponDamageBase, float weaponDamageMultiplier, float weaponSpeed,
                             int maxAmmoCapacity, WeaponProperty... weaponProperties) {
      this(unlocName, material, material.getMaxUses() / 4, true, weaponDamageBase, weaponDamageMultiplier, weaponSpeed, maxAmmoCapacity, weaponProperties);
   }

   protected ItemThrowingWeapon(String unlocName, ToolMaterialEx material, int maxDamage, boolean meleeAttributes, float weaponDamageBase,
                                float weaponDamageMultiplier, float weaponSpeed, int maxAmmoCapacity, WeaponProperty... weaponProperties) {
      super(props(maxDamage, meleeAttributes ? Math.max(0.5F, material.getAttackDamage() * weaponDamageMultiplier + weaponDamageBase - 1.0F) : -1.0F, weaponSpeed));
      this.regName = unlocName;
      this.materialEx = material;
      this.attackDamage = Math.max(0.5F, this.materialEx.getAttackDamage() * weaponDamageMultiplier + weaponDamageBase - 1.0F);
      this.attackSpeed = weaponSpeed;
      this.maxAmmo = maxAmmoCapacity;
      this.properties = new ArrayList<>(Arrays.asList(weaponProperties));
      this.throwVelocity = 1.0F;
      this.throwDamageMultiplier = 1.0F;
   }

   private static Item.Properties props(int maxDamage, float damage, double speed) {
      Item.Properties p = new Item.Properties().durability(maxDamage);
      if (damage >= 0.0F) {
         p.attributes(ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, damage, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, speed - 4.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .build());
      }
      return p;
   }

   @Override
   public String getDescriptionId() {
      return (this.modId != null ? StringHelper.getItemUnlocalizedName(this.regName, this.modId) : StringHelper.getItemUnlocalizedName(this.regName)) + ".name";
   }

   @Override
   public String getCreatorModId(ItemStack itemStack) {
      return this.modId != null ? this.modId : super.getCreatorModId(itemStack);
   }

   public EntityThrownWeapon createThrownWeaponEntity(Level world, Player player) {
      return new EntityThrownWeapon(world, player);
   }

   public static int ammoUsed(ItemStack stack) {
      return NBTHelper.getInt(stack, NBT_AMMO_USED);
   }

   public boolean isEmpty(ItemStack stack) {
      return NBTHelper.hasTag(stack) && ammoUsed(stack) == this.getMaxAmmo(stack);
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level worldIn, Player playerIn, InteractionHand hand) {
      ItemStack stack = playerIn.getItemInHand(hand);
      if (this.isEmpty(stack)) {
         return InteractionResultHolder.fail(stack);
      }
      playerIn.startUsingItem(hand);
      return InteractionResultHolder.success(stack);
   }

   @Override
   public int getEnchantmentValue() {
      return this.materialEx.getEnchantability();
   }

   @Override
   public boolean isEnchantable(ItemStack stack) {
      CompoundTag t = NBTHelper.tag(stack);
      return NBTHelper.hasTag(stack) ? (!t.contains(NBT_ORIGINAL) || t.getBoolean(NBT_ORIGINAL)) : super.isEnchantable(stack);
   }

   @Override
   public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
      return this.isEnchantable(stack) && super.supportsEnchantment(stack, enchantment);
   }

   /** isRepairable false: no crafting grid repair; the anvil still takes the material */
   @Override
   public boolean isRepairable(ItemStack stack) {
      return false;
   }

   @Override
   public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
      if (toRepair.isEmpty() || repair.isEmpty()) {
         return false;
      }
      return this.materialEx.doesOreDictMatch(repair) || super.isValidRepairItem(toRepair, repair);
   }

   /** getDestroySpeed: 1 (no tool classes) */
   @Override
   public float getDestroySpeed(ItemStack stack, BlockState state) {
      return 1.0F;
   }

   @Override
   public boolean mineBlock(ItemStack stack, Level world, BlockState state, BlockPos pos, LivingEntity entityLiving) {
      if (!world.isClientSide && state.getDestroySpeed(world, pos) != 0.0F) {
         this.damageItem(stack, 2, entityLiving);
      }
      return false;
   }

   /** 1.12 ItemStack.attemptDamageItem: unbreaking, sets the damage, true when it went past the max */
   public static boolean attemptDamageItem(ItemStack stack, int amount, Level level, ServerPlayer player) {
      if (!stack.isDamageableItem()) {
         return false;
      }
      if (amount > 0 && level instanceof ServerLevel sl) {
         amount = EnchantmentHelper.processDurabilityChange(sl, stack, amount);
         if (amount <= 0) {
            return false;
         }
      }
      if (player != null && amount != 0) {
         CriteriaTriggers.ITEM_DURABILITY_CHANGED.trigger(player, stack, stack.getDamageValue() + amount);
      }
      int i = stack.getDamageValue() + amount;
      stack.setDamageValue(i);
      return i > stack.getMaxDamage();
   }

   /** 1.12 damageItem: breaking uses up one ammo and resets the damage */
   public void damageItem(ItemStack stack, int damage, LivingEntity entity) {
      if (stack.isDamageableItem() && NBTHelper.hasTag(stack) && ammoUsed(stack) < this.getMaxAmmo(stack)
         && (!(entity instanceof Player p) || !p.getAbilities().instabuild)
         && attemptDamageItem(stack, damage, entity.level(), entity instanceof ServerPlayer sp ? sp : null)) {
         entity.onEquippedItemBroken(stack.getItem(), EquipmentSlot.MAINHAND);
         NBTHelper.setInt(stack, NBT_AMMO_USED, ammoUsed(stack) + 1);
         if (entity instanceof Player p) {
            p.awardStat(Stats.ITEM_BROKEN.get(stack.getItem()));
         }
         stack.setDamageValue(0);
      }
   }

   @Override
   public float getDirectAttackDamage() {
      return this.attackDamage;
   }

   public float getThrownDamageMultiplier() {
      return this.throwDamageMultiplier;
   }

   @Override
   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      if (NBTHelper.hasTag(stack) && ammoUsed(stack) < this.getMaxAmmo(stack)) {
         this.damageItem(stack, 2, attacker);
      }
      return true;
   }

   @Override
   public void releaseUsing(ItemStack stack, Level worldIn, LivingEntity entityLiving, int timeLeft) {
      if (entityLiving instanceof Player player) {
         int maxAmmo = this.getMaxAmmo(stack);
         int ammoCount = maxAmmo - ammoUsed(stack);
         if (ammoCount > 0) {
            int maxCharge = this.getMaxChargeTicks(stack);
            int charge = Math.min(this.getUseDuration(stack, entityLiving) - timeLeft, maxCharge);
            if (!worldIn.isClientSide) {
               EntityThrownWeapon thrown = this.createThrownWeaponEntity(worldIn, player);
               float chargePerc = (float)charge / (float)maxCharge;
               if (thrown == null) {
                  return;
               }
               thrown.setWeapon(stack);
               int velocityBonus = EnchHelper.level(stack, EnchantmentRegistrySW.THROWING_RANGE);
               thrown.shoot(player, player.getXRot(), player.getYRot(), 0.0F, this.throwVelocity * ((float)velocityBonus * 0.2F + 1.0F) * (chargePerc * 0.9F + 0.1F), 0.5F);
               double damageMultiplier = (this.throwDamageMultiplier - 1.0F) * chargePerc + 1.0F;
               thrown.setDamage(((double)this.getDirectAttackDamage() + 1.0) * damageMultiplier);
               int j = EnchHelper.level(stack, EnchantmentRegistrySW.THROWING_DAMAGE);
               if (j > 0) {
                  thrown.setDamage(thrown.getDamage() + (double)j * 0.5 + 0.5);
               }
               int k = EnchHelper.level(stack, Enchantments.KNOCKBACK);
               if (k > 0) {
                  thrown.setKnockbackStrength(k);
               }
               if (EnchHelper.level(stack, EnchantmentRegistrySW.THROWING_FIRE) > 0) {
                  thrown.igniteForSeconds(100);
               }
               if (player.getAbilities().instabuild) {
                  thrown.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
               } else if (thrown.isValidThrowingWeapon()) {
                  ammoCount--;
                  NBTHelper.setInt(stack, NBT_AMMO_USED, maxAmmo - ammoCount);
                  if (ammoCount == 0 && !NBTHelper.getBoolean(stack, NBT_ORIGINAL)) {
                     stack.shrink(1);
                     if (stack.isEmpty()) {
                        player.getInventory().removeItem(stack);
                     }
                  }
               }
               if (thrown.isValidThrowingWeapon()) {
                  stack.setDamageValue(0);
                  worldIn.playSound(null, player.getX(), player.getY(), player.getZ(), SoundRegistry.THROWING_WEAPON_THROW.get(), SoundSource.NEUTRAL, 0.5F,
                     0.4F / (worldIn.getRandom().nextFloat() * 0.4F + 0.8F));
                  worldIn.addFreshEntity(thrown);
               }
               player.awardStat(Stats.ITEM_USED.get(this));
            }
         }
      }
   }

   @Override
   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.BOW;
   }

   @Override
   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return 72000;
   }

   @Override
   public void inventoryTick(ItemStack stack, Level world, Entity entity, int itemSlot, boolean isSelected) {
      if (!world.isClientSide) {
         this.initNBT(stack, true);
      }
      if (entity instanceof LivingEntity living) {
         for (WeaponProperty property : this.properties) {
            IPropertyCallback callback = property.getCallback();
            if (callback != null) {
               callback.onItemUpdate(this.materialEx, stack, world, living, itemSlot, isSelected);
            }
         }
         for (WeaponProperty property : this.materialEx.getAllWeaponProperties()) {
            IPropertyCallback callback = property.getCallback();
            if (callback != null) {
               callback.onItemUpdate(this.materialEx, stack, world, living, itemSlot, isSelected);
            }
         }
      }
   }

   @Override
   public void onCraftedBy(ItemStack stack, Level worldIn, Player playerIn) {
      this.onCreate(stack);
      this.initNBT(stack, true);
   }

   public void onCreate(ItemStack stack) {
      for (WeaponProperty prop : this.properties) {
         IPropertyCallback callback = prop.getCallback();
         if (callback != null) {
            callback.onCreateItem(this.materialEx, stack);
         }
      }
      for (WeaponProperty prop : this.materialEx.getAllWeaponProperties()) {
         IPropertyCallback callback = prop.getCallback();
         if (callback != null) {
            callback.onCreateItem(this.materialEx, stack);
         }
      }
   }

   /** getSubItems: the creative stack has AmmoUsed 0 but no UUID yet */
   public ItemStack creativeStack() {
      ItemStack stack = new ItemStack(this);
      this.onCreate(stack);
      this.initNBT(stack, false);
      return stack;
   }

   protected boolean canBeCrafted() {
      if (this.canBeCrafted == null) {
         this.canBeCrafted = !this.materialEx.getModId().equals("spartanweaponry") || this.materialEx.oreExists();
      }
      return this.canBeCrafted;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flagIn) {
      boolean isShiftPressed = ModSpartanWeaponry.proxy.isShiftKeyDown();
      CompoundTag tag = NBTHelper.tag(stack);
      boolean enchInvalid = tag.getBoolean("enchantmentsInvalid");
      if (NBTHelper.hasTag(stack) && !tag.contains("enchChecked")) {
         // 1.12 set these flags while drawing the tooltip
         enchInvalid = EnchHelper.level(stack, Enchantments.SHARPNESS) != 0 || EnchHelper.level(stack, Enchantments.FIRE_ASPECT) != 0
            || EnchHelper.level(stack, Enchantments.LOOTING) != 0 || EnchHelper.level(stack, Enchantments.KNOCKBACK) != 0
            || EnchHelper.level(stack, Enchantments.SMITE) != 0 || EnchHelper.level(stack, Enchantments.BANE_OF_ARTHROPODS) != 0
            || EnchHelper.level(stack, Enchantments.SWEEPING_EDGE) != 0;
      }
      if (!ConfigHandler.forceDisableUncraftableTooltips && !this.canBeCrafted()) {
         tooltip.add(Component.literal(ChatFormatting.RED + StringHelper.translateFormattedString("cantCraftMissingMaterial", "tooltip", "spartanweaponry",
            StringHelper.translateString(this.materialEx.getOreDictForRepairMaterial(), "material", this.materialEx.getModId()))));
      }
      if (NBTHelper.hasTag(stack)) {
         if (enchInvalid) {
            tooltip.add(Component.literal(ChatFormatting.RED + StringHelper.translateString("invalidEnchantments", "tooltip")));
         }
         if (tag.contains(NBT_ORIGINAL) && !tag.getBoolean(NBT_ORIGINAL)) {
            tooltip.add(Component.literal(ChatFormatting.DARK_RED + StringHelper.translateString("throwable.not_original", "tooltip", "spartanweaponry")));
         }
         if (tag.contains(NBT_AMMO_USED)) {
            int mxAmmo = this.getMaxAmmo(stack);
            tooltip.add(Component.literal(ChatFormatting.DARK_AQUA + StringHelper.translateFormattedString("throwable.ammo", "tooltip", "spartanweaponry",
               ChatFormatting.GRAY + StringHelper.translateFormattedString("throwable.ammo.value", "tooltip", "spartanweaponry", mxAmmo - tag.getInt(NBT_AMMO_USED), mxAmmo))));
         }
      }
      tooltip.add(Component.literal(ChatFormatting.DARK_AQUA + StringHelper.translateFormattedString("throwable.charge_time", "tooltip", "spartanweaponry",
         ChatFormatting.GRAY + StringHelper.translateFormattedString("throwable.charge_time.value", "tooltip", (float)this.getMaxChargeTicks(stack) / 20.0F))));
      if (tag.hasUUID(NBT_UUID) && flagIn.isAdvanced()) {
         tooltip.add(Component.literal(ChatFormatting.DARK_PURPLE + "UUID: " + ChatFormatting.GRAY + tag.getUUID(NBT_UUID)));
      }
      if (!this.properties.isEmpty() || this.materialEx.hasAnyWeaponProperty()) {
         tooltip.add(Component.literal(ChatFormatting.GOLD + StringHelper.translateFormattedString("properties", "tooltip", "spartanweaponry",
            isShiftPressed ? ChatFormatting.DARK_GRAY + StringHelper.translateString("showingDetails", "tooltip", "spartanweaponry")
               : ChatFormatting.DARK_GRAY + StringHelper.translateFormattedString("showDetails", "tooltip", "spartanweaponry", ChatFormatting.AQUA + "SHIFT" + ChatFormatting.DARK_GRAY))));
      }
      for (WeaponProperty property : this.properties) {
         property.addTooltip(stack, tooltip, isShiftPressed);
      }
      if (this.materialEx.hasAnyWeaponProperty()) {
         tooltip.add(Component.literal(ChatFormatting.DARK_AQUA + "Material Bonus:"));
         for (WeaponProperty matProp : this.materialEx.getAllWeaponProperties()) {
            matProp.addTooltip(stack, tooltip, isShiftPressed);
         }
      }
      tooltip.add(Component.empty());
   }

   @Override
   public Component getName(ItemStack stack) {
      return this.displayName != null
         ? Component.translatable(String.format("item.%s:%s.name", "spartanweaponry", this.displayName), Component.translatable(this.materialEx.getFullUnlocName()))
         : super.getName(stack);
   }

   public ItemThrowingWeapon addWeaponProperty(WeaponProperty prop) {
      this.properties.add(prop);
      return this;
   }

   @Override
   public boolean hasWeaponProperty(WeaponProperty prop) {
      return this.properties.contains(prop) || this.materialEx.getAllWeaponProperties().contains(prop);
   }

   @Override
   public WeaponProperty getFirstWeaponPropertyWithType(String type) {
      for (WeaponProperty property : this.properties) {
         if (property.getType().equals(type)) {
            return property;
         }
      }
      for (WeaponProperty property : this.materialEx.getAllWeaponProperties()) {
         if (property.getType().equals(type)) {
            return property;
         }
      }
      return null;
   }

   @Override
   public List<WeaponProperty> getAllWeaponPropertiesWithType(String type) {
      List<WeaponProperty> result = new ArrayList<>();
      for (WeaponProperty property : this.properties) {
         if (property.getType().equals(type)) {
            result.add(property);
         }
      }
      for (WeaponProperty property : this.materialEx.getAllWeaponProperties()) {
         if (property.getType().equals(type)) {
            result.add(property);
         }
      }
      return result.isEmpty() ? null : result;
   }

   @Override
   public List<WeaponProperty> getAllWeaponProperties() {
      return new ArrayList<>(this.properties);
   }

   @Override
   public ToolMaterialEx getMaterialEx() {
      return this.materialEx;
   }

   protected void initNBT(ItemStack stack, boolean initUUID) {
      CompoundTag tag = NBTHelper.tag(stack);
      boolean needAmmo = !tag.contains(NBT_AMMO_USED);
      boolean needUUID = initUUID && !tag.hasUUID(NBT_UUID);
      if (!NBTHelper.hasTag(stack) || needAmmo || needUUID) {
         int maxAmmo = this.getMaxAmmo(stack);
         NBTHelper.edit(stack, t -> {
            if (!t.contains(NBT_AMMO_USED)) {
               if (t.contains(NBT_AMMO)) {
                  t.putInt(NBT_AMMO_USED, maxAmmo - t.getInt(NBT_AMMO));
                  t.remove(NBT_AMMO);
               }
               t.putInt(NBT_AMMO_USED, 0);
            }
            if (initUUID && !t.hasUUID(NBT_UUID)) {
               t.putUUID(NBT_UUID, UUID.randomUUID());
               t.putBoolean(NBT_ORIGINAL, true);
            }
         });
      }
   }

   public int getMaxAmmo(ItemStack stack) {
      int level = EnchHelper.level(stack, EnchantmentRegistrySW.THROWING_AMMO);
      int increasePerLevel = Math.max((int)((float)this.maxAmmo * 0.25F), 1);
      return this.maxAmmo + increasePerLevel * level;
   }

   public int getMaxAmmoBase() {
      return this.maxAmmo;
   }

   public int getMaxChargeTicks(ItemStack stack) {
      return (int)((float)this.maxChargeTicks * (1.0F - (float)EnchHelper.level(stack, EnchantmentRegistrySW.THROWING_CHARGE) * 0.2F));
   }
}
