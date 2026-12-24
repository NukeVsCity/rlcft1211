package net.silentchaos512.scalinghealth.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.world.entity.Entity;

/** 1.12 EntityMatchList. Quirk kept: the first wildcard entry decides the result alone. */
public class EntityMatchList {
   private static final Pattern WILDCARD_PATTERN = Pattern.compile("\\*");
   private final List<String> list = new ArrayList<>();
   private boolean whitelist = false;

   public static EntityMatchList of(String... entries) {
      EntityMatchList l = new EntityMatchList();
      Collections.addAll(l.list, entries);
      return l;
   }

   public void add(String str) {
      this.list.add(str);
   }

   public void clear() {
      this.list.clear();
   }

   public boolean matches(Entity entity) {
      boolean contains = this.contains(entity);
      return this.whitelist == contains;
   }

   public boolean contains(Entity entity) {
      String id = Compat112.id(entity);
      if (id == null) {
         return false;
      }
      String idOld = Compat112.idOld(entity);
      for (String entry : this.list) {
         if (entry.endsWith("*")) {
            String regex = WILDCARD_PATTERN.matcher(entry).replaceAll(Matcher.quoteReplacement(".*"));
            return id.matches("(?i)" + regex);
         }
         if (entry.equalsIgnoreCase(id) || entry.equalsIgnoreCase(idOld) || entry.equalsIgnoreCase("minecraft:" + id)) {
            return true;
         }
      }
      return false;
   }
}
