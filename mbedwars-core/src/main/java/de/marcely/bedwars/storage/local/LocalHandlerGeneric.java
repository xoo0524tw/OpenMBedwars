package de.marcely.bedwars.storage.local;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CloseableIterator;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.Stack;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Consumer;
import de.marcely.bedwars.arena.stats.PlayerProperties;
import de.marcely.bedwars.arena.stats.PlayerStats;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.storage.AbstractStorageHandler;
import de.marcely.bedwars.util.io.IOUtil;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.util.Util;

public final class LocalHandlerGeneric extends AbstractLocalHandler implements AbstractStorageHandler.GenericHandler {
   public LocalHandlerGeneric(LocalStorage var1) {
      super(var1);
   }

   public void migrateLegacyStats() {
      if (Files.legacyPlayerStatsDir.exists()) {
         this.executeAsync(
            () -> {
               long var1 = System.currentTimeMillis();
               File[] var3 = Arrays.stream(Files.legacyPlayerStatsDir.listFiles())
                  .filter(var0 -> var0.isFile() && var0.getName().endsWith(".yml") && var0.getName().length() == 40)
                  .toArray(File[]::new);
               long var4 = System.currentTimeMillis();
               int var6 = 0;
               if (var3.length != 0) {
                  Console.warnBoxed("Converting " + var3.length + " stats to the new system...\nDO NOT STOP/RELOAD THE SERVER OR THE PLUGIN DURING THE PROCESS!");

                  for (int var7 = 0; var7 < var3.length; var7++) {
                     File var8 = var3[var7];
                     if (System.currentTimeMillis() - var4 >= 2000L) {
                        Console.info("Converted " + (var7 + 1) + "/" + var3.length + " stats...");
                        var4 = System.currentTimeMillis();
                     }

                     try {
                        UUID var9 = UUID.fromString(var8.getName().replace(".yml", ""));
                        File var10 = getStatsFile(var9, false);
                        File var11 = getPropertiesFile(var9, false);
                        Entry var12 = this.connector.getLocalStatsHandler().readLegacyXmlStats(var8, var9);
                        if (!var10.exists()) {
                           this.connector.getLocalStatsHandler().writeStats((PlayerStats)var12.getKey());
                        }

                        if (!var11.exists()) {
                           this.connector.getLocalPropertiesHandler().writeProperties((PlayerProperties)var12.getValue());
                        }

                        var6++;
                        var8.delete();
                     } catch (Exception var13) {
                        Console.warn("Failed to convert " + var8.getAbsolutePath() + ": Try to repair it or to delete it");
                        var13.printStackTrace();
                     }
                  }

                  if (Files.legacyPlayerStatsDir.listFiles().length == 0) {
                     Files.legacyPlayerStatsDir.delete();
                  }

                  Console.info(
                     "Converted "
                        + var6
                        + " stats with success to the new system. "
                        + (var3.length - var6)
                        + " failed and need to be fixed manually. Took "
                        + (System.currentTimeMillis() - var1) / 1000.0
                        + "sec"
                  );
               }
            }
         );
      }
   }

   @Override
   public CloseableIterator<UUID> iteratePlayerUuids() {
      return new CloseableIterator<UUID>() {
         public final File Zi = Files.playersDir;
         public final Stack<a> Zj = new Stack<>();
         public UUID Zk;
         public boolean closed;
         public boolean Zl;

         public void close() {
            this.closed = true;
         }

         public boolean hasNext() {
            if (this.closed) {
               throw new IllegalStateException("Iterator has been closed");
            }

            if (this.Zk != null) {
               return true;
            }

            if (this.Zl) {
               return false;
            }

            if (this.Zj.isEmpty()) {
               if (!this.Zi.exists() || !this.Zi.isDirectory()) {
                  return false;
               }

               File[] var1 = this.Zi.listFiles();
               if (var1 == null) {
                  return false;
               }

               this.Zj.add(new a(var1));
            }

            while (!this.Zj.isEmpty()) {
               a var4 = this.Zj.peek();
               if (var4.index >= var4.Zn.length) {
                  this.Zj.pop();
               } else {
                  File var2 = var4.Zn[var4.index++];
                  if (var2.isDirectory()) {
                     if (StringUtil.isUuid(var2.getName())) {
                        this.Zk = UUID.fromString(var2.getName());
                        return true;
                     }

                     File[] var3 = var2.listFiles();
                     if (var3 != null) {
                        this.Zj.add(new a(var3));
                     }
                  }
               }
            }

            this.Zl = true;
            return false;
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

            UUID var1 = this.Zk;
            this.Zk = null;
            return var1;
         }

         @Override
         public UUID next() {
            return this.nextUUID();
         }

         public class a {
            public final File[] Zn;
            public int index;

            public a(File[] var2) {
               this.Zn = var2;
            }
         }
      };
   }

   @Override
   public void countPlayers(Consumer<Integer> var1) {
      this.executeAsync(() -> {
         int var2 = 0;

         try { if (false) throw (IOException)null;
            var2 = this.connector.Zt.countPlayers();
         } catch (IOException var4) {
            var4.printStackTrace();
         }

         var1.accept(var2);
      });
   }

   @Override
   public void findUuidByUsername(String var1, Consumer<Optional<UUID>> var2) {
      this.executeAsync(() -> {
         UUID var3 = null;

         try { if (false) throw (IOException)null;
            var3 = this.connector.Zt.findUuidByUsername(var1);
         } catch (IOException var5) {
            var5.printStackTrace();
         }

         var2.accept(Optional.ofNullable(var3));
      });
   }

   @Override
   public void unlockPlayer(UUID var1) {
   }

   @Override
   public void releaseAllLocks() {
   }

   @Override
   public void releaseServerLocks(String var1) {
   }

   @Override
   public void purgePlayer(UUID var1, boolean var2, boolean var3, boolean var4, @Nullable Consumer<Boolean> var5) {
      this.executeAsync(() -> {
         boolean var6 = false;

         try {
            this.deletePlayerFiles(var1, var2, var3, var4, true, null);
            var6 = true;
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
            CloseableIterator var7 = this.iteratePlayerUuids();

            try {
               while (var7.hasNext()) {
                  this.deletePlayerFiles((UUID)var7.next(), var1, var2, var3, false, var4);
               }
            } catch (Throwable var16) {
               if (var7 != null) {
                  try {
                     var7.close();
                  } catch (Throwable var15) {
                     var16.addSuppressed(var15);
                  }
               }

               throw var16;
            }

            if (var7 != null) {
               var7.close();
            }

            if (var1) {
               if (var4 == null) {
                  this.connector.Zt.clearStatsIndex();
               } else {
                  this.connector.Zt.deleteStatSets(var4);
               }
            }

            if (var3) {
               this.connector.Zt.clearPlayerInfoIndex();
            }

            var6 = true;
         } catch (IOException var17) {
            var17.printStackTrace();
         } finally {
            if (var5 != null) {
               var5.accept(var6);
            }
         }
      });
   }

   private void deletePlayerFiles(UUID var1, boolean var2, boolean var3, boolean var4, boolean var5, @Nullable Set<String> var6) {
      try {
         if (var2) {
            File var7 = getStatsFile(var1, false);
            if (var6 == null) {
               IOUtil.deleteRecursively(var7);
            } else if (var7.exists()) {
               PlayerStats var8 = this.connector.getLocalStatsHandler().readStats(var7, var1);
               var6.forEach(var1x -> var8.getEntries().remove(var1x));
               if (var8.getEntries().isEmpty()) {
                  IOUtil.deleteRecursively(var7);
               } else {
                  this.connector.getLocalStatsHandler().writeStats(var8);
               }
            }
         }

         if (var3) {
            IOUtil.deleteRecursively(getPropertiesFile(var1, false));
         }

         if (var4) {
            IOUtil.deleteRecursively(getAchievementsFile(var1, false));
         }

         File var10 = Util.getPlayerDataDir(var1, false);
         if (var10.exists() && var10.list().length > 0) {
            var10.delete();
         }

         if (!var5) {
            return;
         }

         if (var6 != null) {
            throw new IllegalArgumentException("Unsupported operation");
         }

         if (var2) {
            this.connector.Zt.deletePlayerStats(var1);
         }

         if (var4) {
            this.connector.Zt.deletePlayerInfo(var1);
         }
      } catch (Exception var9) {
         var9.printStackTrace();
      }
   }
}
