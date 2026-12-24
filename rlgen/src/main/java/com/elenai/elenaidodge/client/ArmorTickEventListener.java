package com.elenai.elenaidodge.client;

import com.elenai.elenaidodge.network.Messages;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 1.12 ArmorTickEventListener: the client works out its armour weight (override list, else damageReduceAmount / 2 * 1.8 with integer
 * division) whenever an armour stack changes and sends it to the server. Weights are off in RLCraft, so the value is never used.
 */
public class ArmorTickEventListener {
   public static double weight = 0.0;
   public static List<ItemStack> previousArmor = new ArrayList<>();
   public static List<ItemStack> currentArmor = new ArrayList<>();
   private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

   /** 1.12 Item.getByNameOrId: null for unknown ids (1.21 get() would return air) */
   private static Item byName(String id) {
      ResourceLocation rl = ResourceLocation.tryParse(id);
      if (rl == null) {
         return null;
      }
      Optional<Item> o = BuiltInRegistries.ITEM.getOptional(rl);
      return o.orElse(null);
   }

   @SubscribeEvent
   public void onArmorUpdate(ClientTickEvent.Post event) {
      Player player = Minecraft.getInstance().player;
      if (ClientStorage.weightValues == null || player == null) {
         return;
      }
      currentArmor.clear();
      for (EquipmentSlot s : SLOTS) {
         currentArmor.add(player.getItemBySlot(s));
      }
      boolean same = currentArmor.size() == previousArmor.size();
      for (int i = 0; same && i < currentArmor.size(); i++) {
         same = currentArmor.get(i) == previousArmor.get(i);
      }
      if (same) {
         return;
      }
      weight = 0.0;
      boolean[] found = new boolean[4];
      for (String w : ClientStorage.weightValues.split(",")) {
         String[] itemValue = w.split("=");
         if (itemValue.length < 2) {
            continue;
         }
         Item item = byName(itemValue[0]);
         for (int i = 0; i < 4; i++) {
            if (player.getItemBySlot(SLOTS[i]).getItem() == item) {
               weight += Double.valueOf(itemValue[1]);
               found[i] = true;
            }
         }
      }
      for (int i = 0; i < 4; i++) {
         if (!found[i] && player.getItemBySlot(SLOTS[i]).getItem() instanceof ArmorItem armor) {
            weight += (double)(armor.getDefense() / 2) * 1.8;
         }
      }
      ClientStorage.weight = weight;
      PacketDistributor.sendToServer(new Messages.SWeight(weight));
      previousArmor.clear();
      previousArmor.addAll(currentArmor);
   }
}
