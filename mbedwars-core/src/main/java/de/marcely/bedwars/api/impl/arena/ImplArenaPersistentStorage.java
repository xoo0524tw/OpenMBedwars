package de.marcely.bedwars.api.impl.arena;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.ArenaPersistentStorage;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import de.marcely.bedwars.util.Util;

public final class ImplArenaPersistentStorage implements ArenaPersistentStorage {
   private final Arena Fd;
   private final Map<String, ImplArenaPersistentStorage.StorageEntry> Fe = new ConcurrentHashMap<>();

   public ImplArenaPersistentStorage(Arena var1) {
      this.Fd = var1;
   }

   public RemoteArena getArena() {
      return this.Fd.asRemote();
   }

   public Set<String> getKeys() {
      return this.Fe.keySet();
   }

   @Nullable
   public Optional<String> get(String var1) {
      Validate.notNull(var1, "key");
      ImplArenaPersistentStorage.StorageEntry var2 = this.Fe.get(var1);
      return var2 != null ? Optional.ofNullable(var2.value) : Optional.empty();
   }

   public void set(String var1, String var2) {
      Validate.notNull(var1, "key");
      Validate.notNull(var2, "value");
      Validate.isTrue(var1.length() <= 255, "key is larger than 255");
      Validate.isTrue(var2.length() <= 65534, "key is larger than 65534");
      Validate.isTrue(var1.matches("^([a-zA-Z0-9\\?\\!\\_\\-\\'\\#\\:\\@])*$"), "key contains illegal characters");
      this.Fe.compute(var1, (var1x, var2x) -> {
         if (var2x == null) {
            var2x = new ImplArenaPersistentStorage.StorageEntry();
         }

         var2x.value = var2;
         return (ImplArenaPersistentStorage.StorageEntry)var2x;
      });
   }

   public boolean remove(String var1) {
      Validate.notNull(var1, "key");
      return this.Fe.remove(var1) != null;
   }

   public void saveAsync() {
      this.Fd.saveAsync();
   }

   public void setSynchronizedFlag(String var1, boolean var2) {
      Validate.notNull(var1, "key");
      this.Fe.compute(var1, (var1x, var2x) -> {
         if (var2x == null) {
            if (var2) {
               return null;
            }

            var2x = new ImplArenaPersistentStorage.StorageEntry();
         }

         var2x.Ff = var2;
         return (ImplArenaPersistentStorage.StorageEntry)var2x;
      });
   }

   public boolean getSynchronizedFlag(String var1) {
      Validate.notNull(var1, "key");
      ImplArenaPersistentStorage.StorageEntry var2 = this.Fe.get(var1);
      return var2 != null ? var2.Ff : true;
   }

   public void serialize(Writer var1) {
      JsonObject var2 = new JsonObject();

      for (Entry var4 : this.Fe.entrySet()) {
         ImplArenaPersistentStorage.StorageEntry var5 = (ImplArenaPersistentStorage.StorageEntry)var4.getValue();
         if (var5.value != null) {
            String var6 = (String)var4.getKey();
            String var7 = Base64.getEncoder().encodeToString(var5.value.getBytes(StandardCharsets.UTF_8));
            JsonObject var8 = new JsonObject();
            var8.addProperty("value", var7);
            if (!var5.Ff) {
               var8.addProperty("synchronize", false);
            }

            var2.add(var6, var8);
         }
      }

      if (!var2.isEmpty()) {
         Util.GSON.toJson(var2, var1);
      }
   }

   public void deserialize(Reader var1) {
      Validate.notNull(var1, "reader");
      JsonObject var2 = (JsonObject)Util.GSON.fromJson(var1, JsonObject.class);
      this.Fe.clear();

      for (String var4 : var2.keySet()) {
         JsonObject var5 = var2.getAsJsonObject(var4);
         if (var5 != null) {
            ImplArenaPersistentStorage.StorageEntry var6 = new ImplArenaPersistentStorage.StorageEntry();
            var6.value = new String(Base64.getDecoder().decode(var5.get("value").getAsString()), StandardCharsets.UTF_8);
            var6.Ff = var5.has("synchronize") ? var5.get("synchronize").getAsBoolean() : false;
            this.Fe.put(var4, var6);
         }
      }
   }

   public static final class StorageEntry {
      private String value;
      private boolean Ff = true;

      private StorageEntry() {
      }
   }
}
