package de.marcely.bedwars.storage.local;

import de.marcely.bedwars.api.player.AttributeChangeCause;
import de.marcely.bedwars.libraries.com.google.gson.JsonElement;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicReference;
import de.marcely.bedwars.arena.stats.PlayerProperties;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.storage.AbstractStorageHandler;
import de.marcely.bedwars.storage.player.PlayerDataCallback;
import de.marcely.bedwars.util.Util;

public final class LocalHandlerProperties extends AbstractLocalHandler implements AbstractStorageHandler.PropertiesHandler {
   public LocalHandlerProperties(LocalStorage var1) {
      super(var1);
   }

   @Override
   public void loadProperties(UUID var1, PlayerDataCallback<PlayerProperties> var2) {
      this.executeAsync(() -> {
         File var3 = getPropertiesFile(var1, false);
         if (!var3.exists()) {
            var2.onDataLoad(null, false);
         } else {
            PlayerProperties var4 = null;
            boolean var5 = false;

            try {
               var4 = this.readProperties(var3, var1);
            } catch (Exception var10) {
               var10.printStackTrace();
               var5 = true;
            } finally {
               var2.onDataLoad(var4, var5);
            }
         }
      });
   }

   public PlayerProperties readProperties(File var1, UUID var2) { try {
      PlayerProperties var3 = Service.playerPropertiesStorage.newProperties(var2, false);
      AtomicReference var4 = new AtomicReference();
      Service.parallelFileIO.read(var1, var1x -> var4.set((JsonObject)Util.GSON.fromJson(var1x, JsonObject.class)));
      if (var4.get() == null) {
         return var3;
      }

      JsonObject var5 = ((JsonObject)var4.get()).getAsJsonObject("entries");
      if (var5 == null) {
         return var3;
      }

      for (Entry var7 : var5.entrySet()) {
         var3.set((String)var7.getKey(), ((JsonElement)var7.getValue()).getAsString(), AttributeChangeCause.INITIALIZATION);
      }

      if (!var2.equals(UUID.fromString(((JsonObject)var4.get()).get("player-uuid").getAsString()))) {
         throw new IOException("UUID mismatch: Received an other UUID than expected");
      } else {
         return var3;
      }
    } catch (Throwable _st) { throw LocalHandlerProperties._sneakyThrow(_st); } }

   @Override
   public void saveProperties(PlayerProperties var1, @Nullable Runnable var2) {
      this.executeAsync(() -> {
         try {
            this.writeProperties(var1);
            this.connector.Zt.indexProperties(var1);
         } catch (Exception var7) {
            var7.printStackTrace();
         } finally {
            if (var2 != null) {
               var2.run();
            }
         }
      });
   }

   @Override
   public void saveAllProperties(Collection<PlayerProperties> var1, @Nullable Runnable var2) {
      if (var1.isEmpty()) {
         if (var2 != null) {
            var2.run();
         }
      } else {
         this.executeAsync(() -> {
            try {
               for (PlayerProperties var4 : var1) {
                  try {
                     this.writeProperties(var4);
                  } catch (Exception var9) {
                     var9.printStackTrace();
                  }
               }
            } finally {
               if (var2 != null) {
                  var2.run();
               }
            }
         });
      }
   }

   public void writeProperties(PlayerProperties var1) {
      Service.parallelFileIO.writeAtomic(getPropertiesFile(var1.getPlayerUUID(), true), var1x -> {
         JsonObject var2 = new JsonObject();
         var2.addProperty("player-uuid", var1.getPlayerUUID().toString());
         JsonObject var3 = new JsonObject();

         for (String var5 : var1.getStoredKeys()) {
            var3.addProperty(var5, (String)var1.get(var5).get());
         }

         var2.add("entries", var3);
         Util.GSON.toJson(var2, var1x);
      });
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
