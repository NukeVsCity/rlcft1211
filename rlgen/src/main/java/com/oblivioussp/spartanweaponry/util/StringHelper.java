package com.oblivioussp.spartanweaponry.util;

import java.util.IllegalFormatException;
import net.minecraft.locale.Language;

/**
 * 1.12 StringHelper: keys "type.modid:name" translated and formatted with String.format like 1.12 I18n.translateToLocalFormatted (a
 * template that does not fit its arguments gives "Format error: <template>", as 1.12 LanguageMap did). Strings keep the 1.12 section
 * sign formatting codes; tooltips add them as literal components.
 */
public final class StringHelper {
   private StringHelper() {
   }

   public static String getItemUnlocalizedName(String name) {
      return getItemUnlocalizedName(name, "spartanweaponry");
   }

   public static String getItemUnlocalizedName(String name, String modId) {
      return String.format("item.%s:%s", modId.toLowerCase(), name);
   }

   public static boolean hasKey(String key) {
      return Language.getInstance().has(key);
   }

   public static String translateToLocal(String key) {
      return Language.getInstance().getOrDefault(key);
   }

   public static String translateToLocalFormatted(String key, Object... args) {
      String s = Language.getInstance().getOrDefault(key);
      try {
         return String.format(s, args);
      } catch (IllegalFormatException e) {
         return "Format error: " + s;
      }
   }

   private static String fullKey(String unlocalizedStr, String type, String modIdStr) {
      String modId = modIdStr == null || modIdStr.isEmpty() ? "spartanweaponry" : modIdStr;
      return type != null && !type.isEmpty() ? String.format("%s.%s:%s", type, modId.toLowerCase(), unlocalizedStr) : modId.toLowerCase() + ":" + unlocalizedStr;
   }

   public static String translateString(String unlocalizedStr, String type) {
      return translateString(unlocalizedStr, type, "spartanweaponry");
   }

   public static String translateString(String unlocalizedStr, String type, String modId) {
      return translateToLocalFormatted(fullKey(unlocalizedStr, type, modId));
   }

   public static String translateFormattedString(String unlocalizedStr, String type, Object... parameters) {
      return translateFormattedString(unlocalizedStr, type, "spartanweaponry", parameters);
   }

   public static String translateFormattedString(String unlocalizedStr, String type, String modId, Object... parameters) {
      return translateToLocalFormatted(fullKey(unlocalizedStr, type, modId), parameters);
   }

   public static boolean hasTranslateKey(String unlocalizedStr, String type, String modId) {
      return hasKey(fullKey(unlocalizedStr, type, modId));
   }
}
