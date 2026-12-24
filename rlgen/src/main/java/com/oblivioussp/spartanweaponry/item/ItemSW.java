package com.oblivioussp.spartanweaponry.item;

import com.oblivioussp.spartanweaponry.util.StringHelper;
import net.minecraft.world.item.Item;

/** 1.12 ItemSW: translation key item.spartanweaponry:<name>.name */
public class ItemSW extends Item {
   protected final String regName;

   public ItemSW(String unlocName, Item.Properties props) {
      super(props);
      this.regName = unlocName;
   }

   public ItemSW(String unlocName) {
      this(unlocName, new Item.Properties());
   }

   @Override
   public String getDescriptionId() {
      return StringHelper.getItemUnlocalizedName(this.regName) + ".name";
   }
}
