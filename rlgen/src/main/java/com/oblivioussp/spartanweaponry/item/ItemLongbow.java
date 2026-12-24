package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.ModSpartanWeaponry;
import com.oblivioussp.spartanweaponry.api.IWeaponCallback;
import com.oblivioussp.spartanweaponry.api.ToolMaterialEx;
import com.oblivioussp.spartanweaponry.entity.projectile.EntityArrow112;
import com.oblivioussp.spartanweaponry.util.ConfigHandler;
import com.oblivioussp.spartanweaponry.util.EnchHelper;
import com.oblivioussp.spartanweaponry.util.StringHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.EventHooks;

/**
 * 1.12 ItemLongbow (an ItemBow): durability material uses * 1.5, draw time floor(1.1 * 20) + harvest level ticks, max arrow speed 1.1 +
 * 0.05 per harvest level, crit only when released exactly at full draw, any ItemArrow from off hand, main hand, then inventory.
 */
public class ItemLongbow extends BowItem implements IHudQuiverDisplay {
   protected ToolMaterialEx material;
   protected String modId = null;
   protected String displayName = null;
   protected final String regName;
   protected Boolean canBeCrafted = null;
   protected IWeaponCallback callback = null;

   public ItemLongbow(String unlocName, ToolMaterialEx toolMaterial) {
      super(new Item.Properties().durability((int)((float)toolMaterial.getMaxUses() * 1.5F)));
      this.regName = unlocName;
      this.material = toolMaterial;
   }

   public ItemLongbow(String unlocName, String externalModId, ToolMaterialEx material) {
      this(unlocName, material);
      this.modId = externalModId;
      this.displayName = "longbow_custom";
   }

   public ItemLongbow(String unlocName, String externalModId, ToolMaterialEx material, IWeaponCallback weaponCallback) {
      this(unlocName, externalModId, material);
      this.callback = weaponCallback;
   }

   @Override
   public String getDescriptionId() {
      return (this.modId != null ? StringHelper.getItemUnlocalizedName(this.regName, this.modId) : StringHelper.getItemUnlocalizedName(this.regName)) + ".name";
   }

   @Override
   public String getCreatorModId(ItemStack itemStack) {
      return this.modId != null ? this.modId : super.getCreatorModId(itemStack);
   }

   public static boolean isArrow(ItemStack stack) {
      return stack.getItem() instanceof ArrowItem;
   }

   protected ItemStack findAmmo(Player player) {
      if (isArrow(player.getItemInHand(InteractionHand.OFF_HAND))) {
         return player.getItemInHand(InteractionHand.OFF_HAND);
      } else if (isArrow(player.getItemInHand(InteractionHand.MAIN_HAND))) {
         return player.getItemInHand(InteractionHand.MAIN_HAND);
      }
      for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
         ItemStack itemstack = player.getInventory().getItem(i);
         if (isArrow(itemstack)) {
            return itemstack;
         }
      }
      return ItemStack.EMPTY;
   }

   @Override
   public void releaseUsing(ItemStack stack, Level worldIn, LivingEntity entityLiving, int timeLeft) {
      if (entityLiving instanceof Player entityplayer) {
         boolean flag = entityplayer.getAbilities().instabuild || EnchHelper.level(stack, Enchantments.INFINITY) > 0;
         ItemStack itemstack = this.findAmmo(entityplayer);
         int i = this.getUseDuration(stack, entityLiving) - timeLeft;
         i = EventHooks.onArrowLoose(stack, worldIn, entityplayer, i, !itemstack.isEmpty() || flag);
         if (i < 0) {
            return;
         }
         if (!itemstack.isEmpty() || flag) {
            if (itemstack.isEmpty()) {
               itemstack = new ItemStack(Items.ARROW);
            }
            float f = this.getArrowSpeed(i);
            if ((double)f >= 0.1) {
               boolean flag1 = entityplayer.getAbilities().instabuild
                  || itemstack.getItem() instanceof ArrowItem ai && (ai.isInfinite(itemstack, stack, entityplayer) || itemstack.is(Items.ARROW) && EnchHelper.level(stack, Enchantments.INFINITY) > 0);
               if (!worldIn.isClientSide) {
                  ArrowItem itemarrow = (ArrowItem)(itemstack.getItem() instanceof ArrowItem ? itemstack.getItem() : Items.ARROW);
                  AbstractArrow entityarrow = itemarrow.createArrow(worldIn, itemstack, entityplayer, stack);
                  if (entityarrow instanceof EntityArrow112 a) {
                     a.shoot(entityplayer, entityplayer.getXRot(), entityplayer.getYRot(), 0.0F, f * 3.0F, 0.5F);
                  } else {
                     shootVanilla(entityarrow, entityplayer, f * 3.0F, 0.5F);
                  }
                  if (i == this.getDrawTicks()) {
                     entityarrow.setCritArrow(true);
                  }
                  // vanilla arrows get power, punch and flame from the bow through their 1.21 enchantment effects (same numbers as 1.12)
                  if (entityarrow instanceof EntityArrow112 a) {
                     int j = EnchHelper.level(stack, Enchantments.POWER);
                     if (j > 0) {
                        a.setDamage(a.getDamage() + (double)j * 0.5 + 0.5);
                     }
                     int k = EnchHelper.level(stack, Enchantments.PUNCH);
                     if (k > 0) {
                        a.setKnockbackStrength(k);
                     }
                     if (EnchHelper.level(stack, Enchantments.FLAME) > 0) {
                        a.igniteForSeconds(100);
                     }
                  }
                  stack.hurtAndBreak(1, entityplayer, LivingEntity.getSlotForHand(entityplayer.getUsedItemHand()));
                  if (flag1) {
                     entityarrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
                  }
                  worldIn.addFreshEntity(entityarrow);
               }
               worldIn.playSound(null, entityplayer.getX(), entityplayer.getY(), entityplayer.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.NEUTRAL, 1.0F,
                  1.0F / (worldIn.getRandom().nextFloat() * 0.4F + 1.2F) + f * 0.5F);
               if (!flag1) {
                  itemstack.shrink(1);
                  if (itemstack.isEmpty()) {
                     entityplayer.getInventory().removeItem(itemstack);
                  }
               }
               entityplayer.awardStat(Stats.ITEM_USED.get(this));
            }
         }
      }
   }

   /** 1.12 EntityArrow.shoot(shooter, pitch, yaw, 0, velocity, inaccuracy) for a vanilla arrow */
   public static void shootVanilla(AbstractArrow arrow, Entity shooter, float velocity, float inaccuracy) {
      float pitch = shooter.getXRot();
      float yaw = shooter.getYRot();
      float f = -Mth.sin(yaw * (float)(Math.PI / 180.0)) * Mth.cos(pitch * (float)(Math.PI / 180.0));
      float f1 = -Mth.sin(pitch * (float)(Math.PI / 180.0));
      float f2 = Mth.cos(yaw * (float)(Math.PI / 180.0)) * Mth.cos(pitch * (float)(Math.PI / 180.0));
      arrow.shoot(f, f1, f2, velocity, inaccuracy);
      net.minecraft.world.phys.Vec3 sm = shooter.getDeltaMovement();
      net.minecraft.world.phys.Vec3 m = arrow.getDeltaMovement();
      arrow.setDeltaMovement(m.x + sm.x, shooter.onGround() ? m.y : m.y + sm.y, m.z + sm.z);
   }

   public float getArrowSpeed(int charge) {
      float f = (float)charge / 20.0F;
      f = (f * f + f * 2.0F) / 3.0F;
      float maxArrowSpeed = this.getMaxArrowSpeed();
      if (f > maxArrowSpeed) {
         f = maxArrowSpeed;
      }
      return f;
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level worldIn, Player playerIn, InteractionHand handIn) {
      ItemStack bow = playerIn.getItemInHand(handIn);
      boolean flag = !this.findAmmo(playerIn).isEmpty() || EnchHelper.level(bow, Enchantments.INFINITY) > 0;
      InteractionResultHolder<ItemStack> ret = EventHooks.onArrowNock(bow, worldIn, playerIn, handIn, flag);
      if (ret != null) {
         return ret;
      }
      if (!playerIn.getAbilities().instabuild && !flag) {
         return InteractionResultHolder.fail(bow);
      }
      playerIn.startUsingItem(handIn);
      return InteractionResultHolder.consume(bow);
   }

   @Override
   public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
      if (toRepair.isEmpty() || repair.isEmpty()) {
         return false;
      }
      return this.material.doesOreDictMatch(repair) || super.isValidRepairItem(toRepair, repair);
   }

   @Override
   public int getEnchantmentValue() {
      return 1;
   }

   @Override
   public Component getName(ItemStack stack) {
      return this.displayName != null
         ? Component.translatable(String.format("item.%s:%s.name", "spartanweaponry", this.displayName), Component.translatable(this.material.getFullUnlocName()))
         : super.getName(stack);
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flagIn) {
      boolean isShiftPressed = ModSpartanWeaponry.proxy.isShiftKeyDown();
      if (this.canBeCrafted == null) {
         // 1.12 sets canBeCrafted on the first tooltip and only shows the warning from the second one on
         this.canBeCrafted = !this.material.getModId().equals("spartanweaponry") || this.material.oreExists();
      } else if (!ConfigHandler.forceDisableUncraftableTooltips && !this.canBeCrafted) {
         tooltip.add(Component.literal(ChatFormatting.RED + StringHelper.translateFormattedString("cantCraftMissingMaterial", "tooltip", "spartanweaponry",
            StringHelper.translateString(this.material.getOreDictForRepairMaterial(), "material", this.material.getModId()))));
      }
      if (this.callback != null) {
         this.callback.onTooltip(this.material, stack, ctx.level(), tooltip);
         tooltip.add(Component.empty());
      }
      tooltip.add(Component.literal(ChatFormatting.GOLD + StringHelper.translateFormattedString("description", "tooltip", "spartanweaponry",
         isShiftPressed ? ChatFormatting.DARK_GRAY + StringHelper.translateString("showingDescription", "tooltip", "spartanweaponry")
            : ChatFormatting.DARK_GRAY + StringHelper.translateFormattedString("showDescription", "tooltip", "spartanweaponry", ChatFormatting.AQUA + "SHIFT" + ChatFormatting.DARK_GRAY))));
      if (isShiftPressed) {
         tooltip.add(Component.literal(StringHelper.translateString("longbow", "tooltip")));
         tooltip.add(Component.literal(StringHelper.translateString("longbow.desc", "tooltip")));
      }
      tooltip.add(Component.empty());
      tooltip.add(Component.literal(ChatFormatting.DARK_AQUA + StringHelper.translateFormattedString("modifiers.ammo.type", "tooltip", "spartanweaponry",
         ChatFormatting.GRAY + StringHelper.translateString("modifiers.ammo.arrow", "tooltip"))));
      tooltip.add(Component.literal(ChatFormatting.DARK_AQUA + StringHelper.translateFormattedString("modifiers.longbow.draw_length", "tooltip", "spartanweaponry",
         ChatFormatting.GRAY + "" + (float)this.getDrawTicks() / 20.0F)));
      tooltip.add(Component.literal(ChatFormatting.DARK_AQUA + StringHelper.translateFormattedString("modifiers.longbow.speed_multiplier", "tooltip", "spartanweaponry",
         ChatFormatting.GRAY + StringHelper.translateFormattedString("modifiers.longbow.speed_multiplier.value", "tooltip", "spartanweaponry", this.getMaxArrowSpeed()))));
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
      return ItemQuiverArrow.class;
   }

   public int getDrawTicks() {
      return Mth.floor(ConfigHandler.multiplierLongbow * 20.0F) + this.material.getHarvestLevel() * ConfigHandler.materialDrawModifierLongbow;
   }

   public float getMaxArrowSpeed() {
      return ConfigHandler.multiplierLongbow + (float)this.material.getHarvestLevel() * ConfigHandler.materialSpeedModifierLongbow;
   }
}
