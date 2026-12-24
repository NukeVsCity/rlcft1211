package com.oblivioussp.spartanweaponry.network;

import com.oblivioussp.spartanweaponry.item.ItemQuiverBase;
import com.oblivioussp.spartanweaponry.util.QuiverHelper;
import com.oblivioussp.spartanweaponry.util.StringHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 1.12 NetworkHandler: PacketKeyHandle (quiver key: open the quiver for the held weapon, else the first hotbar quiver). */
public final class NetworkHandler {
   private NetworkHandler() {
   }

   public record PacketKeyHandle() implements CustomPacketPayload {
      public static final Type<PacketKeyHandle> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("spartanweaponry", "key_handle"));
      public static final StreamCodec<ByteBuf, PacketKeyHandle> CODEC = StreamCodec.unit(new PacketKeyHandle());

      @Override
      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public static void register(RegisterPayloadHandlersEvent ev) {
      ev.registrar("spartanweaponry").playToServer(PacketKeyHandle.TYPE, PacketKeyHandle.CODEC, NetworkHandler::handleKey);
   }

   private static void handleKey(PacketKeyHandle msg, IPayloadContext ctx) {
      ctx.enqueueWork(() -> {
         if (!(ctx.player() instanceof ServerPlayer player)) {
            return;
         }
         ItemStack quiver = ItemStack.EMPTY;
         int slot = -1;
         for (QuiverHelper.IQuiverInfo info : QuiverHelper.info) {
            if (info.isWeapon(player.getMainHandItem())) {
               for (int i = 0; i < 9; i++) {
                  ItemStack stack = player.getInventory().getItem(i);
                  if (!stack.isEmpty() && info.isQuiver(stack)) {
                     quiver = stack;
                     slot = i;
                     break;
                  }
               }
               break;
            }
         }
         if (quiver.isEmpty()) {
            for (int i = 0; i < 9; i++) {
               ItemStack stack = player.getInventory().getItem(i);
               if (!stack.isEmpty() && stack.getItem() instanceof ItemQuiverBase) {
                  quiver = stack;
                  slot = i;
                  break;
               }
            }
         }
         if (!quiver.isEmpty()) {
            ItemQuiverBase.openGui(player, quiver, ItemQuiverBase.SlotType.HOTBAR, slot);
         } else {
            player.displayClientMessage(Component.translatable("message.spartanweaponry:quiver_not_found").withStyle(ChatFormatting.RED, ChatFormatting.BOLD), true);
         }
      });
   }
}
