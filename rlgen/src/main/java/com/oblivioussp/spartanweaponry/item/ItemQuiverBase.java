package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.ModSpartanWeaponry;
import com.oblivioussp.spartanweaponry.inventory.ContainerQuiver;
import com.oblivioussp.spartanweaponry.util.NBTHelper;
import com.oblivioussp.spartanweaponry.util.StringHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ComponentItemHandler;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * 1.12 ItemQuiverBase: 4/6/9 ammo stacks (1.12 item handler capability = the minecraft:container component), right click opens it,
 * sneak + right click toggles ammo collecting (NBT ammoCollect). The Baubles body slot render is not ported (no Baubles yet).
 */
public abstract class ItemQuiverBase extends ItemSW {
   public static final String NBT_AMMO_COLLECT = "ammoCollect";
   public static final String NBT_OFFHAND_MOVED = "offhandMoved";
   protected int arrowSlots;

   public ItemQuiverBase(String unlocName, int inventorySize) {
      super(unlocName, new Item.Properties().stacksTo(1).component(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
      this.arrowSlots = inventorySize;
   }

   public static IItemHandler handler(ItemStack quiver) {
      return new ComponentItemHandler(quiver, DataComponents.CONTAINER, ((ItemQuiverBase)quiver.getItem()).getInventorySlots());
   }

   /** the "arrow" model predicate: filled slots, max 3 (5 for the heavy quiver) */
   public int getArrowCount(ItemStack stack) {
      int arrows = 0;
      ItemContainerContents c = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
      for (ItemStack item : c.nonEmptyItems()) {
         arrows++;
      }
      if (this.arrowSlots == 9) {
         return Math.min(arrows, 5);
      }
      return Math.min(arrows, 3);
   }

   public int getInventorySlots() {
      return this.arrowSlots;
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level worldIn, Player playerIn, InteractionHand handIn) {
      ItemStack heldItem = playerIn.getItemInHand(handIn);
      if (!worldIn.isClientSide) {
         if (!playerIn.isShiftKeyDown()) {
            openGui((ServerPlayer)playerIn, heldItem, handIn == InteractionHand.MAIN_HAND ? SlotType.MAIN_HAND : SlotType.OFF_HAND, -1);
            return InteractionResultHolder.success(heldItem);
         }
         boolean ammoCollect = !NBTHelper.getBoolean(heldItem, NBT_AMMO_COLLECT);
         NBTHelper.setBoolean(heldItem, NBT_AMMO_COLLECT, ammoCollect);
         String collectStatus = ammoCollect ? "enabled" : "disabled";
         ChatFormatting collectColour = ammoCollect ? ChatFormatting.GREEN : ChatFormatting.RED;
         playerIn.displayClientMessage(Component.translatable("message.spartanweaponry:ammoCollectToggle",
            Component.translatable("tooltip.spartanweaponry:" + collectStatus).withStyle(collectColour)), true);
         return InteractionResultHolder.fail(heldItem);
      }
      return InteractionResultHolder.pass(heldItem);
   }

   public static void openGui(ServerPlayer player, ItemStack quiver, SlotType slotType, int slot) {
      player.openMenu(new SimpleMenuProvider((id, inv, p) -> new ContainerQuiver(id, inv, quiver), quiver.getHoverName()), buf -> {
         buf.writeVarInt(slotType.ordinal());
         buf.writeVarInt(slot);
      });
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flagIn) {
      int itemCount = 0;
      tooltip.add(Component.literal(ChatFormatting.DARK_AQUA + StringHelper.translateFormattedString("quiver_capacity", "tooltip", "spartanweaponry",
         ChatFormatting.GRAY + "" + this.arrowSlots)));
      boolean ammoCollect = NBTHelper.getBoolean(stack, NBT_AMMO_COLLECT);
      String collectStatus = ammoCollect ? "enabled" : "disabled";
      ChatFormatting statusColour = ammoCollect ? ChatFormatting.GREEN : ChatFormatting.RED;
      tooltip.add(Component.literal(ChatFormatting.DARK_AQUA + StringHelper.translateFormattedString("quiver_collect_status", "tooltip", "spartanweaponry",
         statusColour + StringHelper.translateString(collectStatus, "tooltip"))));
      tooltip.add(Component.literal(ChatFormatting.DARK_AQUA + StringHelper.translateString("quiver_contains", "tooltip")));
      boolean shift = ModSpartanWeaponry.proxy.isShiftKeyDown();
      for (ItemStack slotStack : stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItems()) {
         if (itemCount < 2 || shift) {
            tooltip.add(Component.literal("  " + StringHelper.translateFormattedString("quiver_ammo", "tooltip", "spartanweaponry", slotStack.getCount(),
               ChatFormatting.AQUA + slotStack.getHoverName().getString())));
         } else if (itemCount == 2) {
            tooltip.add(Component.literal(ChatFormatting.DARK_GRAY + StringHelper.translateFormattedString("quiver_show_contents", "tooltip", "spartanweaponry",
               ChatFormatting.AQUA + "SHIFT" + ChatFormatting.DARK_GRAY)));
         }
         itemCount++;
      }
      if (itemCount == 0) {
         tooltip.add(Component.literal("  " + StringHelper.translateString("quiver_none", "tooltip")));
      }
   }

   public abstract boolean isAmmoValid(ItemStack ammo, ItemStack quiver);

   public enum SlotType {
      UNDEFINED,
      MAIN_HAND,
      OFF_HAND,
      HOTBAR,
      BAUBLE
   }
}
