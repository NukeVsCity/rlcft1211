package com.oblivioussp.spartanweaponry.inventory;

import com.oblivioussp.spartanweaponry.init.ItemRegistrySW;
import com.oblivioussp.spartanweaponry.item.ItemQuiverBase;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/**
 * 1.12 ContainerQuiverArrow / ContainerQuiverBolt (one menu for both): the quiver slots (only valid ammo), player inventory, hotbar and the
 * off hand slot left of the hotbar; quivers in the menu cannot be clicked.
 */
public class ContainerQuiver extends AbstractContainerMenu {
   protected final ItemStack quiver;
   protected final IItemHandler handler;
   protected int playerInvStart;
   protected int playerInvEnd;
   protected int hotbarStart;
   protected int hotbarEnd;

   public ContainerQuiver(int id, Inventory inventoryPlayer, ItemStack quiverStack) {
      super(ItemRegistrySW.QUIVER_MENU.get(), id);
      this.quiver = quiverStack;
      this.handler = ItemQuiverBase.handler(quiverStack);
      this.playerInvStart = this.handler.getSlots();
      this.playerInvEnd = this.playerInvStart + 26;
      this.hotbarStart = this.playerInvEnd + 1;
      this.hotbarEnd = this.hotbarStart + 8;
      this.addInventorySlots();
      this.addPlayerSlots(inventoryPlayer);
   }

   /** client side: the quiver is found from the slot type sent by the server */
   public static ContainerQuiver fromNetwork(int id, Inventory inv, FriendlyByteBuf buf) {
      ItemQuiverBase.SlotType type = ItemQuiverBase.SlotType.values()[buf.readVarInt()];
      int slot = buf.readVarInt();
      ItemStack quiver = switch (type) {
         case MAIN_HAND -> inv.player.getMainHandItem();
         case OFF_HAND -> inv.player.getOffhandItem();
         case HOTBAR -> inv.getItem(slot);
         default -> ItemStack.EMPTY;
      };
      if (!(quiver.getItem() instanceof ItemQuiverBase)) {
         quiver = new ItemStack(ItemRegistrySW.quiverArrowLight.get());
      }
      return new ContainerQuiver(id, inv, quiver);
   }

   public ItemStack getQuiver() {
      return this.quiver;
   }

   protected void addInventorySlots() {
      int slotStartX = 53;
      int slotStartY = 20;
      if (this.handler.getSlots() == 6) {
         slotStartX = 35;
      } else if (this.handler.getSlots() == 9) {
         slotStartX = 8;
      }
      final ItemQuiverBase item = (ItemQuiverBase)this.quiver.getItem();
      for (int i = 0; i < this.handler.getSlots(); i++) {
         this.addSlot(new SlotItemHandler(this.handler, i, slotStartX + 18 * i, slotStartY) {
            @Override
            public boolean mayPlace(ItemStack stack) {
               return item.isAmmoValid(stack, ContainerQuiver.this.quiver) && super.mayPlace(stack);
            }
         });
      }
   }

   protected void addPlayerSlots(Inventory inventoryPlayer) {
      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlot(new Slot(inventoryPlayer, 9 + i * 9 + j, 8 + j * 18, 51 + i * 18));
         }
      }
      for (int i = 0; i < 9; i++) {
         this.addSlot(new Slot(inventoryPlayer, i, 8 + i * 18, 109));
      }
      this.addSlot(new Slot(inventoryPlayer, 40, -21, 109) {
         @Override
         public com.mojang.datafixers.util.Pair<net.minecraft.resources.ResourceLocation, net.minecraft.resources.ResourceLocation> getNoItemIcon() {
            return com.mojang.datafixers.util.Pair.of(InventoryMenu.BLOCK_ATLAS, InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD);
         }
      });
   }

   @Override
   public boolean stillValid(Player player) {
      return player.getInventory().contains(this.quiver);
   }

   @Override
   public ItemStack quickMoveStack(Player player, int slotIdx) {
      ItemStack stack = ItemStack.EMPTY;
      Slot slot = this.slots.get(slotIdx);
      if (slot != null && slot.hasItem()) {
         ItemStack slotStack = slot.getItem();
         stack = slotStack.copy();
         if (slotIdx >= 0 && slotIdx < this.handler.getSlots()) {
            if (!this.moveItemStackTo(slotStack, this.hotbarStart, this.hotbarEnd + 1, false)
               && !this.moveItemStackTo(slotStack, this.playerInvStart, this.playerInvEnd + 1, false)) {
               return ItemStack.EMPTY;
            }
         } else if (slotIdx >= this.playerInvStart && slotIdx <= this.hotbarEnd && slot.mayPlace(stack)
            && !this.moveItemStackTo(slotStack, 0, this.playerInvStart, false)) {
            return ItemStack.EMPTY;
         }
         if (slotStack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }
         if (slotStack.getCount() == stack.getCount()) {
            return ItemStack.EMPTY;
         }
         slot.onTake(player, slotStack);
      }
      return stack;
   }

   @Override
   public void clicked(int slot, int dragType, ClickType clickType, Player player) {
      if (slot >= 0 && slot < this.slots.size() && this.getSlot(slot).getItem().getItem() instanceof ItemQuiverBase) {
         return;
      }
      super.clicked(slot, dragType, clickType, player);
   }
}
