package de.marcely.bedwars.libraries.configmanager2.objects;

import de.marcely.bedwars.libraries.configmanager2.ConfigFile;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;

@Deprecated
public class Tree extends Config {
   private final ConfigFile file;
   private final List<Config> childs = new ArrayList<>();
   private final List<String> rawChilds = new ArrayList<>();

   public Tree(String var1, Tree var2) {
      super(var1, var2);
      this.file = null;
   }

   public Tree(ConfigFile var1) {
      super("", null);
      this.file = var1;
   }

   @Override
   public byte getType() {
      return 0;
   }

   public void addChild(Config var1) {
      this.childs.add(var1);
      if (var1.getType() == 1 && this.isInsideRoot()) {
         this.getConfigFile().getPicker().getAllConfigs().add(var1);
      }
   }

   public List<Tree> getTreeChilds() {
      ArrayList var1 = new ArrayList();

      for (Config var3 : this.childs) {
         if (var3.getType() == 0) {
            var1.add((Tree)var3);
         }
      }

      return var1;
   }

   @Nullable
   public Tree getTreeChild(String var1) {
      for (Tree var3 : this.getTreeChilds()) {
         if (var3.getName().equals(var1)) {
            return var3;
         }
      }

      return null;
   }

   public List<Config> getConfigChilds() {
      ArrayList var1 = new ArrayList();

      for (Config var3 : this.childs) {
         if (var3.getType() == 1) {
            var1.add(var3);
         }
      }

      return var1;
   }

   @Nullable
   public Config getConfigChild(String var1) {
      for (Config var3 : this.getConfigChilds()) {
         if (var3.getType() == 1 && var3.getName() != null && var3.getName().equals(var1)) {
            return var3;
         }
      }

      return null;
   }

   @Nullable
   public Config getConfigChildIgnoreCase(String var1) {
      for (Config var3 : this.getConfigChilds()) {
         if (var3.getType() == 1 && var3.getName() != null && var3.getName().equalsIgnoreCase(var1)) {
            return var3;
         }
      }

      return null;
   }

   public List<Config> getConfigChilds(String var1) {
      ArrayList var2 = new ArrayList();

      for (Config var4 : this.getConfigChilds()) {
         if (var4.getType() == 1 && var4.getName() != null && var4.getName().equals(var1)) {
            var2.add(var4);
         }
      }

      return var2;
   }

   public Config addConfigChild(String var1, String var2) {
      Config var3 = new Config(var1, this, var2);
      this.addChild(var3);
      return var3;
   }

   @Deprecated
   public List<ListItem> getListItems() {
      ArrayList var1 = new ArrayList();

      for (Config var3 : this.getConfigChilds()) {
         if (var3.getType() == 5) {
            var1.add((ListItem)var3);
         }
      }

      return var1;
   }

   public void clear() {
      this.childs.clear();
   }

   public boolean isRoot() {
      return this.file != null;
   }

   public boolean isInsideRoot() {
      return this.isRoot() || this.getParent().isInsideRoot();
   }

   @Nullable
   public ConfigFile getConfigFile() {
      if (this.isInsideRoot()) {
         return this.isRoot() ? this.file : this.getParent().getConfigFile();
      } else {
         return null;
      }
   }

   @Generated
   public List<Config> getChilds() {
      return this.childs;
   }

   @Generated
   public List<String> getRawChilds() {
      return this.rawChilds;
   }
}
