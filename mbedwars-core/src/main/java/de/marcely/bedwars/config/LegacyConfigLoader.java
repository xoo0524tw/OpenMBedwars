package de.marcely.bedwars.config;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

@Deprecated
public final class LegacyConfigLoader {
   private final File file;
   private final List<String> lines = new ArrayList<>();

   public LegacyConfigLoader(File var1) {
      this.file = var1;
   }

   public boolean addLine(String var1) {
      return this.lines.add(var1);
   }

   public List<String> values() {
      return this.lines;
   }

   public void load() {
      this.loadInternal(true);
   }

   private void loadInternal(boolean var1) {
      BufferedReader var2 = null;

      try {
         if (!var1) {
            var2 = new BufferedReader(new InputStreamReader(Files.newInputStream(this.file.toPath())));
         } else {
            var2 = new BufferedReader(new InputStreamReader(Files.newInputStream(this.file.toPath()), StandardCharsets.UTF_8));
         }
      } catch (Exception var6) {
         if (!var1) {
            var6.printStackTrace();
         } else {
            this.loadInternal(false);
         }
      }

      this.clear();
      Object var3 = null;

      try {
         while ((var3 = var2.readLine()) != null) {
            this.lines.add((String)var3);
         }

         var2.close();
      } catch (IOException var5) {
         var5.printStackTrace();
      }
   }

   private void clear() {
      this.lines.clear();
   }

   public boolean exists() {
      return this.file.exists();
   }

   public void deleteFile() {
      this.file.delete();
   }
}
