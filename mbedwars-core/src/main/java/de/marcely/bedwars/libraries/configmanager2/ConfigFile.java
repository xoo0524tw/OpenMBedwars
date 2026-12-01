package de.marcely.bedwars.libraries.configmanager2;

import de.marcely.bedwars.libraries.configmanager2.objects.Tree;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import lombok.Generated;

@Deprecated
public class ConfigFile {
   public static final String VERSION = "2.1";
   public boolean getConfigNeverNull = false;
   private final File file;
   private final FileHandler fileHandler;
   private final ConfigPicker picker;
   private final Tree rootTree = new Tree(this);

   public ConfigFile(File var1) {
      this(var1, false);
   }

   public ConfigFile(File var1, boolean var2) {
      this.file = var1;
      this.fileHandler = new FileHandler(this);
      this.picker = new ConfigPicker(this);
      this.getConfigNeverNull = var2;
   }

   public void clear() {
      this.rootTree.clear();
      this.picker.getAllConfigs().clear();
   }

   public int load() {
      return this.fileHandler.load();
   }

   public int load(BufferedReader var1) {
      try { if (false) throw (IOException)null;
         return this.fileHandler.load(var1);
      } catch (IOException var3) {
         return 1;
      }
   }

   public boolean exists() {
      return this.file == null || this.file.exists();
   }

   @Generated
   public File getFile() {
      return this.file;
   }

   @Generated
   public ConfigPicker getPicker() {
      return this.picker;
   }

   @Generated
   public Tree getRootTree() {
      return this.rootTree;
   }
}
