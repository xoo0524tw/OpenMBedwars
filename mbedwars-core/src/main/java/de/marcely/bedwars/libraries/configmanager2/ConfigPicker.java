package de.marcely.bedwars.libraries.configmanager2;

import de.marcely.bedwars.libraries.configmanager2.objects.Comment;
import de.marcely.bedwars.libraries.configmanager2.objects.Config;
import de.marcely.bedwars.libraries.configmanager2.objects.Description;
import de.marcely.bedwars.libraries.configmanager2.objects.EmptyLine;
import de.marcely.bedwars.libraries.configmanager2.objects.Tree;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;

@Deprecated
public class ConfigPicker {
   private final ConfigFile file;
   private final List<Config> allConfigs = new ArrayList<>();

   public ConfigPicker(ConfigFile var1) {
      this.file = var1;
   }

   public Config addConfig(String var1, Object var2) {
      return this.addConfig(var1, var2.toString());
   }

   public Config addConfig(String var1, String var2) {
      String[] var3 = var1.split("\\.");
      Tree var4 = var1.contains(".") ? this.getTree(var1.substring(0, var1.lastIndexOf(46)), true) : this.file.getRootTree();
      Config var5 = new Config(var3[var3.length - 1], var4, var2);
      var4.addChild(var5);
      this.allConfigs.add(var5);
      return var5;
   }

   public Comment addComment(String var1) {
      return this.addComment("", var1);
   }

   public Comment addComment(String var1, String var2) {
      Tree var3 = this.getTree(var1, true);
      Comment var4 = new Comment(var3, var2);
      var3.addChild(var4);
      return var4;
   }

   public EmptyLine addEmptyLine() {
      return this.addEmptyLine("");
   }

   public EmptyLine addEmptyLine(String var1) {
      Tree var2 = this.getTree(var1, true);
      EmptyLine var3 = new EmptyLine(var2);
      var2.addChild(var3);
      return var3;
   }

   @Nullable
   public Config getConfig(String var1) {
      Tree var2 = this.getTree(var1.contains("\\.") ? var1.substring(0, var1.lastIndexOf(46)) : "", false);
      if (var2 != null) {
         String[] var3 = var1.split("\\.");
         return var2.getConfigChild(var3[var3.length - 1]);
      } else {
         return !this.file.getConfigNeverNull ? null : new Config(null, null, null);
      }
   }

   public List<Config> getConfigsWhichStartWith(String var1) {
      ArrayList var2 = new ArrayList();

      for (Config var4 : this.allConfigs) {
         if (var4.getAbsolutePath().startsWith(var1)) {
            var2.add(var4);
         }
      }

      return var2;
   }

   public List<Config> getConfigsWhichEndWith(String var1) {
      ArrayList var2 = new ArrayList();

      for (Config var4 : this.allConfigs) {
         if (var4.getAbsolutePath().endsWith(var1)) {
            var2.add(var4);
         }
      }

      return var2;
   }

   public List<Config> getConfigs(String var1) {
      ArrayList var2 = new ArrayList();

      for (Config var4 : this.allConfigs) {
         if (var4.getAbsolutePath().equals(var1)) {
            var2.add(var4);
         }
      }

      return var2;
   }

   public Description setDescription(String var1, String var2) {
      if (!this.containsBase()) {
         this.file.getRootTree().getChilds().add(0, new EmptyLine(this.file.getRootTree()));
      }

      Description var3 = this.getDescription(var1);
      if (var3 == null) {
         var3 = new Description(this.file.getRootTree(), var1, var2);
      } else {
         var3.setValue(var2);
      }

      this.file.getRootTree().getChilds().add(0, var3);
      return var3;
   }

   @Nullable
   public Description getDescription(String var1) {
      for (Config var3 : this.file.getRootTree().getChilds()) {
         if (var3.getName() != null && var3.getName().equals(var1) && var3.getType() == 4) {
            return (Description)var3;
         }
      }

      return null;
   }

   public boolean containsBase() {
      for (Config var2 : this.file.getRootTree().getChilds()) {
         if (var2.getType() == 4 && ((Description)var2).isBase()) {
            return true;
         }
      }

      return false;
   }

   @Nullable
   public Tree getTree(String var1, boolean var2) {
      if (var1.equals("")) {
         return this.file.getRootTree();
      }

      String[] var3 = var1.split("\\.");
      int var4 = 0;
      String var5 = "";
      Tree var6 = this.file.getRootTree();

      while (var4 < var3.length) {
         if (!var5.equals("")) {
            var5 = var5 + ".";
         }

         var5 = var5 + var3[var4];
         Tree var7 = var6.getTreeChild(var3[var4]);
         if (var7 == null) {
            if (!var2) {
               return null;
            }

            var7 = new Tree(var3[var4], var6);
            var6.addChild(var7);
         }

         var6 = var7;
         var4++;
      }

      return var6;
   }

   @Generated
   public ConfigFile getFile() {
      return this.file;
   }

   @Generated
   public List<Config> getAllConfigs() {
      return this.allConfigs;
   }
}
