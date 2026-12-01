package de.marcely.bedwars.arena.regen;

import de.marcely.bedwars.arena.regen.SaveBlocksOperation.SaveResult;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.util.function.Consumer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.util.io.IOUtil;
import de.marcely.bedwars.arena.regen.processor.CustomWorldFormatRegenerationProcessor;
import de.marcely.bedwars.arena.regen.processor.VanillaWorldRegenerationProcessor;
import de.marcely.bedwars.arena.regen.processor.WorldRegenerationProcessor;
import de.marcely.bedwars.arena.regen.world.CustomWorldFormat;
import de.marcely.bedwars.arena.regen.world.WorldFormatHook;

public final class RegeneratorWorld extends Regenerator {
   private WorldRegenerationProcessor processor;

   public RegeneratorWorld(Arena var1, @Nullable Consumer<RegenerationResult> var2) {
      super(var1, var2);
   }

   @Override
   protected void startRegeneration(File var1, Runnable var2) {
      if (!var1.exists()) {
         this.cancelWithReason("The needed file for the regeneration hasn't been found. Make sure to create a new one using \"/bw arena saveblocks <arena>\"");
      } else {
         if (this.arena.usesCustomWorldFormat()) {
            this.processor = new CustomWorldFormatRegenerationProcessor();
         } else {
            this.processor = new VanillaWorldRegenerationProcessor();
         }

         this.processor.start(this.arena, var1, (var2x, var3) -> {
            if (var2x) {
               var2.run();
            } else {
               this.cancelWithReason(var3);
            }
         });
      }
   }

   @Override
   protected void onCancel() {
      if (this.processor != null) {
         this.processor.stop();
         this.processor = null;
      }
   }

   @Override
   protected void saveBlocksToFile(File var1, SaveBlocksOperation var2) {
      World var3 = this.arena.getGameWorld();
      if (ConfigValue.slimeworldmanager_enabled) {
         for (WorldFormatHook var5 : Service.hookManager.getHooks(WorldFormatHook.class)) {
            if (var5.isFormatWorld(var3)) {
               try {
                  this.arena.setCustomWorldFormat(var5.getFormat());
                  if (!var1.getName().endsWith(".slime")) {
                     var1 = this.getFile();
                  }

                  var5.saveWorld(var3, var1, this.arena.getCustomWorldProperties());
               } catch (Exception var7) {
                  var7.printStackTrace();
                  var2.complete(SaveResult.UNKNOWN);
                  return;
               }

               var2.complete(SaveResult.SUCCESS);
               return;
            }
         }
      }

      this.arena.setCustomWorldFormat((CustomWorldFormat)null);
      var2.complete(saveVanillaWorld(this.arena.getGameWorld(), var1));
   }

   private static SaveResult saveVanillaWorld(World var0, File var1) {
      if (BukkitUtil.getMainWorld() == null || BukkitUtil.getMainWorld().getSpawnLocation() == null) {
         Console.warnBoxed(
            "Tried to teleport players to the main world to save world files. This failed as there is no main world or no spawn location in that world. Fix that!"
         );
         return SaveResult.UNKNOWN;
      }

      if (BukkitUtil.isDefaultWorld(var0)) {
         return SaveResult.FAILED_IS_MAIN_WORLD;
      }

      for (Player var3 : var0.getPlayers()) {
         Service.teleportationProcessor.teleportToHub(var3, false, false);
         if (var3.getWorld() == var0) {
            var3.teleport(BukkitUtil.getMainWorld().getSpawnLocation());
         }
      }

      if (!var0.getPlayers().isEmpty()) {
         return SaveResult.FAILED_WORLDPLAYERS;
      }

      Bukkit.unloadWorld(var0, true);
      if (var1.exists()) {
         var1.delete();
      }

      File var12 = var0.getWorldFolder();

      try {
         ZipOutputStream var13 = new ZipOutputStream(Files.newOutputStream(var1.toPath()));

         try {
            zipMcaFiles(var12, var13, "region", "");
            if (Version.getInfo().getMajorVersion() >= 14) {
               zipMcaFiles(var12, var13, "poi", "poi/");
            }

            if (Version.getInfo().getMajorVersion() >= 17) {
               zipMcaFiles(var12, var13, "entities", "entities/");
            }

            if (Version.getInfo().getMajorVersion() >= 26) {
               zipDirectory(var12, var13, new File(var12, "data"));
            }

            File[] var4 = var12.listFiles((var0x, var1x) -> var1x.startsWith("DIM"));

            for (File var8 : var4) {
               zipDirectory(var12, var13, var8);
            }
         } catch (Throwable var10) {
            try {
               var13.close();
            } catch (Throwable var9) {
               var10.addSuppressed(var9);
            }

            throw var10;
         }

         var13.close();
      } catch (Exception var11) {
         var11.printStackTrace();
         return SaveResult.UNKNOWN;
      }

      WorldCreator var14 = new WorldCreator(var0.getName());
      var14.copy(var0);
      BukkitUtil.createWorld(var14);
      return SaveResult.SUCCESS;
   }

   private static void zipMcaFiles(File var0, ZipOutputStream var1, String var2, String var3) { try {
      File var4 = new File(var0, var2);
      if (var4.exists() && var4.isDirectory()) {
         for (File var8 : var4.listFiles()) {
            if (var8.getName().endsWith(".mca")) {
               FileInputStream var9 = new FileInputStream(var8);

               try {
                  var1.putNextEntry(new ZipEntry(var3 + var8.getName()));
                  IOUtil.copy(var9, var1);
               } catch (Throwable var13) {
                  try {
                     var9.close();
                  } catch (Throwable var12) {
                     var13.addSuppressed(var12);
                  }

                  throw var13;
               }

               var9.close();
            }
         }
      }
    } catch (Throwable _st) { throw RegeneratorWorld._sneakyThrow(_st); } }

   private static void zipDirectory(File var0, ZipOutputStream var1, File var2) { try {
      if (var2.exists() && var2.isDirectory()) {
         for (File var6 : var2.listFiles()) {
            if (var6.isDirectory()) {
               zipDirectory(var0, var1, var6);
            } else {
               FileInputStream var7 = new FileInputStream(var6);

               try {
                  String var8 = var6.getAbsolutePath().substring(var0.getAbsolutePath().length() + 1);
                  var1.putNextEntry(new ZipEntry(var8));
                  IOUtil.copy(var7, var1);
               } catch (Throwable var11) {
                  try {
                     var7.close();
                  } catch (Throwable var10) {
                     var11.addSuppressed(var10);
                  }

                  throw var11;
               }

               var7.close();
            }
         }
      }
    } catch (Throwable _st) { throw RegeneratorWorld._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
