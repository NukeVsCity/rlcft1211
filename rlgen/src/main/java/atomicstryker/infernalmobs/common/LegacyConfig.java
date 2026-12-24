package atomicstryker.infernalmobs.common;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Minimal reader for a 1.12 Forge {@code Configuration} file (categories with {@code B:/I:/D:/S:} entries). RLCraft 2.9.3's
 * infernalmobs.cfg ships as a jar resource; keys that are not in it fall back to the default, like Configuration.get did
 * (1.12 then also wrote the default into the file, which only matters for the next start).
 */
public class LegacyConfig {
   private final Map<String, String> values = new HashMap<>();

   public LegacyConfig(String resource) {
      try (InputStream in = LegacyConfig.class.getResourceAsStream(resource)) {
         if (in == null) {
            InfernalMobsCore.LOGGER.error("Missing config resource {}", resource);
            return;
         }
         BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
         String category = null;
         String line;
         while ((line = r.readLine()) != null) {
            String t = line.trim();
            if (t.isEmpty() || t.startsWith("#")) {
               continue;
            }
            if (t.endsWith("{")) {
               category = t.substring(0, t.length() - 1).trim().replace("\"", "");
            } else if (t.equals("}")) {
               category = null;
            } else if (category != null && t.length() > 2 && t.charAt(1) == ':') {
               int eq = t.indexOf('=');
               if (eq > 0) {
                  String key = t.substring(2, eq).trim();
                  if (key.startsWith("\"") && key.endsWith("\"")) {
                     key = key.substring(1, key.length() - 1);
                  }
                  this.values.put(category + "." + key, t.substring(eq + 1));
               }
            }
         }
      } catch (Exception e) {
         InfernalMobsCore.LOGGER.error("Could not read {}", resource, e);
      }
   }

   public String getString(String category, String key, String def) {
      return this.values.getOrDefault(category + "." + key, def);
   }

   public boolean getBoolean(String category, String key, boolean def) {
      String v = this.values.get(category + "." + key);
      return v == null ? def : Boolean.parseBoolean(v.trim());
   }

   public double getDouble(String category, String key, double def) {
      String v = this.values.get(category + "." + key);
      try {
         return v == null ? def : Double.parseDouble(v.trim());
      } catch (NumberFormatException e) {
         return def;
      }
   }

   public boolean has(String category, String key) {
      return this.values.containsKey(category + "." + key);
   }
}
