package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.ModSpartanWeaponry;
import com.oblivioussp.spartanweaponry.api.IWeaponPropertyContainer;
import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.api.WeaponProperties;
import com.oblivioussp.spartanweaponry.api.weaponproperty.IPropertyCallback;
import com.oblivioussp.spartanweaponry.api.weaponproperty.WeaponProperty;
import com.oblivioussp.spartanweaponry.entity.projectile.EntityThrownWeapon;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;
import com.oblivioussp.spartanweaponry.util.EnchHelper;
import com.oblivioussp.spartanweaponry.util.StringHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

/**
 * 1.12 ItemSwordBase (an ItemSword): attack damage max(0.5, material damage * multiplier + base - 1) (+1 player base), attack speed from
 * the config, weapon properties of the weapon and the material, the "throwable" right click throw (daggers), shield breach. Reach
 * weapons get the 1.21 entity interaction range (1.12: the extended ray trace of EventHandlerClient, reach - 5 + REACH_DISTANCE 5 =
 * the property magnitude; 1.21 base range 3).
 */
public class ItemSwordBase extends SwordItem implements IWeaponPropertyContainer {
   public static final ResourceLocation REACH_MODIFIER = ResourceLocation.fromNamespaceAndPath("spartanweaponry", "reach");
   protected float attackDamage;
   protected double attackSpeed;
   protected List<WeaponProperty> properties;
   protected ToolMaterialEx materialEx;
   protected String modId = null;
   protected String displayName = null;
   protected final String regName;
   protected Boolean canBeCrafted = null;

   public ItemSwordBase(String unlocName, ToolMaterialEx material, float weaponBaseDamage, float weaponDamageMultiplier, double weaponSpeed,
                        WeaponProperty... weaponProperties) {
      this(unlocName, material, material.getMaterial(), defaultTool(), weaponBaseDamage, weaponDamageMultiplier, weaponSpeed, weaponProperties);
   }

   protected ItemSwordBase(String unlocName, ToolMaterialEx material, Tier tier, Tool tool, float weaponBaseDamage, float weaponDamageMultiplier,
                           double weaponSpeed, WeaponProperty... weaponProperties) {
      super(tier, new Item.Properties().attributes(attributes(Math.max(0.5F, material.getAttackDamage() * weaponDamageMultiplier + weaponBaseDamage - 1.0F),
         weaponSpeed, weaponProperties)), tool);
      this.regName = unlocName;
      this.materialEx = material;
      this.attackDamage = Math.max(0.5F, this.materialEx.getAttackDamage() * weaponDamageMultiplier + weaponBaseDamage - 1.0F);
      this.attackSpeed = weaponSpeed;
      this.properties = new ArrayList<>(Arrays.asList(weaponProperties));
   }

   /** ItemSword.getDestroySpeed: web 15, plants/vines/leaves/gourds 1.5 */
   public static Tool defaultTool() {
      return SwordItem.createToolProperties();
   }

   /** getItemAttributeModifiers(MAINHAND): damage, speed - 4, and the reach of the reach property */
   public static ItemAttributeModifiers attributes(float damage, double speed, WeaponProperty... props) {
      ItemAttributeModifiers.Builder b = ItemAttributeModifiers.builder()
         .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, damage, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
         .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, speed - 4.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
      for (WeaponProperty p : props) {
         if (p.getType().equals(WeaponProperties.PROPERTY_TYPE_REACH)) {
            b.add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(REACH_MODIFIER, p.getMagnitude() - 3.0F, AttributeModifier.Operation.ADD_VALUE),
               EquipmentSlotGroup.MAINHAND);
         }
      }
      return b.build();
   }

   @Override
   public String getDescriptionId() {
      return (this.modId != null ? StringHelper.getItemUnlocalizedName(this.regName, this.modId) : StringHelper.getItemUnlocalizedName(this.regName)) + ".name";
   }

   @Override
   public String getCreatorModId(ItemStack itemStack) {
      return this.modId != null ? this.modId : super.getCreatorModId(itemStack);
   }

   @Override
   public void inventoryTick(ItemStack stack, Level world, Entity entity, int itemSlot, boolean isSelected) {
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

   public float getAttackDamage() {
      return this.materialEx.getAttackDamage();
   }

   @Override
   public int getEnchantmentValue() {
      return this.materialEx.getEnchantability();
   }

   @Override
   public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
      if (toRepair.isEmpty() || repair.isEmpty()) {
         return false;
      }
      return this.materialEx.doesOreDictMatch(repair) || super.isValidRepairItem(toRepair, repair);
   }

   @Override
   public boolean canDisableShield(ItemStack stack, ItemStack shield, LivingEntity entity, LivingEntity attacker) {
      return this.hasWeaponProperty(WeaponProperties.SHIELD_BREACH);
   }

   public Component getName(ItemStack stack) {
      return this.displayName != null
         ? Component.translatable(String.format("item.%s:%s.name", "spartanweaponry", this.displayName), Component.translatable(this.materialEx.getFullUnlocName()))
         : super.getName(stack);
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
      if (!ConfigHandler.forceDisableUncraftableTooltips && !this.canBeCrafted()) {
         tooltip.add(Component.literal(ChatFormatting.RED + StringHelper.translateFormattedString("cantCraftMissingMaterial", "tooltip", "spartanweaponry",
            StringHelper.translateString(this.materialEx.getOreDictForRepairMaterial(), "material", this.materialEx.getModId()))));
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
      super.appendHoverText(stack, ctx, tooltip, flagIn);
   }

   @Override
   public float getDirectAttackDamage() {
      return this.attackDamage;
   }

   @Override
   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      for (WeaponProperty prop : this.properties) {
         IPropertyCallback callback = prop.getCallback();
         if (callback != null) {
            callback.onHitEntity(this.materialEx, stack, target, attacker, null);
         }
      }
      for (WeaponProperty prop : this.materialEx.getAllWeaponProperties()) {
         IPropertyCallback callback = prop.getCallback();
         if (callback != null) {
            callback.onHitEntity(this.materialEx, stack, target, attacker, null);
         }
      }
      return super.hurtEnemy(stack, target, attacker);
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level worldIn, Player playerIn, InteractionHand hand) {
      if (this.getFirstWeaponPropertyWithType("throwable") != null) {
         ItemStack stack = playerIn.getItemInHand(hand);
         playerIn.startUsingItem(hand);
         return InteractionResultHolder.success(stack);
      }
      return super.use(worldIn, playerIn, hand);
   }

   /** the 1.12 dagger throw (onPlayerStoppedUsing): charge up to 5 ticks, a real EntityThrownWeapon carrying the dagger */
   @Override
   public void releaseUsing(ItemStack stack, Level worldIn, LivingEntity entityLiving, int timeLeft) {
      if (this.getFirstWeaponPropertyWithType("throwable") != null && entityLiving instanceof Player player) {
         int charge = this.getUseDuration(stack, entityLiving) - timeLeft;
         if (charge >= 5) {
            charge = 5;
         }
         if (!worldIn.isClientSide && charge > 2) {
            EntityThrownWeapon thrown = new EntityThrownWeapon(worldIn, player);
            thrown.setWeapon(stack);
            thrown.shoot(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F * ((float)charge / 10.0F + 0.5F), 0.5F);
            thrown.setDamage((double)this.getDirectAttackDamage() + 1.0);
            double damageModifier = 0.0;
            int j = EnchHelper.level(stack, Enchantments.SHARPNESS);
            if (j > 0) {
               damageModifier = 0.5 + (double)j * 0.5;
            }
            if (damageModifier > 0.0) {
               thrown.setDamage(thrown.getDamage() + damageModifier);
            }
            int k = EnchHelper.level(stack, Enchantments.KNOCKBACK);
            if (k > 0) {
               thrown.setKnockbackStrength(k);
            }
            if (EnchHelper.level(stack, Enchantments.FIRE_ASPECT) > 0) {
               thrown.igniteForSeconds(100);
            }
            if (player.getAbilities().instabuild) {
               thrown.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            } else if (thrown.isValidThrowingWeapon()) {
               stack.shrink(1);
               if (stack.isEmpty()) {
                  player.getInventory().removeItem(stack);
               }
            }
            if (thrown.isValidThrowingWeapon()) {
               worldIn.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SPLASH_POTION_THROW, SoundSource.NEUTRAL, 0.5F,
                  0.4F / (worldIn.getRandom().nextFloat() * 0.4F + 0.8F));
               worldIn.addFreshEntity(thrown);
            }
            player.awardStat(Stats.ITEM_USED.get(this));
         }
      }
      super.releaseUsing(stack, worldIn, entityLiving, timeLeft);
   }

   @Override
   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return this.getFirstWeaponPropertyWithType("throwable") != null ? 72000 : super.getUseDuration(stack, entity);
   }

   @Override
   public UseAnim getUseAnimation(ItemStack stack) {
      return this.getFirstWeaponPropertyWithType("throwable") != null ? UseAnim.BOW : super.getUseAnimation(stack);
   }

   @Override
   public void onCraftedBy(ItemStack stack, Level worldIn, Player playerIn) {
      this.onCreate(stack);
      super.onCraftedBy(stack, worldIn, playerIn);
   }

   /** the property onCreateItem callbacks (also getSubItems) */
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

   /** canApplyAtEnchantingTable: sweeping only for "normal" sweep weapons (longsword, katana, saber) */
   @Override
   public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
      if (enchantment.is(Enchantments.SWEEPING_EDGE)) {
         WeaponProperty prop = this.getFirstWeaponPropertyWithType("sweep_damage");
         return prop != null && prop.getLevel() == 1;
      }
      return super.supportsEnchantment(stack, enchantment);
   }

   @Override
   public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
      return this.supportsEnchantment(stack, enchantment) && super.isPrimaryItemFor(stack, enchantment);
   }

   public ItemSwordBase addWeaponProperty(WeaponProperty prop) {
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
}
