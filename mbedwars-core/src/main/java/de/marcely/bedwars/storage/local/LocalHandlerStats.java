package de.marcely.bedwars.storage.local;

import de.marcely.bedwars.api.player.AttributeChangeCause;
import de.marcely.bedwars.api.player.DefaultPlayerStatSet;
import de.marcely.bedwars.api.player.PlayerStatSet;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Either;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Collection;
import java.util.UUID;
import java.util.AbstractMap.SimpleEntry;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamReader;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import de.marcely.bedwars.arena.stats.PlayerProperties;
import de.marcely.bedwars.arena.stats.PlayerStats;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.storage.AbstractStorageHandler;
import de.marcely.bedwars.storage.player.PlayerDataCallback;
import de.marcely.bedwars.util.Util;

public final class LocalHandlerStats extends AbstractLocalHandler implements AbstractStorageHandler.StatsHandler {
   public LocalHandlerStats(LocalStorage var1) {
      super(var1);
   }

   @Override
   public void loadStats(Either<UUID, String> var1, PlayerDataCallback<PlayerStats> var2) {
      this.executeAsync(() -> {
         PlayerStats var3 = null;
         boolean var4 = false;

         try {
            try {
               UUID var5 = var1.hasLeft() ? (UUID)var1.left() : null;
               if (var5 == null) {
                  var5 = this.connector.Zt.findUuidByUsername((String)var1.right());
                  if (var5 == null) {
                     OfflinePlayer var6 = Bukkit.getOfflinePlayer((String)var1.right());
                     if (!var6.hasPlayedBefore()) {
                        return;
                     }

                     var5 = var6.getUniqueId();
                  }
               }

               File var12 = getStatsFile(var5, false);
               if (!var12.exists()) {
                  var3 = Service.playerStatsStorage.newStats(var5, false);
               } else {
                  var3 = this.readStats(var12, var5);
               }

               var3.set("bedwars:cache_rank", this.connector.Zt.fetchRank(var5, ConfigValue.ranking_sortation.getId()), AttributeChangeCause.INITIALIZATION);
               var3.setDirty(false);
            } catch (Exception var10) {
               var10.printStackTrace();
               var4 = true;
            }
         } finally {
            var2.onDataLoad(var3, var4);
         }
      });
   }

   public PlayerStats readStats(File var1, UUID var2) { try {
      PlayerStats var3 = Service.playerStatsStorage.newStats(var2, false);
      AtomicReference var4 = new AtomicReference();
      Service.parallelFileIO.read(var1, var1x -> var4.set((JsonObject)Util.GSON.fromJson(var1x, JsonObject.class)));
      if (var4.get() == null) {
         return var3;
      }

      JsonObject var5 = ((JsonObject)var4.get()).getAsJsonObject("entries");
      if (var5 == null) {
         return var3;
      }

      for (String var7 : var5.keySet()) {
         JsonObject var8 = var5.getAsJsonObject(var7);
         var3.set(var7, var8.get("value").getAsNumber(), AttributeChangeCause.INITIALIZATION);
      }

      if (!var3.getPlayerUUID().equals(var2)) {
         throw new IOException("UUID mismatch: Received another UUID than expected");
      } else {
         return var3;
      }
    } catch (Throwable _st) { throw LocalHandlerStats._sneakyThrow(_st); } }

   @Deprecated
   public Entry<PlayerStats, PlayerProperties> readLegacyXmlStats(File var1, UUID var2) { try {
      PlayerStats var3 = Service.playerStatsStorage.newStats(var2, false);
      PlayerProperties var4 = Service.playerPropertiesStorage.newProperties(var2, false);
      FileReader var5 = new FileReader(var1);

      try {
         XMLInputFactory var6 = XMLInputFactory.newInstance();
         XMLStreamReader var7 = var6.createXMLStreamReader(var5);

         while (var7.hasNext()) {
            int var8 = var7.next();
            if (var8 == 1) {
               if (var7.getLocalName().equals("stats")) {
                  for (int var9 = 0; var9 < var7.getAttributeCount(); var9++) {
                     String var10 = var7.getAttributeLocalName(var9);
                     String var11 = var7.getAttributeValue(var9);
                     if (var10.equals("wins")) {
                        var3.set("bedwars:wins", Integer.valueOf(var11), AttributeChangeCause.INITIALIZATION);
                     } else if (var10.equals("loses")) {
                        var3.set("bedwars:loses", Integer.valueOf(var11), AttributeChangeCause.INITIALIZATION);
                     } else if (var10.equals("kills")) {
                        var3.set("bedwars:kills", Integer.valueOf(var11), AttributeChangeCause.INITIALIZATION);
                     } else if (var10.equals("deaths")) {
                        var3.set("bedwars:deaths", Integer.valueOf(var11), AttributeChangeCause.INITIALIZATION);
                     } else if (var10.equals("bedsDestroyed")) {
                        var3.set("bedwars:beds_destroyed", Integer.valueOf(var11), AttributeChangeCause.INITIALIZATION);
                     } else if (var10.equals("roundsPlayed")) {
                        var3.set("bedwars:rounds_played", Integer.valueOf(var11), AttributeChangeCause.INITIALIZATION);
                     } else if (var10.equals("playTime")) {
                        var3.set("bedwars:play_time", Long.valueOf(var11), AttributeChangeCause.INITIALIZATION);
                     }
                  }
               } else if (var7.getLocalName().equals("user_name")) {
                  var4.set("bedwars:username", var7.getElementText(), AttributeChangeCause.INITIALIZATION);
               }
            }
         }
      } catch (Throwable var13) {
         try {
            var5.close();
         } catch (Throwable var12) {
            var13.addSuppressed(var12);
         }

         throw var13;
      }

      var5.close();
      return new SimpleEntry<>(var3, var4);
    } catch (Throwable _st) { throw LocalHandlerStats._sneakyThrow(_st); } }

   @Override
   public void saveStats(PlayerStats var1, @Nullable Runnable var2) {
      this.executeAsync(() -> {
         try {
            this.writeStats(var1);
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
   public void saveAllStats(Collection<PlayerStats> var1, @Nullable Runnable var2) {
      if (var1.isEmpty()) {
         if (var2 != null) {
            var2.run();
         }
      } else {
         this.executeAsync(() -> {
            try {
               for (PlayerStats var4 : var1) {
                  try {
                     this.writeStats(var4);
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

   public void writeStats(PlayerStats var1) {
      Service.parallelFileIO.writeAtomic(getStatsFile(var1.getPlayerUUID(), true), var1x -> {
         JsonObject var2 = new JsonObject();
         var2.addProperty("player-uuid", var1.getPlayerUUID().toString());
         JsonObject var3 = new JsonObject();

         for (Entry var5 : var1.entrySet()) {
            if (!de.marcely.bedwars.arena.stats.PlayerStats.PlayerStatsService.PROTECTED_KEYS.contains(var5.getKey())) {
               String var6 = (String)var5.getKey();
               Number var7 = (Number)var5.getValue();
               JsonObject var8 = new JsonObject();
               var8.addProperty("value", var7);
               var3.add(var6, var8);
            }
         }

         var2.add("entries", var3);
         Util.GSON.toJson(var2, var1x);
      });
      this.connector.Zt.indexStats(var1);
   }

   @Override
   public void fetchLeaderboard(PlayerStatSet var1, int var2, int var3, Consumer<Entry<PlayerStats, PlayerProperties>[]> var4) {
      this.executeAsync(() -> {
         if (var3 == 0) {
            var4.accept(new Entry[0]);
         } else {
            Entry[] var5 = new Entry[var3];

            try {
               UUID[] var6 = this.connector.Zt.fetchLeaderboard(var1.getId(), var2, var3);

               for (int var7 = 0; var7 < var6.length; var7++) {
                  UUID var8 = var6[var7];
                  if (var8 == null) {
                     break;
                  }

                  try {
                     File var9 = getStatsFile(var8, false);
                     File var10 = getPropertiesFile(var8, false);
                     if (var9.exists() && var10.exists()) {
                        PlayerStats var11 = this.readStats(var9, var8);
                        PlayerProperties var12 = this.connector.getLocalPropertiesHandler().readProperties(var10, var8);
                        DefaultPlayerStatSet.RANK.setValue(var11, var7 + var2 + 1);
                        var11.setDirty(false);
                        var5[var7] = new SimpleEntry<>(var11, var12);
                     }
                  } catch (Exception var17) {
                     var17.printStackTrace();
                  }
               }
            } catch (Exception var18) {
               var18.printStackTrace();
            } finally {
               var4.accept(var5);
            }
         }
      });
   }

   @Override
   public void fetchLeaderboardPosition(UUID var1, PlayerStatSet var2, Consumer<Integer> var3) {
      this.executeAsync(() -> {
         int var4 = -1;

         try {
            var4 = this.connector.Zt.fetchRank(var1, var2.getId());
         } catch (Exception var9) {
            var9.printStackTrace();
         } finally {
            var3.accept(var4);
         }
      });
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
