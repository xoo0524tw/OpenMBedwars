package de.marcely.bedwars.config.game;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.YamlConfigurationDescriptor;
import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.configuration.file.YamlConfiguration;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.util.ColorUtil;

public final class TeamsConfig {
   public static void load() {
      if (!Files.teamsFile.exists()) {
         save();
      } else {
         YamlConfiguration var0 = new YamlConfiguration();

         try {
            BufferedReader var1 = java.nio.file.Files.newBufferedReader(Files.teamsFile.toPath(), StandardCharsets.UTF_8);

            try {
               var0.load(var1);
            } catch (Throwable var10) {
               if (var1 != null) {
                  try {
                     var1.close();
                  } catch (Throwable var9) {
                     var10.addSuppressed(var9);
                  }
               }

               throw var10;
            }

            if (var1 != null) {
               var1.close();
            }
         } catch (Exception var11) {
            var11.printStackTrace();
            return;
         }

         for (String var2 : var0.getKeys(false)) {
            Team var3 = getTeamByConfigKey(var2);
            if (var3 != null && var0.isConfigurationSection(var2)) {
               String var4 = var0.getString(var2 + ".name");
               String var5 = var0.getString(var2 + ".initials");
               String var6 = var0.getString(var2 + ".chat-color");
               String var7 = var0.getString(var2 + ".dye-color");
               if (var4 != null) {
                  var3.setConfigName(var4);
               }

               if (var5 != null) {
                  if (var5.equalsIgnoreCase("autogenerate")) {
                     var3.setEnforcedInitials(null);
                  } else {
                     var3.setEnforcedInitials(var5);
                  }
               }

               if (var6 != null) {
                  ChatColor var8 = ColorUtil.parseBungeeChatColor(var6);
                  if (var8 == null) {
                     Console.warnConfig("Invalid chat-color \"" + var6 + "\" for team \"" + var2 + "\"", "Teams");
                  } else {
                     var3.setBungeeChatColor(var8);
                  }
               }

               if (var7 != null) {
                  DyeColor var13 = ColorUtil.parseDyeColor(var7);
                  if (var13 == null) {
                     Console.warnConfig("Invalid dye-color \"" + var7 + "\" for team \"" + var2 + "\"", "Teams");
                  } else {
                     var3.setDyeColor(var13);
                     var3.setBukkitColor(var13.getColor());
                  }
               }
            } else {
               Console.warnConfig("Skipped team section \"" + var2 + "\" as it is not valid", "Teams");
            }
         }
      }
   }

   public static void save() {
      YamlConfigurationDescriptor var0 = new YamlConfigurationDescriptor();
      var0.addComment("########################");
      var0.addComment("# Visit the wiki page for further info: https://s.marcely.de/mbww17");
      var0.addComment("########################");
      var0.addEmptyLine();

      for (Team var4 : Team.VALUES) {
         String var5 = getConfigKey(var4);
         var0.set(var5 + ".name", var4.getConfigName());
         var0.set(var5 + ".initials", var4.getEnforcedInitials() == null ? "autogenerate" : var4.getEnforcedInitials());
         var0.set(var5 + ".chat-color", var4.getBungeeChatColor().name());
         var0.set(var5 + ".dye-color", var4.getDyeColor().name());
         var0.addEmptyLine();
      }

      var0.addEmptyLine();
      var0.addComment("It is not possible to add custom teams");

      try {
         var0.save(Files.teamsFile);
      } catch (Exception var6) {
         var6.printStackTrace();
      }
   }

   @Nullable
   public static Team getTeamByConfigKey(String var0) {
      String var1 = var0.toLowerCase(Locale.ENGLISH);
      return Arrays.stream(Team.VALUES).filter(var1x -> getConfigKey(var1x).equals(var1)).findFirst().orElse(null);
   }

   public static String getConfigKey(Team var0) {
      return var0.name().toLowerCase(Locale.ENGLISH).replace('_', '-');
   }
}
