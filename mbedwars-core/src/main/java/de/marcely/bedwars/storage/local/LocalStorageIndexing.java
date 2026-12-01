package de.marcely.bedwars.storage.local;

import de.marcely.bedwars.api.player.DefaultPlayerStatSet;
import de.marcely.bedwars.api.player.PlayerStatSet;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CloseableIterator;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import de.marcely.bedwars.arena.stats.PlayerProperties;
import de.marcely.bedwars.arena.stats.PlayerStats;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.storage.sql.SQLQuery;
import de.marcely.bedwars.util.FastUtil;

public final class LocalStorageIndexing {
   private static final String Zu = "player_stats_entries";
   private static final String Zv = "player_info";
   private static final String Zw = "indexed_sets";
   private final LocalStorage Zx;
   private final File Zy;
   private final Object Zz = new Object();
   private final Set<String> indexedSets = FastUtil.newObjectSet();
   private Connection connection;

   public LocalStorageIndexing(LocalStorage var1, File var2) {
      this.Zx = var1;
      this.Zy = var2;
   }

   public void open() {
      this.open(true);
   }

   public void open(boolean var1) { try {
      if (!this.isOpen()) {
         try {
            Class.forName("org.sqlite.JDBC");
            this.connection = DriverManager.getConnection("jdbc:sqlite:" + this.Zy.getAbsolutePath());
            Statement var2 = this.connection.createStatement();

            try {
               var2.executeUpdate("PRAGMA temp_store = MEMORY");
               var2.executeUpdate("PRAGMA journal_mode = MEMORY");
               var2.executeUpdate("PRAGMA synchronous = NORMAL");
               var2.executeUpdate(
                  SQLQuery.SQLITE_INDEXING_CREATE
                     .get()
                     .replace("{table_player_stats}", "player_stats_entries")
                     .replace("{table_sets}", "indexed_sets")
                     .replace("{table_player_info}", "player_info")
               );
               ResultSet var3 = var2.executeQuery("SELECT * FROM indexed_sets");

               while (var3.next()) {
                  this.indexedSets.add(var3.getString(1));
               }
            } catch (Throwable var6) {
               if (var2 != null) {
                  try {
                     var2.close();
                  } catch (Throwable var5) {
                     var6.addSuppressed(var5);
                  }
               }

               throw var6;
            }

            if (var2 != null) {
               var2.close();
            }
         } catch (Exception var7) {
            if (var1 && var7.getMessage() != null && var7.getMessage().contains("malformed")) {
               this.close();
               if (this.Zy.exists() && !this.Zy.delete()) {
                  throw new IOException(
                     this.Zy.getName()
                        + " is corrupted. We tried to regenerate it, however failed to delete the old one.Possibly invalid permissions? Is another program accessing it?"
                  );
               }

               this.open(false);
            } else {
               throw new IOException(var7);
            }
         }
      }
    } catch (Throwable _st) { throw LocalStorageIndexing._sneakyThrow(_st); } }

   public void close() {
      if (this.isOpen()) {
         synchronized (this.Zz) {
            try {
               this.connection.close();
            } catch (SQLException var4) {
               var4.printStackTrace();
            }

            this.connection = null;
         }
      }
   }

   public boolean isOpen() {
      return this.connection != null;
   }

   private void rebuildIndex(String var1) { try {
      if (this.isOpen()) {
         CloseableIterator var2 = this.Zx.getLocalGenericHandler().iteratePlayerUuids();
         boolean var3 = false;
         int var4 = 0;
         synchronized (this.Zz) {
            try {
               Statement var6 = this.connection.createStatement();

               try {
                  var6.executeUpdate("DELETE FROM indexed_sets");
               } catch (Throwable var23) {
                  if (var6 != null) {
                     try {
                        var6.close();
                     } catch (Throwable var21) {
                        var23.addSuppressed(var21);
                     }
                  }

                  throw var23;
               }

               if (var6 != null) {
                  var6.close();
               }

               while (var2.hasNext()) {
                  UUID var28 = (UUID)var2.next();
                  this.Zx.getLocalStatsHandler();
                  File var7 = LocalHandlerStats.getStatsFile(var28, false);
                  this.Zx.getLocalPropertiesHandler();
                  File var8 = LocalHandlerProperties.getPropertiesFile(var28, false);
                  if (var7.exists() || var8.exists()) {
                     if (!var3) {
                        this.Zx.getLogger().info("============= Important, do not stop your Server!");
                        this.Zx.getLogger().info(var1);
                        this.Zx.getLogger().info("This might cause a long delay until stats, shops etc. get loaded. It is recommended to wait until it has finished.");
                        var3 = true;
                     }

                     var4++;

                     try {
                        if (var7.exists()) {
                           PlayerStats var9 = this.Zx.getLocalStatsHandler().readStats(var7, var28);
                           this.indexStats(var9);
                        }

                        if (var8.exists()) {
                           PlayerProperties var34 = this.Zx.getLocalPropertiesHandler().readProperties(var8, var28);
                           this.indexProperties(var34);
                        }
                     } catch (Exception var22) {
                        var22.printStackTrace();
                     }
                  }
               }

               this.indexedSets.clear();

               for (PlayerStatSet var31 : Registry.PLAYER_STAT_SET.getValues()) {
                  if (var31 != DefaultPlayerStatSet.RANK) {
                     this.indexedSets.add(var31.getId());
                  }
               }

               try (PreparedStatement var6p = this.connection.prepareStatement("INSERT INTO indexed_sets VALUES (?)")) {
                  for (String var33 : this.indexedSets) {
                     var6p.setString(1, var33);
                     var6p.addBatch();
                  }

                  var6p.executeBatch();
               }

               if (var6 != null) {
                  var6.close();
               }
            } catch (Exception var25) {
               var25.printStackTrace();
            } finally {
               var2.close();
            }
         }

         if (var3) {
            this.Zx.getLogger().info("Indexed " + var4 + " players and " + this.indexedSets.size() + " stat sets");
         }
      }
    } catch (Throwable _st) { throw LocalStorageIndexing._sneakyThrow(_st); } }

   public void indexStats(PlayerStats var1) { try {
      if (this.isOpen()) {
         try {
            synchronized (this.Zz) {
               this.deletePlayerStats(var1.getPlayerUUID());
               PreparedStatement var3 = this.connection.prepareStatement("INSERT INTO player_stats_entries VALUES (?, ?, ?)");

               try {
                  for (PlayerStatSet var5 : Registry.PLAYER_STAT_SET.getValues()) {
                     if (var5 != DefaultPlayerStatSet.RANK) {
                        Number var6 = var5.getValue(var1);
                        if (var6.doubleValue() != 0.0) {
                           var3.setString(1, var1.getPlayerUUID().toString());
                           var3.setString(2, var5.getId());
                           var3.setDouble(3, var6.doubleValue());
                           var3.addBatch();
                        }
                     }
                  }

                  var3.executeBatch();
               } catch (Throwable var9) {
                  if (var3 != null) {
                     try {
                        var3.close();
                     } catch (Throwable var8) {
                        var9.addSuppressed(var8);
                     }
                  }

                  throw var9;
               }

               if (var3 != null) {
                  var3.close();
               }
            }
         } catch (SQLException var11) {
            throw new IOException(var11);
         }
      }
    } catch (Throwable _st) { throw LocalStorageIndexing._sneakyThrow(_st); } }

   public void indexProperties(PlayerProperties var1) { try {
      if (this.isOpen()) {
         try {
            synchronized (this.Zz) {
               Optional var3 = var1.get("bedwars:username");
               PreparedStatement var4 = this.connection.prepareStatement("REPLACE INTO player_info VALUES (?, ?)");

               try {
                  var4.setString(1, var1.getPlayerUUID().toString());
                  if (var3.isPresent()) {
                     var4.setString(2, (String)var3.get());
                  } else {
                     var4.setNull(2, 12);
                  }

                  var4.executeUpdate();
               } catch (Throwable var9) {
                  if (var4 != null) {
                     try {
                        var4.close();
                     } catch (Throwable var8) {
                        var9.addSuppressed(var8);
                     }
                  }

                  throw var9;
               }

               if (var4 != null) {
                  var4.close();
               }
            }
         } catch (SQLException var11) {
            throw new IOException(var11);
         }
      }
    } catch (Throwable _st) { throw LocalStorageIndexing._sneakyThrow(_st); } }

   public void deletePlayerStats(UUID var1) { try {
      if (this.isOpen()) {
         try {
            synchronized (this.Zz) {
               PreparedStatement var3 = this.connection.prepareStatement("DELETE FROM player_stats_entries WHERE player_uuid = ?");

               try {
                  var3.setString(1, var1.toString());
                  var3.executeUpdate();
               } catch (Throwable var8) {
                  if (var3 != null) {
                     try {
                        var3.close();
                     } catch (Throwable var7) {
                        var8.addSuppressed(var7);
                     }
                  }

                  throw var8;
               }

               if (var3 != null) {
                  var3.close();
               }
            }
         } catch (SQLException var10) {
            throw new IOException(var10);
         }
      }
    } catch (Throwable _st) { throw LocalStorageIndexing._sneakyThrow(_st); } }

   public void deletePlayerInfo(UUID var1) { try {
      if (this.isOpen()) {
         try {
            synchronized (this.Zz) {
               PreparedStatement var3 = this.connection.prepareStatement("DELETE FROM player_info WHERE player_uuid = ?");

               try {
                  var3.setString(1, var1.toString());
                  var3.executeUpdate();
               } catch (Throwable var8) {
                  if (var3 != null) {
                     try {
                        var3.close();
                     } catch (Throwable var7) {
                        var8.addSuppressed(var7);
                     }
                  }

                  throw var8;
               }

               if (var3 != null) {
                  var3.close();
               }
            }
         } catch (SQLException var10) {
            throw new IOException(var10);
         }
      }
    } catch (Throwable _st) { throw LocalStorageIndexing._sneakyThrow(_st); } }

   public void clearStatsIndex() { try {
      if (this.isOpen()) {
         synchronized (this.Zz) {
            try {
               Statement var2 = this.connection.createStatement();

               try {
                  var2.executeUpdate("DELETE FROM indexed_sets");
                  var2.executeUpdate("DELETE FROM player_stats_entries");
               } catch (Throwable var7) {
                  if (var2 != null) {
                     try {
                        var2.close();
                     } catch (Throwable var6) {
                        var7.addSuppressed(var6);
                     }
                  }

                  throw var7;
               }

               if (var2 != null) {
                  var2.close();
               }
            } catch (SQLException var8) {
               throw new IOException(var8);
            }
         }
      }
    } catch (Throwable _st) { throw LocalStorageIndexing._sneakyThrow(_st); } }

   public void deleteStatSets(Set<String> var1) { try {
      if (this.isOpen()) {
         synchronized (this.Zz) {
            try {
               Statement var3 = this.connection.createStatement();

               try {
                  for (String var5 : var1) {
                     var3.executeUpdate("DELETE FROM indexed_sets WHERE `key` = '" + var5 + "'");
                     var3.executeUpdate("DELETE FROM player_stats_entries WHERE `key` = '" + var5 + "'");
                  }
               } catch (Throwable var8) {
                  if (var3 != null) {
                     try {
                        var3.close();
                     } catch (Throwable var7) {
                        var8.addSuppressed(var7);
                     }
                  }

                  throw var8;
               }

               if (var3 != null) {
                  var3.close();
               }
            } catch (SQLException var9) {
               throw new IOException(var9);
            }
         }
      }
    } catch (Throwable _st) { throw LocalStorageIndexing._sneakyThrow(_st); } }

   public void clearPlayerInfoIndex() { try {
      if (this.isOpen()) {
         synchronized (this.Zz) {
            try {
               Statement var2 = this.connection.createStatement();

               try {
                  var2.executeUpdate("DELETE FROM player_info");
               } catch (Throwable var7) {
                  if (var2 != null) {
                     try {
                        var2.close();
                     } catch (Throwable var6) {
                        var7.addSuppressed(var6);
                     }
                  }

                  throw var7;
               }

               if (var2 != null) {
                  var2.close();
               }
            } catch (SQLException var8) {
               throw new IOException(var8);
            }
         }
      }
    } catch (Throwable _st) { throw LocalStorageIndexing._sneakyThrow(_st); } }

   public UUID[] fetchLeaderboard(String var1, int var2, int var3) { try {
      if (!this.isOpen()) {
         return new UUID[var3];
      }

      synchronized (this.Zz) {
         if (this.indexedSets.isEmpty()) {
            this.rebuildIndex("Indexing all player stats...");
         } else if (!this.indexedSets.contains(var1)) {
            this.rebuildIndex("Indexing all player stats due to missing stat set " + var1 + "...");
         }

         UUID[] var5 = new UUID[var3];

         try {
            PreparedStatement var6 = this.connection
               .prepareStatement(SQLQuery.SQLITE_INDEXING_FETCH_LEADERBOARD.get("player_stats_entries").replace("{min}", String.valueOf(var2)).replace("{max}", String.valueOf(var2 + var3)));

            try {
               var6.setString(1, var1);
               var6.setString(2, var1);
               ResultSet var7 = var6.executeQuery();

               for (int var8 = 0; var8 < var3 && var7.next(); var8++) {
                  var5[var8] = UUID.fromString(var7.getString(1));
               }
            } catch (Throwable var11) {
               if (var6 != null) {
                  try {
                     var6.close();
                  } catch (Throwable var10) {
                     var11.addSuppressed(var10);
                  }
               }

               throw var11;
            }

            if (var6 != null) {
               var6.close();
            }
         } catch (SQLException var12) {
            throw new IOException(var12);
         }

         return var5;
      }
    } catch (Throwable _st) { throw LocalStorageIndexing._sneakyThrow(_st); } }

   public int fetchRank(UUID var1, String var2) { try {
      if (!this.isOpen()) {
         return -1;
      }

      synchronized (this.Zz) {
         if (this.indexedSets.isEmpty()) {
            this.rebuildIndex("Indexing all player stats...");
         } else if (!this.indexedSets.contains(var2)) {
            this.rebuildIndex("Indexing all player stats due to missing stat set " + var2 + "...");
         }

         int var12;
         try {
            PreparedStatement var4 = this.connection.prepareStatement(SQLQuery.SQLITE_INDEXING_FETCH_RANK.get("player_stats_entries"));

            label83: {
               try {
                  var4.setString(1, var2);
                  var4.setString(2, var2);
                  var4.setString(3, var2);
                  var4.setString(4, var1.toString());
                  ResultSet var5 = var4.executeQuery();
                  if (!var5.next()) {
                     var12 = this.countPlayers() + 1;
                     break label83;
                  }

                  var12 = var5.getInt(1);
               } catch (Throwable var9) {
                  if (var4 != null) {
                     try {
                        var4.close();
                     } catch (Throwable var8) {
                        var9.addSuppressed(var8);
                     }
                  }

                  throw var9;
               }

               if (var4 != null) {
                  var4.close();
               }

               return var12;
            }

            if (var4 != null) {
               var4.close();
            }
         } catch (SQLException var10) {
            throw new IOException(var10);
         }

         return var12;
      }
    } catch (Throwable _st) { throw LocalStorageIndexing._sneakyThrow(_st); } }

   @Nullable
   public UUID findUuidByUsername(String var1) { try {
      if (!this.isOpen()) {
         return null;
      }

      synchronized (this.Zz) {
         UUID var13;
         try {
            PreparedStatement var3 = this.connection.prepareStatement("SELECT * FROM player_info WHERE username = ?");

            label95: {
               UUID var12;
               label96: {
                  try {
                     var3.setString(1, var1);
                     ResultSet var4 = var3.executeQuery();
                     if (!var4.next()) {
                        var12 = null;
                        break label96;
                     }

                     var12 = UUID.fromString(var4.getString("player_uuid"));
                     if (!var4.next()) {
                        var13 = var12;
                        break label95;
                     }

                     var13 = null;
                  } catch (Throwable var9) {
                     if (var3 != null) {
                        try {
                           var3.close();
                        } catch (Throwable var8) {
                           var9.addSuppressed(var8);
                        }
                     }

                     throw var9;
                  }

                  if (var3 != null) {
                     var3.close();
                  }

                  return var13;
               }

               if (var3 != null) {
                  var3.close();
               }

               return var12;
            }

            if (var3 != null) {
               var3.close();
            }
         } catch (SQLException var10) {
            throw new IOException(var10);
         }

         return var13;
      }
    } catch (Throwable _st) { throw LocalStorageIndexing._sneakyThrow(_st); } }

   public int countPlayers() { try {
      if (!this.isOpen()) {
         return 0;
      }

      synchronized (this.Zz) {
         int var10;
         try {
            PreparedStatement var2 = this.connection.prepareStatement("SELECT COUNT(*) FROM player_info");

            label75: {
               try {
                  ResultSet var3 = var2.executeQuery();
                  if (!var3.next()) {
                     var10 = 0;
                     break label75;
                  }

                  var10 = var3.getInt(1);
               } catch (Throwable var7) {
                  if (var2 != null) {
                     try {
                        var2.close();
                     } catch (Throwable var6) {
                        var7.addSuppressed(var6);
                     }
                  }

                  throw var7;
               }

               if (var2 != null) {
                  var2.close();
               }

               return var10;
            }

            if (var2 != null) {
               var2.close();
            }
         } catch (SQLException var8) {
            throw new IOException(var8);
         }

         return var10;
      }
    } catch (Throwable _st) { throw LocalStorageIndexing._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
