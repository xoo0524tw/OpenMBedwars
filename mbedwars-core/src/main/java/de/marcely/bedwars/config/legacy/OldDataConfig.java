package de.marcely.bedwars.config.legacy;

import de.marcely.bedwars.libraries.configmanager2.ConfigManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import de.marcely.bedwars.arena.BaseData;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;

@Deprecated
public final class OldDataConfig {
   public static void migrate() {
      ConfigManager var0 = new ConfigManager(Files.legacyDataFile, false);
      if (var0.exists()) {
         var0.load();
         BaseData.HUB_LOCATION.set(null);
         String var1 = var0.getConfigString("gamedonelocation");
         if (var1 != null) {
            String[] var2 = var1.split("\\,");
            if (var2.length >= 6) {
               String var3 = var2[0];
               Location var4 = new Location(
                  Bukkit.getWorld(var3),
                  Double.parseDouble(var2[1]),
                  Double.parseDouble(var2[2]),
                  Double.parseDouble(var2[3]),
                  Float.parseFloat(var2[4]),
                  Float.parseFloat(var2[5])
               );
               BaseData.HUB_LOCATION.set(var4);
               BaseData.HUB_LOCATION.setWorldName(var3);
            } else {
               Console.warnConfig("Failed to load gamedonelobby: Too few arguments!!", "Data");
            }
         }

         BaseData.save();
         var0.getFile().delete();
      }
   }
}
