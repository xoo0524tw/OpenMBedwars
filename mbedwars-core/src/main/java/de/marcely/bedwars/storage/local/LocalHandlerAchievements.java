package de.marcely.bedwars.storage.local;

import de.marcely.bedwars.achievements.UserAchievements;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import de.marcely.bedwars.libraries.com.google.gson.JsonSyntaxException;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import de.marcely.bedwars.arena.stats.PlayerAchievements;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.storage.AbstractStorageHandler;
import de.marcely.bedwars.storage.player.PlayerDataCallback;
import de.marcely.bedwars.util.io.IOUtil;
import de.marcely.bedwars.util.Util;

public final class LocalHandlerAchievements extends AbstractLocalHandler implements AbstractStorageHandler.AchievementsHandler {
   public LocalHandlerAchievements(LocalStorage var1) {
      super(var1);
   }

   @Override
   public void loadAchievements(UUID var1, PlayerDataCallback<PlayerAchievements> var2) {
      this.executeAsync(() -> {
         File var3 = getAchievementsFile(var1, false);
         if (!var3.exists()) {
            this.loadLegacyAchievements(var1, var2);
         } else {
            AtomicReference var4 = new AtomicReference();

            try {
               Service.parallelFileIO.read(var3, var1xx -> var4.set((JsonObject)Util.GSON.fromJson(var1xx, JsonObject.class)));
            } catch (JsonSyntaxException var16) {
               this.loadLegacyAchievements(var1, var2);
               return;
            } catch (Exception var17) {
               var17.printStackTrace();
               var2.onDataLoad(null, true);
               return;
            }

            if (var4.get() == null) {
               var2.onDataLoad(null, true);
            } else {
               PlayerAchievements var5 = null;
               boolean var6 = false;

               try {
                  var5 = Service.playerAchievementsStorage.newAchievements(UUID.fromString(((JsonObject)var4.get()).get("player-uuid").getAsString()), false);
                  JsonObject var7 = ((JsonObject)var4.get()).getAsJsonObject("earned");

                  for (String var9 : var7.keySet()) {
                     JsonObject var10 = var7.getAsJsonObject(var9);
                     var5.earnById(var9, true, true);
                     var5.setEarnDateById(var9, this.parseDateTime(var10.get("date").getAsString()));
                  }

                  var5.setDirty(false);
                  if (!var5.getPlayerUUID().equals(var1)) {
                     throw new IOException("UUID mismatch: Received an other UUID than expected");
                  }
               } catch (Exception var18) {
                  var18.printStackTrace();
                  var6 = true;
               } finally {
                  var2.onDataLoad(var5, var6);
               }
            }
         }
      });
   }

   private void loadLegacyAchievements(UUID var1, PlayerDataCallback<PlayerAchievements> var2) {
      File var3 = getLegacyAchievementsFile(var1);
      if (!var3.exists()) {
         var2.onDataLoad(null, false);
      } else {
         FileInputStream var4 = null;
         PlayerAchievements var5 = null;
         boolean var6 = false;

         try {
            var4 = new FileInputStream(var3);
            ObjectInputStream var7 = new ObjectInputStream(var4);
            UserAchievements var8 = (UserAchievements)var7.readObject();
            var8.uuid = var1;
            var7.close();
            var3.delete();
            var5 = Service.playerAchievementsStorage.newAchievements(var8.uuid, false);
            var8.migrateTo(var5);
            this.saveAchievements(var5, null);
            Console.info("Converted achievements by " + var1 + " to the new format");
         } catch (Exception var12) {
            var12.printStackTrace();
            var6 = true;
         } finally {
            IOUtil.closeQuietly(var4);
            var2.onDataLoad(var5, var6);
         }
      }
   }

   @Override
   public void saveAchievements(PlayerAchievements var1, @Nullable Runnable var2) {
      this.executeAsync(() -> {
         try {
            this.writeAchievements(var1);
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
   public void saveAllAchievements(Collection<PlayerAchievements> var1, @Nullable Runnable var2) {
      if (var1.isEmpty()) {
         if (var2 != null) {
            var2.run();
         }
      } else {
         this.executeAsync(() -> {
            try {
               for (PlayerAchievements var4 : var1) {
                  try {
                     this.writeAchievements(var4);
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

   public void writeAchievements(PlayerAchievements var1) {
      Service.parallelFileIO.writeAtomic(getAchievementsFile(var1.getPlayerUUID(), true), var1x -> {
         JsonObject var2 = new JsonObject();
         var2.addProperty("player-uuid", var1.getPlayerUUID().toString());
         JsonObject var3 = new JsonObject();

         for (String var5 : var1.getEarnedIds()) {
            JsonObject var6 = new JsonObject();
            var6.addProperty("date", DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(var1.getEarnDateById(var5)));
            var3.add(var5, var6);
         }

         var2.add("earned", var3);
         Util.GSON.toJson(var2, var1x);
      });
   }
}
