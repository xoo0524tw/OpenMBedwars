package de.marcely.bedwars.api.impl;

import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import de.marcely.bedwars.tools.PersistentStorage;
import de.marcely.bedwars.tools.Validate;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import de.marcely.bedwars.util.Util;

public final class ImplPersistentStorage implements PersistentStorage {
   private final Map<String, String> entries = new ConcurrentHashMap<>();
   private final Runnable saveCallback;

   public ImplPersistentStorage(Runnable var1) {
      this.saveCallback = var1;
   }

   public Set<String> getKeys() {
      return this.entries.keySet();
   }

   public boolean remove(String var1) {
      return this.entries.remove(var1) != null;
   }

   public void saveAsync() {
      this.saveCallback.run();
   }

   public Optional<String> get(String var1) {
      return Optional.ofNullable(this.entries.get(var1));
   }

   public void set(String var1, String var2) {
      Validate.notNull(var1, "key");
      Validate.notNull(var2, "value");
      Validate.isTrue(var1.length() <= 255, "key is larger than 255");
      Validate.isTrue(var2.length() <= 65534, "key is larger than 65534");
      Validate.isTrue(var1.matches("^([a-zA-Z0-9\\?\\!\\_\\-\\'\\#\\:\\@])*$"), "key contains illegal characters");
      this.entries.put(var1, var2);
   }

   public void serialize(Writer var1) {
      JsonObject var2 = new JsonObject();

      for (Entry var4 : this.entries.entrySet()) {
         String var5 = (String)var4.getKey();
         String var6 = Base64.getEncoder().encodeToString(((String)var4.getValue()).getBytes(StandardCharsets.UTF_8));
         JsonObject var7 = new JsonObject();
         var7.addProperty("value", var6);
         var2.add(var5, var7);
      }

      Util.GSON.toJson(var2, var1);
   }

   public void writeToJson(JsonObject var1, String var2) {
      if (!this.entries.isEmpty()) {
         try {
            StringWriter var3 = new StringWriter();
            this.serialize(var3);
            var1.addProperty(var2, var3.toString());
         } catch (Throwable var4) {
            var4.printStackTrace();
         }
      }
   }

   public void deserialize(Reader var1) {
      JsonObject var2 = (JsonObject)Util.GSON.fromJson(var1, JsonObject.class);
      this.entries.clear();

      for (String var4 : var2.keySet()) {
         JsonObject var5 = var2.getAsJsonObject(var4);
         if (var5 != null) {
            String var6 = new String(Base64.getDecoder().decode(var5.get("value").getAsString()), StandardCharsets.UTF_8);
            this.entries.put(var4, var6);
         }
      }
   }

   public void readFromJson(JsonObject var1, String var2) {
      if (var1.has(var2)) {
         try {
            this.deserialize(new StringReader(var1.get(var2).getAsString()));
         } catch (Throwable var4) {
            var4.printStackTrace();
         }
      }
   }
}
