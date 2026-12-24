package com.oblivioussp.spartanweaponry.api.weaponproperty;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import com.oblivioussp.spartanweaponry.util.StringHelper;
import net.minecraft.world.item.ItemStack;

/** 1.12 WeaponProperty: type, level, magnitude; tooltip "- <name> [level]" and, with SHIFT, the description. */
public class WeaponProperty {
   protected String type;
   protected String modId;
   protected int level;
   protected float magnitude;

   public WeaponProperty(String propType, String propModId, int propLevel, float propMagnitude) {
      this.type = propType;
      this.modId = propModId;
      this.level = propLevel;
      this.magnitude = propMagnitude;
   }

   public WeaponProperty(String propType, String propModId, int propLevel) {
      this(propType, propModId, propLevel, 0.0F);
   }

   public WeaponProperty(String propType, String propModId, float propMagnitude) {
      this(propType, propModId, 0, propMagnitude);
   }

   public WeaponProperty(String propType, String propModId) {
      this(propType, propModId, 0);
   }

   @Override
   public String toString() {
      return String.format("WeaponProperty{Type: %s:%s - Level: %d - Magnitude: %f}", this.modId, this.type, this.level, this.magnitude);
   }

   public String getType() {
      return this.type;
   }

   public String getModId() {
      return this.modId;
   }

   public float getMagnitude() {
      return this.magnitude;
   }

   public void setMagnitude(float value) {
      this.magnitude = value;
   }

   public IPropertyCallback getCallback() {
      return null;
   }

   public PropertyQuality getQuality() {
      return PropertyQuality.POSITIVE;
   }

   public int getLevel() {
      return this.level;
   }

   protected static void add(List<Component> tooltip, String line) {
      tooltip.add(Component.literal(line));
   }

   public final void addTooltip(ItemStack stack, List<Component> tooltip, boolean isShiftPressed) {
      this.addTooltipTitle(stack, tooltip);
      if (StringHelper.hasTranslateKey(this.type + ".desc", "tooltip", this.modId) && isShiftPressed) {
         this.addTooltipDescription(stack, tooltip);
      }
   }

   protected void addTooltipTitle(ItemStack stack, List<Component> tooltip) {
      if (this.level == 0) {
         add(tooltip, this.getQuality().getFormatting() + "- " + StringHelper.translateString(this.type, "tooltip", this.modId));
      } else {
         add(tooltip, this.getQuality().getFormatting() + "- "
            + StringHelper.translateFormattedString(this.type, "tooltip", this.modId, StringHelper.translateToLocal("enchantment.level." + this.level)));
      }
   }

   protected void addTooltipDescription(ItemStack stack, List<Component> tooltip) {
      add(tooltip, ChatFormatting.GRAY + "" + ChatFormatting.ITALIC + "  " + StringHelper.translateString(this.type + ".desc", "tooltip", this.modId));
   }

   public enum PropertyQuality {
      POSITIVE(ChatFormatting.GREEN),
      NEUTRAL(ChatFormatting.YELLOW),
      NEGATIVE(ChatFormatting.RED);

      private final ChatFormatting formatting;

      PropertyQuality(ChatFormatting formatting) {
         this.formatting = formatting;
      }

      public ChatFormatting getFormatting() {
         return this.formatting;
      }
   }
}
