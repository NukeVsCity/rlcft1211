package com.oblivioussp.spartanshields.util;

/** 1.12 StringHelper of Spartan Shields (keys type.spartanshields:name, formatted like 1.12 I18n). */
public final class StringHelper {
   private StringHelper() {
   }

   public static String translateString(String unlocalizedStr, String type) {
      return com.oblivioussp.spartanweaponry.util.StringHelper.translateString(unlocalizedStr, type, "spartanshields");
   }

   public static String translateFormattedString(String unlocalizedStr, String type, Object... parameters) {
      return com.oblivioussp.spartanweaponry.util.StringHelper.translateFormattedString(unlocalizedStr, type, "spartanshields", parameters);
   }
}
