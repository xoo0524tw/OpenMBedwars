package de.marcely.bedwars.core.module;

import com.google.common.io.Files;
import de.marcely.bedwars.libraries.com.google.gson.Gson;
import de.marcely.bedwars.libraries.com.google.gson.JsonArray;
import de.marcely.bedwars.libraries.com.google.gson.JsonElement;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import de.marcely.bedwars.util.Util;

public final class ModuleDatabase {
   private final File file;
   private final List<ModuleInfo> modules = new ArrayList<>();

   public ModuleDatabase(File var1) {
      this.file = var1;
   }

   public void load() { try {
      this.modules.clear();
      if (this.file.exists()) {
         this.getTempFile().delete();
         FileReader var1 = new FileReader(this.file);

         label43: {
            label42: {
               try {
                  JsonObject var2 = (JsonObject)Util.GSON.fromJson(var1, JsonObject.class);
                  if (var2 == null) {
                     break label43;
                  }

                  JsonArray var3 = var2.getAsJsonArray("modules");
                  if (var3 == null) {
                     break label42;
                  }

                  for (JsonElement var5 : var3) {
                     JsonObject var6 = var5.getAsJsonObject();
                     ModuleInfo var7 = new ModuleInfo();
                     var7.id = var6.get("id").getAsShort();
                     var7.name = var6.get("name").getAsString();
                     var7.version = var6.get("version").getAsInt();
                     var7.checksum = var6.get("checksum").getAsLong();
                     this.modules.add(var7);
                  }
               } catch (Throwable var9) {
                  try {
                     var1.close();
                  } catch (Throwable var8) {
                     var9.addSuppressed(var8);
                  }

                  throw var9;
               }

               var1.close();
               return;
            }

            var1.close();
            return;
         }

         var1.close();
      }
    } catch (Throwable _st) { throw ModuleDatabase._sneakyThrow(_st); } }

   public void save() { try {
      Gson var1 = Util.GSON_PRETTY;
      File var2 = this.getTempFile();
      FileWriter var3 = new FileWriter(var2);

      try {
         JsonObject var4 = new JsonObject();
         JsonArray var5 = new JsonArray();

         for (ModuleInfo var7 : this.modules) {
            JsonObject var8 = new JsonObject();
            var8.addProperty("id", var7.id);
            var8.addProperty("name", var7.name);
            var8.addProperty("version", var7.version);
            var8.addProperty("checksum", var7.checksum);
            var5.add(var8);
         }

         var4.add("modules", var5);
         var1.toJson(var4, var3);
      } catch (Throwable var10) {
         try {
            var3.close();
         } catch (Throwable var9) {
            var10.addSuppressed(var9);
         }

         throw var10;
      }

      var3.close();
      Files.move(var2, this.file);
    } catch (Throwable _st) { throw ModuleDatabase._sneakyThrow(_st); } }

   public Collection<ModuleInfo> getAll() {
      return this.modules;
   }

   public void addOrUpdate(ModuleInfo var1) {
      this.removeById(var1.id);
      this.modules.add(var1);
   }

   public boolean removeById(int var1) {
      for (ModuleInfo var3 : this.modules) {
         if (var3.id == var1) {
            this.modules.remove(var3);
            return true;
         }
      }

      return false;
   }

   private File getTempFile() {
      return new File(this.file.getParentFile(), "." + this.file.getName() + ".tmp");
   }

   public boolean remove(ModuleInfo var1) {
      return this.modules.remove(var1);
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
