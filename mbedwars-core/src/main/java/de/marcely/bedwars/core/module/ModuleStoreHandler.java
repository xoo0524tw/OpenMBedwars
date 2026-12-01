package de.marcely.bedwars.core.module;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.File;
import java.io.IOException;
import java.net.URLClassLoader;
import java.nio.file.StandardOpenOption;
import java.util.Iterator;
import java.util.Timer;
import java.util.TimerTask;
import lombok.Generated;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.util.CryptoUtil;
import de.marcely.bedwars.util.ReflectionUtil;

public final class ModuleStoreHandler {
   public static final boolean DEBUG = false;
   private final File folder;
   private final ModuleDatabase database;

   public ModuleStoreHandler() {
      this(Files.modulesCacheDir);
   }

   public ModuleStoreHandler(File var1) {
      this.folder = var1;
      this.database = new ModuleDatabase(new File(var1, "info.json"));
   }

   public void run() {
      try { if (false) throw (IOException)null;
         this.database.load();
      } catch (IOException var2) {
         var2.printStackTrace();
      }

      this.cleanupObsoleteModules();
   }

   public void scheduleCloseClassLoaders(long var1) {
      new Timer(false).schedule(new TimerTask() {
         @Override
         public void run() {
            ModuleStoreHandler.this.closeClassLoaders();
         }
      }, var1);
   }

   public void closeClassLoaders() {
      for (Module var4 : Module.values()) {
         if (var4.isLoaded()) {
            try {
               ((URLClassLoader)var4.getLoadedClass().getClassLoader()).close();
            } catch (IOException var6) {
               var6.printStackTrace();
            }
         }
      }
   }

   public void cleanupObsoleteModules() {
      try {
         Iterator var1 = this.database.getAll().iterator();

         while (var1.hasNext()) {
            ModuleInfo var2 = (ModuleInfo)var1.next();
            File var3 = this.getModuleFile(var2);
            if (!var3.exists()) {
               var1.remove();
            } else {
               long var4 = CryptoUtil.crc32(java.nio.file.Files.readAllBytes(var3.toPath()));
               if (var4 != var2.checksum) {
                  Console.infoModule("Marked module \"" + var2.name + "\" as obsolete as its checksum has changed");
                  var1.remove();
               }
            }
         }

         File[] var8 = this.folder.listFiles((var0, var1x) -> var1x.endsWith(".tmp.jar"));
         if (var8 != null) {
            for (File var6 : var8) {
               if (var6.isFile()) {
                  var6.delete();
               }
            }
         }
      } catch (Exception var7) {
         var7.printStackTrace();
      }
   }

   public boolean hasModule(short var1, int var2, long var3) {
      for (ModuleInfo var6 : this.database.getAll()) {
         if (var6.id == var1 && var6.version == var2 && var6.checksum == var3) {
            return true;
         }
      }

      return false;
   }

   public void saveModule(ModuleInfo var1, byte[] var2) {
      if (!this.hasModule(var1.id, var1.version, var1.checksum)) {
         try {
            File var3 = this.getModuleFile(var1);
            java.nio.file.Files.write(var3.toPath(), var2, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE);
            this.database.addOrUpdate(var1);
         } catch (Exception var4) {
            var4.printStackTrace();
         }
      }
   }

   public Class<?> loadModuleClass(ModuleInfo var1, String var2, String[] var3) {
      Console.infoModule("Loading module \"" + var1.name + "\"");
      return ReflectionUtil.loadClassFromJar(this.getModuleFile(var1), var2, var3, Files.modulesCacheDir);
   }

   public boolean loadModule(Module var1) {
      if (var1 == null) {
         return false;
      } else if (var1.isLoaded()) {
         return true;
      } else {
         ModuleInfo var2 = this.getModuleInfo(var1.getId());
         if (var2 != null) {
            var1.setLoadedClass(this.loadModuleClass(var2, var1.getMainClassName(), var1.getClassNames()));
            var1.setLoaded(true);
            return true;
         } else {
            return false;
         }
      }
   }

   private File getModuleFile(ModuleInfo var1) {
      return new File(this.folder, var1.id + "." + var1.name.toLowerCase().replace(' ', '_') + ".jar");
   }

   @Nullable
   public ModuleInfo getModuleInfo(short var1) {
      for (ModuleInfo var3 : this.database.getAll()) {
         if (var3.id == var1) {
            return var3;
         }
      }

      return null;
   }

   public void loadAutoModules() {
      for (Module var4 : Module.values()) {
         if (var4.isAutoLoad() && !var4.isLoaded()) {
            try {
               this.loadModule(var4);
            } catch (Throwable var6) {
               var6.printStackTrace();
            }
         }
      }
   }

   public void save() {
      try { if (false) throw (IOException)null;
         this.database.save();
      } catch (IOException var2) {
         var2.printStackTrace();
      }
   }

   @Generated
   public File getFolder() {
      return this.folder;
   }
}
