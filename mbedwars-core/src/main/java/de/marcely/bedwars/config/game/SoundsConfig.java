package de.marcely.bedwars.config.game;

import de.marcely.bedwars.config.Sounds.SoundEntry;
import de.marcely.bedwars.tools.VarSound;
import de.marcely.bedwars.tools.YamlConfigurationDescriptor;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import de.marcely.bedwars.config.legacy.OldSoundsConfig;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.config.Sounds;

public final class SoundsConfig {
   public static void load() {
      if (!Files.soundsFile.exists()) {
         if (Files.legacySoundsFile.exists()) {
            OldSoundsConfig.migrate();
         }

         save();
      } else {
         YamlConfiguration var0 = new YamlConfiguration();

         try {
            BufferedReader var1 = java.nio.file.Files.newBufferedReader(Files.soundsFile.toPath(), StandardCharsets.UTF_8);

            try {
               var0.load(var1);
            } catch (Throwable var7) {
               if (var1 != null) {
                  try {
                     var1.close();
                  } catch (Throwable var6) {
                     var7.addSuppressed(var6);
                  }
               }

               throw var7;
            }

            if (var1 != null) {
               var1.close();
            }
         } catch (Exception var9) {
            var9.printStackTrace();
            return;
         }

         boolean var10 = false;

         for (SoundEntry var3 : Sounds.getAll()) {
            ConfigurationSection var4 = var0.getConfigurationSection(var3.getId());
            if (var4 == null) {
               var10 = true;
            } else {
               try {
                  var3.getSetter().accept(VarSound.parse(var4));
               } catch (RuntimeException var8) {
                  if (var8.getMessage() == null) {
                     var8.printStackTrace();
                     return;
                  }

                  Console.warnConfig("Failed to load sound \"" + var3.getId() + "\": " + var8.getMessage(), "Sounds");
               }
            }
         }

         if (var10) {
            save();
         }
      }
   }

   public static void save() {
      YamlConfigurationDescriptor var0 = new YamlConfigurationDescriptor();
      var0.addComment("########################");
      var0.addComment("# Visit the wiki page for further info: https://s.marcely.de/mbww16");
      var0.addComment("########################");
      var0.addEmptyLine();

      for (SoundEntry var2 : Sounds.getAll()) {
         var0.set(var2.getId(), var2.getSound().serializeAsConfig());
         var0.addEmptyLine();
      }

      try {
         BufferedWriter var7 = java.nio.file.Files.newBufferedWriter(Files.soundsFile.toPath(), StandardCharsets.UTF_8);

         try {
            var7.write(var0.saveToString());
         } catch (Throwable var5) {
            if (var7 != null) {
               try {
                  var7.close();
               } catch (Throwable var4) {
                  var5.addSuppressed(var4);
               }
            }

            throw var5;
         }

         if (var7 != null) {
            var7.close();
         }
      } catch (IOException var6) {
         var6.printStackTrace();
      }
   }
}
