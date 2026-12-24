package com.oblivioussp.spartanweaponry.util;

import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * 1.12 NBTHelper and the item stack tag compound: the 1.12 keys (AmmoUsed, UUID, Original, isLoaded, ammoStack, ammoCollect, ...) live
 * in the minecraft:custom_data component.
 */
public final class NBTHelper {
   private NBTHelper() {
   }

   public static boolean hasTag(ItemStack stack) {
      return stack.has(DataComponents.CUSTOM_DATA);
   }

   /** a copy of the stack tag (empty if none); write changes back with edit */
   public static CompoundTag tag(ItemStack stack) {
      CustomData d = stack.get(DataComponents.CUSTOM_DATA);
      return d == null ? new CompoundTag() : d.copyTag();
   }

   public static void edit(ItemStack stack, Consumer<CompoundTag> f) {
      CustomData.update(DataComponents.CUSTOM_DATA, stack, f);
   }

   public static boolean hasKey(ItemStack stack, String key) {
      CustomData d = stack.get(DataComponents.CUSTOM_DATA);
      return d != null && d.contains(key);
   }

   public static boolean getBoolean(ItemStack stack, String key) {
      return tag(stack).getBoolean(key);
   }

   public static void setBoolean(ItemStack stack, String key, boolean v) {
      edit(stack, t -> t.putBoolean(key, v));
   }

   public static int getInt(ItemStack stack, String key) {
      return tag(stack).getInt(key);
   }

   public static void setInt(ItemStack stack, String key, int v) {
      edit(stack, t -> t.putInt(key, v));
   }

   public static CompoundTag getTagCompound(ItemStack stack, String key) {
      CompoundTag t = tag(stack);
      return t.contains(key, 10) ? t.getCompound(key) : null;
   }

   public static void setTagCompound(ItemStack stack, String key, CompoundTag v) {
      edit(stack, t -> t.put(key, v));
   }

   public static UUID getUUID(ItemStack stack, String key) {
      CompoundTag t = tag(stack);
      return t.hasUUID(key) ? t.getUUID(key) : null;
   }
}
