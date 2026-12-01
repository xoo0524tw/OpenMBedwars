package de.marcely.bedwars.arena.regen.processor;

import de.marcely.bedwars.storage.ParallelFileIO.LockedChannel;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ExecutionChain;
import java.io.File;
import java.io.FileOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.event.world.WorldInit;
import de.marcely.bedwars.storage.ParallelFileIO;
import de.marcely.bedwars.util.io.IOUtil;

public final class VanillaWorldRegenerationProcessor extends WorldRegenerationProcessor {
   @Override
   public ExecutionChain buildChain(Arena var1, File var2, ExecutionChain var3) {
      World var4 = var1.getGameWorld();
      File var5;
      if (var4 != null) {
         var5 = var4.getWorldFolder();
      } else {
         var5 = new File(Bukkit.getWorldContainer(), var1.getGameWorldName());
      }

      return var3.thenLoose((var3x, var4x) -> this.prepareWorldUnload(var1, var2, var3x, var4x, false)).<ParallelFileIO.LockedChannel>thenConsumer(var1x -> Service.parallelFileIO.openChannelAsync(var2, false, var1x), var2x -> {
         try {
            this.extractWorldArchive(var5, var2x);
         } finally {
            var2x.closeQuietly();
         }
      }).sync().then(() -> {
         World var3x = this.reloadWorld(var1, var4);
         var1.setWorld(var3x, false);
         this.configureLoadedWorld(var3x);
      });
   }

   private void extractWorldArchive(File var1, LockedChannel var2) { try {
      File var3 = new File(var1, "region");
      File var4 = new File(var1, "region_mbw");
      IOUtil.deleteRecursively(var3);
      IOUtil.deleteRecursively(var4);
      IOUtil.deleteRecursively(new File(var1, "poi"));
      IOUtil.deleteRecursively(new File(var1, "entities"));

      for (File var8 : var1.listFiles()) {
         if (!var8.isFile() && var8.getName().startsWith("DIM")) {
            IOUtil.deleteRecursively(var8);
         }
      }

      byte[] var17 = new byte[4096];
      ZipInputStream var18 = new ZipInputStream(var2.newInputStream());

      label93: {
         ZipEntry var19;
         try {
            while ((var19 = var18.getNextEntry()) != null) {
               if (!this.isRunning()) {
                  break label93;
               }

               String var20 = (!var19.getName().contains("/") && !var19.getName().contains("\\") ? var4.getName() + "/" : "") + var19.getName();
               File var9 = new File(var1, var20);
               if (var9.exists()) {
                  var9.delete();
               }

               var9.getParentFile().mkdirs();
               FileOutputStream var10 = new FileOutputStream(var9);

               int var11;
               try {
                  while ((var11 = var18.read(var17)) > 0) {
                     var10.write(var17, 0, var11);
                  }
               } catch (Throwable var15) {
                  try {
                     var10.close();
                  } catch (Throwable var14) {
                     var15.addSuppressed(var14);
                  }

                  throw var15;
               }

               var10.close();
            }
         } catch (Throwable var16) {
            try {
               var18.close();
            } catch (Throwable var13) {
               var16.addSuppressed(var13);
            }

            throw var16;
         }

         var18.close();
         IOUtil.deleteRecursively(var3);
         if (var4.exists()) {
            var4.renameTo(var3);
         }

         return;
      }

      var18.close();
    } catch (Throwable _st) { throw VanillaWorldRegenerationProcessor._sneakyThrow(_st); } }

   private World reloadWorld(Arena var1, @Nullable World var2) {
      String var3 = var1.getGameWorldName();
      WorldCreator var4;
      if (var2 != null) {
         var4 = new WorldCreator(var3).copy(var2);
      } else {
         var4 = new WorldCreator(var3).environment(var1.getGameWorldEnvironment()).generator(Version.getHandler().createVoidChunkGenerator());
      }

      WorldInit.disableSpawnInMemoryOnInit(var3);
      return BukkitUtil.createWorld(var4);
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
