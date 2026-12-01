package de.marcely.bedwars.storage.sql;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CloseableIterator;
import de.marcely.bedwars.tools.ThrowingConsumer;
import de.marcely.bedwars.tools.CloseableIterator.AlwaysClosed;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import de.marcely.bedwars.storage.AbstractStorageHandler;
import de.marcely.bedwars.util.collection.ObjectLockageController;
import de.marcely.bedwars.util.StringUtil;

public final class SQLHandlerGeneric extends AbstractSQLHandler implements AbstractStorageHandler.GenericHandler {
   public final ObjectLockageController<UUID> lockController;

   public SQLHandlerGeneric(SQLStorage var1, @Nullable String var2) {
      super(var1);
      this.lockController = this.createLockController(var2);
   }

   private ObjectLockageController<UUID> createLockController(@Nullable String var1) {
      if (var1 == null) {
         var1 = ObjectLockageController.generateLockId();
      }

      return new ObjectLockageController<UUID>(this::executeAsync, var1) {
         protected boolean isLockedRemotely0(UUID var1) {
            try {
               Connection var2 = SQLHandlerGeneric.this.getConnection();

               boolean var6;
               label83: {
                  boolean var12;
                  try {
                     PreparedStatement var3 = var2.prepareStatement(SQLQuery.PLAYER_LOCKS_GET.get("mbedwars_player_locks"));

                     label85: {
                        try {
                           var3.setString(1, var1.toString());
                           ResultSet var4 = var3.executeQuery();
                           if (!var4.next()) {
                              var12 = false;
                              break label85;
                           }

                           String var5 = var4.getString("server_name");
                           var6 = !this.getReason().equals(var5);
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
                        break label83;
                     }

                     if (var3 != null) {
                        var3.close();
                     }
                  } catch (Throwable var10) {
                     if (var2 != null) {
                        try {
                           var2.close();
                        } catch (Throwable var7) {
                           var10.addSuppressed(var7);
                        }
                     }

                     throw var10;
                  }

                  if (var2 != null) {
                     var2.close();
                  }

                  return var12;
               }

               if (var2 != null) {
                  var2.close();
               }

               return var6;
            } catch (Exception var11) {
               SQLHandlerGeneric.this.handleSqlException(var11);
               return true;
            }
         }

         protected void setLock0(UUID var1, boolean var2) {
            try {
               Connection var3 = SQLHandlerGeneric.this.getConnection();

               try {
                  if (var2) {
                     PreparedStatement var4 = var3.prepareStatement(SQLQuery.PLAYER_LOCKS_SET.get("mbedwars_player_locks"));

                     try {
                        var4.setString(1, var1.toString());
                        var4.setString(2, this.getReason());
                        var4.execute();
                     } catch (Throwable var11) {
                        if (var4 != null) {
                           try {
                              var4.close();
                           } catch (Throwable var9) {
                              var11.addSuppressed(var9);
                           }
                        }

                        throw var11;
                     }

                     if (var4 != null) {
                        var4.close();
                     }
                  } else {
                     PreparedStatement var14 = var3.prepareStatement(SQLQuery.PLAYER_LOCKS_UNSET.get("mbedwars_player_locks"));

                     try {
                        var14.setString(1, var1.toString());
                        var14.execute();
                     } catch (Throwable var10) {
                        if (var14 != null) {
                           try {
                              var14.close();
                           } catch (Throwable var8) {
                              var10.addSuppressed(var8);
                           }
                        }

                        throw var10;
                     }

                     if (var14 != null) {
                        var14.close();
                     }
                  }
               } catch (Throwable var12) {
                  if (var3 != null) {
                     try {
                        var3.close();
                     } catch (Throwable var7) {
                        var12.addSuppressed(var7);
                     }
                  }

                  throw var12;
               }

               if (var3 != null) {
                  var3.close();
               }
            } catch (Exception var13) {
               SQLHandlerGeneric.this.handleSqlException(var13);
            }
         }

         protected boolean isOnlineLocally0(UUID var1) {
            return Bukkit.getPlayer(var1) != null;
         }

         @Override
         public boolean isValid(UUID var1) {
            return this.isOnlineLocally0(var1);
         }

         @Override
         protected void onLockStateChange(UUID var1, boolean var2) {
            this.setLock0(var1, var2);
         }

         @Override
         protected boolean shouldDelayLock(UUID var1) {
            return this.isLockedRemotely0(var1);
         }
      };
   }

   public void initTablesAndMigrate() {
      this.executeAsync(
         () -> {
            try {
               Connection var1 = this.getConnection();

               try {
                  SQLQuery var2 = SQLQuery.PLAYER_STATS_CREATE_LEGACY;
                  DatabaseMetaData var3 = var1.getMetaData();
                  String var4 = var3.getDatabaseProductName();
                  String var5 = var3.getDatabaseProductVersion();
                  boolean var6 = var4.equals("MariaDB") || var5.contains("MariaDB");
                  if (var6) {
                     String[] var7 = StringUtil.split(var5, '.');
                     int var8 = Integer.parseInt(var7[0]);
                     int var9 = Integer.parseInt(var7[1]);
                     if (var8 > 10 || var8 == 10 && var9 >= 2) {
                        var2 = SQLQuery.PLAYER_STATS_CREATE_MODERN;
                     }
                  } else if (var3.getDatabaseMajorVersion() >= 8) {
                     var2 = SQLQuery.PLAYER_STATS_CREATE_MODERN;
                  }

                  Statement var22 = var1.createStatement();

                  try {
                     var22.execute(SQLQuery.PLAYER_PROPERTIES_CREATE.format("mbedwars_player_properties", false).replace("{table_names}", "mbedwars_player_usernames"));
                     var22.execute(SQLQuery.PLAYER_STATS_CREATE_SHARED.format("mbedwars_player_stats", false));
                     var22.execute(
                        var2.format("mbedwars_player_stats", false)
                           .replace("{table_properties}", "mbedwars_player_properties")
                           .replace("{table_names}", "mbedwars_player_usernames")
                     );
                     var22.execute(SQLQuery.PLAYER_ACHIEVEMENTS_CREATE.format("mbedwars_player_achievements", false));
                     var22.execute(SQLQuery.PLAYER_LOCKS_CREATE.format("mbedwars_player_locks", false));
                  } catch (Throwable var17) {
                     if (var22 != null) {
                        try {
                           var22.close();
                        } catch (Throwable var12) {
                           var17.addSuppressed(var12);
                        }
                     }

                     throw var17;
                  }

                  if (var22 != null) {
                     var22.close();
                  }

                  try { if (false) throw (SQLException)null;
                     this.connector.getSqlStatsHandler().migrateLegacyStats(var1);
                  } catch (SQLException var18) {
                     var4 = var18.getMessage();
                     if (var4 == null || !var4.contains("doesn't exist")) {
                        this.handleSqlException(var18);
                     }
                  }

                  try { if (false) throw (SQLException)null;
                     this.connector.getSqlAchievementsHandler().migrateLegacyAchievements(var1);
                  } catch (SQLException var19) {
                     var4 = var19.getMessage();
                     if (var4 == null || !var4.contains("doesn't exist")) {
                        this.handleSqlException(var19);
                     }
                  }

                  Statement var23 = var1.createStatement();

                  try {
                     ResultSet var27 = var23.executeQuery("SELECT NOT EXISTS(SELECT 1 FROM `mbedwars_player_usernames`)");
                     if (var27.next() && var27.getInt(1) == 1) {
                        var23.execute(SQLQuery.PLAYER_USERNAMES_MIGRATE.get("mbedwars_player_properties").replace("{table_names}", "mbedwars_player_usernames"));
                     }
                  } catch (Throwable var16) {
                     if (var23 != null) {
                        try {
                           var23.close();
                        } catch (Throwable var11) {
                           var16.addSuppressed(var11);
                        }
                     }

                     throw var16;
                  }

                  if (var23 != null) {
                     var23.close();
                  }

                  try {
                     Statement var24 = var1.createStatement();

                     try {
                        var24.execute(
                           SQLQuery.OPTIMIZE
                              .format(null, false)
                              .replace("{table_stats}", "mbedwars_player_stats")
                              .replace("{table_properties}", "mbedwars_player_properties")
                              .replace("{table_achievements}", "mbedwars_player_achievements")
                        );
                     } catch (Throwable var14) {
                        if (var24 != null) {
                           try {
                              var24.close();
                           } catch (Throwable var13) {
                              var14.addSuppressed(var13);
                           }
                        }

                        throw var14;
                     }

                     if (var24 != null) {
                        var24.close();
                     }
                  } catch (Exception var15) {
                  }

                  this.evictConnection(var1);
               } catch (Throwable var20) {
                  if (var1 != null) {
                     try {
                        var1.close();
                     } catch (Throwable var10) {
                        var20.addSuppressed(var10);
                     }
                  }

                  throw var20;
               }

               if (var1 != null) {
                  var1.close();
               }
            } catch (Exception var21) {
               this.handleSqlException(var21);
            }
         }
      );
   }

   @Override
   public CloseableIterator<UUID> iteratePlayerUuids() {
      try {
         final Connection var1 = this.getConnection();
         final Statement var2 = var1.createStatement();
         final ResultSet var3 = var2.executeQuery(
            SQLQuery.PLAYER_UUIDS_GET
               .get()
               .replace("{table_stats}", "mbedwars_player_stats")
               .replace("{table_properties}", "mbedwars_player_properties")
               .replace("{table_achievements}", "mbedwars_player_achievements")
         );
         return new CloseableIterator<UUID>() {
            public UUID Zk = null;
            public boolean closed = false;
            public boolean Zl = false;

            public void close() { try {
               try {
                  this.closed = true;
                  var1.close();
                  var2.close();
                  var3.close();
               } catch (SQLException var2x) {
                  throw new IOException(var2x);
               }
             } catch (Throwable _st) { throw SQLHandlerGeneric._sneakyThrow(_st); } }

            public boolean hasNext() {
               if (this.closed) {
                  throw new IllegalStateException("Iterator has been closed");
               }

               if (this.Zl) {
                  return false;
               }

               if (this.Zk != null) {
                  return true;
               }

               try {
                  while (var3.next()) {
                     try {
                        this.Zk = UUID.fromString(var3.getString(1));
                        return true;
                     } catch (Exception var2x) {
                        var2x.printStackTrace();
                     }
                  }

                  this.Zl = true;
                  return false;
               } catch (Exception var3x) {
                  this.Zl = true;
                  var3x.printStackTrace();
                  return false;
               }
            }

            public UUID nextUUID() {
               if (this.closed) {
                  throw new IllegalStateException("Iterator has been closed");
               }

               if (this.Zl) {
                  throw new NoSuchElementException();
               }

               if (this.Zk == null && !this.hasNext()) {
                  throw new NoSuchElementException();
               }

               UUID var1x = this.Zk;
               this.Zk = null;
               return var1x;
            }

            @Override
            public UUID next() {
               return this.nextUUID();
            }
         };
      } catch (Exception var4) {
         this.handleSqlException(var4);
         return new AlwaysClosed();
      }
   }

   @Override
   public void countPlayers(Consumer<Integer> var1) {
      this.executeAsync(
         () -> {
            int var2 = 0;

            try {
               Connection var3 = this.getConnection();

               try {
                  Statement var4 = var3.createStatement();

                  try {
                     ResultSet var5 = var4.executeQuery(
                        SQLQuery.PLAYER_UUIDS_COUNT
                           .get()
                           .replace("{table_stats}", "mbedwars_player_stats")
                           .replace("{table_properties}", "mbedwars_player_properties")
                           .replace("{table_achievements}", "mbedwars_player_achievements")
                     );
                     if (var5.next()) {
                        var2 = var5.getInt(1);
                     }
                  } catch (Throwable var16) {
                     if (var4 != null) {
                        try {
                           var4.close();
                        } catch (Throwable var15) {
                           var16.addSuppressed(var15);
                        }
                     }

                     throw var16;
                  }

                  if (var4 != null) {
                     var4.close();
                  }
               } catch (Throwable var17) {
                  if (var3 != null) {
                     try {
                        var3.close();
                     } catch (Throwable var14) {
                        var17.addSuppressed(var14);
                     }
                  }

                  throw var17;
               }

               if (var3 != null) {
                  var3.close();
               }
            } catch (Exception var18) {
               this.handleSqlException(var18);
            } finally {
               if (var1 != null) {
                  var1.accept(var2);
               }
            }
         }
      );
   }

   @Override
   public void findUuidByUsername(String var1, Consumer<Optional<UUID>> var2) {
      this.executeAsync(() -> {
         UUID var3 = null;

         try {
            Connection var4 = this.getConnection();

            try {
               PreparedStatement var5 = var4.prepareStatement(SQLQuery.PLAYER_UUID_GET_BY_NAME.get("mbedwars_player_usernames"));

               try {
                  var5.setString(1, var1);
                  ResultSet var6 = var5.executeQuery();
                  if (var6.next()) {
                     var3 = UUID.fromString(var6.getString("uuid"));
                  }
               } catch (Throwable var17) {
                  if (var5 != null) {
                     try {
                        var5.close();
                     } catch (Throwable var16) {
                        var17.addSuppressed(var16);
                     }
                  }

                  throw var17;
               }

               if (var5 != null) {
                  var5.close();
               }
            } catch (Throwable var18) {
               if (var4 != null) {
                  try {
                     var4.close();
                  } catch (Throwable var15) {
                     var18.addSuppressed(var15);
                  }
               }

               throw var18;
            }

            if (var4 != null) {
               var4.close();
            }
         } catch (Exception var19) {
            this.handleSqlException(var19);
         } finally {
            if (var2 != null) {
               var2.accept(Optional.ofNullable(var3));
            }
         }
      });
   }

   @Override
   public void unlockPlayer(UUID var1) {
      this.executeAsync(() -> this.getLockController().unlock(var1));
   }

   @Override
   public void releaseAllLocks() {
      this.executeAsync(() -> {
         try {
            Connection var1 = this.getConnection();

            try {
               PreparedStatement var2 = var1.prepareStatement(SQLQuery.PLAYER_LOCKS_UNSET_ALL.get("mbedwars_player_locks"));

               try {
                  var2.setString(1, this.getLockController().getReason());
                  var2.execute();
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
            } catch (Throwable var8) {
               if (var1 != null) {
                  try {
                     var1.close();
                  } catch (Throwable var5) {
                     var8.addSuppressed(var5);
                  }
               }

               throw var8;
            }

            if (var1 != null) {
               var1.close();
            }
         } catch (Exception var9) {
            this.handleSqlException(var9);
         }
      });
   }

   @Override
   public void releaseServerLocks(String var1) {
      this.getLockController().setReason(var1);
   }

   @Override
   public void purgePlayer(UUID var1, boolean var2, boolean var3, boolean var4, @Nullable Consumer<Boolean> var5) {
      this.executeAsync(() -> {
         boolean var6 = false;

         try {
            Connection var7 = this.getConnection();

            try {
               try {
                  var7.setAutoCommit(false);
                  ThrowingConsumer<String> var8 = var2xx -> {
                     PreparedStatement var3xx = var7.prepareStatement(SQLQuery.PLAYER_PURGE.get(var2xx));

                     try {
                        var3xx.setString(1, var1.toString());
                        var3xx.executeUpdate();
                     } catch (Throwable var7x) {
                        if (var3xx != null) {
                           try {
                              var3xx.close();
                           } catch (Throwable var6x) {
                              var7x.addSuppressed(var6x);
                           }
                        }

                        throw var7x;
                     }

                     if (var3xx != null) {
                        var3xx.close();
                     }
                  };
                  if (var2) {
                     var8.accept("mbedwars_player_stats");
                  }

                  if (var3) {
                     var8.accept("mbedwars_player_achievements");
                  }

                  if (var4) {
                     var8.accept("mbedwars_player_properties");
                     var8.accept("mbedwars_player_usernames");
                  }

                  var7.commit();
                  var6 = true;
               } finally {
                  var7.setAutoCommit(true);
               }
            } catch (Throwable var23) {
               if (var7 != null) {
                  try {
                     var7.close();
                  } catch (Throwable var21) {
                     var23.addSuppressed(var21);
                  }
               }

               throw var23;
            }

            if (var7 != null) {
               var7.close();
            }
         } catch (Exception var24) {
            this.handleSqlException(var24);
         } finally {
            if (var5 != null) {
               var5.accept(var6);
            }
         }
      });
   }

   @Override
   public void purgeAll(boolean var1, boolean var2, boolean var3, @Nullable Set<String> var4, @Nullable Consumer<Boolean> var5) {
      this.executeAsync(() -> {
         boolean var6 = false;

         try {
            Connection var7 = this.getConnection();

            try {
               try {
                  var7.setAutoCommit(false);
                  Statement var8 = var7.createStatement();

                  try {
                     ThrowingConsumer<String> var9 = var1xx -> var8.execute(SQLQuery.PLAYER_ALL_PURGE.get(var1xx));
                     if (var1 && var4 == null) {
                        var9.accept("mbedwars_player_stats");
                     }

                     if (var2) {
                        var9.accept("mbedwars_player_achievements");
                     }

                     if (var3) {
                        var9.accept("mbedwars_player_properties");
                        var9.accept("mbedwars_player_usernames");
                     }
                  } catch (Throwable var34) {
                     if (var8 != null) {
                        try {
                           var8.close();
                        } catch (Throwable var33) {
                           var34.addSuppressed(var33);
                        }
                     }

                     throw var34;
                  }

                  if (var8 != null) {
                     var8.close();
                  }

                  if (var1 && var4 != null) {
                     PreparedStatement var8p = var7.prepareStatement(SQLQuery.PLAYER_PURGE_STAT_SET.get("mbedwars_player_stats"));

                     try {
                        for (String var10 : var4) {
                           var8p.setString(1, var10);
                           var8p.addBatch();
                        }

                        var8p.executeBatch();
                     } catch (Throwable var35) {
                        if (var8p != null) {
                           try {
                              var8p.close();
                           } catch (Throwable var32) {
                              var35.addSuppressed(var32);
                           }
                        }

                        throw var35;
                     }

                     if (var8p != null) {
                        var8p.close();
                     }
                  }

                  var7.commit();
                  var6 = true;
               } finally {
                  var7.setAutoCommit(true);
               }
            } catch (Throwable var37) {
               if (var7 != null) {
                  try {
                     var7.close();
                  } catch (Throwable var31) {
                     var37.addSuppressed(var31);
                  }
               }

               throw var37;
            }

            if (var7 != null) {
               var7.close();
            }
         } catch (Exception var38) {
            this.handleSqlException(var38);
         } finally {
            if (var5 != null) {
               var5.accept(var6);
            }
         }
      });
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
