package de.marcely.bedwars.config;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import lombok.Generated;
import org.apache.commons.io.FileUtils;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.util.io.IOUtil;
import de.marcely.bedwars.util.Util;

public final class BackupFile {
   private final File file;
   private final String name;

   public BackupFile(String var1) {
      this.file = new File(Files.backupsDir, var1 + ".zip");
      this.name = var1;
   }

   @Nullable
   public Long create() {
      if (this.file.exists()) {
         return null;
      }

      long var1 = System.currentTimeMillis();

      try {
         ZipOutputStream var3 = new ZipOutputStream(java.nio.file.Files.newOutputStream(this.file.toPath()));

         try {
            var3.setLevel(5);
            this.writeDirectoryToZip(Files.pluginDir, var3);
         } catch (Throwable var7) {
            try {
               var3.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }

            throw var7;
         }

         var3.close();
      } catch (IOException var8) {
         var8.printStackTrace();
      }

      return System.currentTimeMillis() - var1;
   }

   private void writeDirectoryToZip(File var1, ZipOutputStream var2) { try {
      for (File var6 : var1.listFiles()) {
         if (var6.isDirectory()) {
            if (!var6.getAbsolutePath().equals(Files.backupsDir.getAbsolutePath())) {
               this.writeDirectoryToZip(var6, var2);
            }
         } else {
            var2.putNextEntry(new ZipEntry(Util.getRelativeDataPath(var6)));
            FileInputStream var7 = new FileInputStream(var6);
            byte[] var8 = new byte[1024];

            int var9;
            while ((var9 = var7.read(var8)) > 0) {
               var2.write(var8, 0, var9);
            }

            var7.close();
         }
      }
    } catch (Throwable _st) { throw BackupFile._sneakyThrow(_st); } }

   public boolean restore() {
      try {
         IOUtil.deleteRecursively(Files.pluginCopyFile);
         FileUtils.copyDirectory(Files.pluginDir, Files.pluginCopyFile);

         for (File var4 : Files.pluginDir.listFiles()) {
            if (!var4.getName().equals(Files.dataDir.getName())) {
               IOUtil.deleteRecursively(var4);
            }
         }

         for (File var12 : Files.dataDir.listFiles()) {
            if (!var12.getName().equals(Files.backupsDir.getName())) {
               IOUtil.deleteRecursively(var12);
            }
         }

         ZipFile var7 = new ZipFile(this.file);
         Enumeration var9 = var7.entries();

         while (var9.hasMoreElements()) {
            ZipEntry var11 = (ZipEntry)var9.nextElement();
            File var13 = new File(Files.pluginDir, var11.getName());
            FileUtils.copyInputStreamToFile(var7.getInputStream(var11), var13);
         }

         var7.close();
         return true;
      } catch (Exception var5) {
         return false;
      }
   }

   public static BackupFile[] getAll() {
      ArrayList<BackupFile> var0 = new ArrayList<>();

      for (File var4 : Files.backupsDir.listFiles()) {
         if (var4.getName().endsWith(".zip")) {
            var0.add(new BackupFile(var4.getName().substring(0, var4.getName().length() - 4)));
         }
      }

      return var0.toArray(new BackupFile[0]);
   }

   @Generated
   public File getFile() {
      return this.file;
   }

   @Generated
   public String getName() {
      return this.name;
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
