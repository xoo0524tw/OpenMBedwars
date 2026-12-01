package de.marcely.bedwars.libraries.configmanager2;

import de.marcely.bedwars.libraries.configmanager2.objects.Comment;
import de.marcely.bedwars.libraries.configmanager2.objects.Config;
import de.marcely.bedwars.libraries.configmanager2.objects.Description;
import de.marcely.bedwars.libraries.configmanager2.objects.EmptyLine;
import de.marcely.bedwars.libraries.configmanager2.objects.Tree;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import lombok.Generated;

@Deprecated
public class FileHandler {
   private final ConfigFile file;

   public FileHandler(ConfigFile var1) {
      this.file = var1;
   }

   public int load() {
      File var1 = this.file.getFile();
      if (!var1.exists()) {
         return 2;
      }

      if (!var1.canRead()) {
         return 3;
      }

      try {
         BufferedReader var2 = Files.newBufferedReader(var1.toPath(), StandardCharsets.UTF_8);

         int var3;
         try {
            var3 = this.load(var2);
         } catch (Throwable var6) {
            if (var2 != null) {
               try {
                  var2.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }
            }

            throw var6;
         }

         if (var2 != null) {
            var2.close();
         }

         return var3;
      } catch (IOException var7) {
         return 1;
      }
   }

   public int load(BufferedReader var1) { try {
      this.file.getRootTree().clear();
      String var2 = null;
      Tree var3 = this.file.getRootTree();

      while ((var2 = var1.readLine()) != null) {
         var2 = this.replaceFirstSpaces(var2);
         if (var2.length() == 0) {
            var3.addChild(new EmptyLine(var3));
         } else {
            char var4 = var2.charAt(0);
            char var5 = var2.charAt(var2.length() - 1);
            boolean var6 = false;
            if (var4 == '#') {
               var3.addChild(new Comment(var3, this.replaceFirstSpaces(var2.substring(1))));
            } else if (var2.contains(":")) {
               String[] var7 = var2.split("\\:");
               String var8 = var7.length == 1 ? "" : String.join(":", Arrays.copyOfRange(var7, 1, var7.length));
               if (!var2.startsWith("!")) {
                  var3.addChild(new Config(this.replaceLastSpaces(var7[0]), var3, this.replaceFirstSpaces(var8)));
               } else {
                  var3.addChild(new Description(var3, this.replaceLastSpaces(var7[0]).substring(1), this.replaceFirstSpaces(var8)));
               }
            } else if (var5 == '{') {
               String var11 = this.replaceLastSpaces(var2.substring(0, var2.length() - 1));
               var3 = new Tree(var11, var3);
               var3.getParent().addChild(var3);
               var6 = true;
            } else if (this.replaceLastSpaces(var2).equals("}")) {
               var3 = var3.getParent();
               var6 = true;
               if (var3 == null) {
                  var1.close();
                  return 4;
               }
            } else {
               var3.addChild(new EmptyLine(var3));
            }

            if (!var6) {
               String var12 = this.replaceLastSpaces(var2);
               var3.getRawChilds().add(var12);
            }
         }
      }

      var1.close();
      return !var3.equals(this.file.getRootTree()) ? 4 : 0;
    } catch (Throwable _st) { throw FileHandler._sneakyThrow(_st); } }

   private String replaceFirstSpaces(String var1) {
      while (var1.startsWith(" ") || var1.startsWith("\t")) {
         var1 = var1.substring(1);
      }

      return var1;
   }

   private String replaceLastSpaces(String var1) {
      while (var1.endsWith(" ") || var1.endsWith("\t")) {
         var1 = var1.substring(0, var1.length() - 1);
      }

      return var1;
   }

   @Generated
   public ConfigFile getFile() {
      return this.file;
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
