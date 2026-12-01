package de.marcely.bedwars.storage.local;

import java.io.File;
import java.util.UUID;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.storage.AbstractStorageHandler;
import de.marcely.bedwars.util.Util;

public abstract class AbstractLocalHandler extends AbstractStorageHandler<LocalStorage> {
   public AbstractLocalHandler(LocalStorage var1) {
      super(var1);
   }

   public static File getStatsFile(UUID var0, boolean var1) {
      return new File(Util.getPlayerDataDir(var0, var1), "stats.json");
   }

   public static File getAchievementsFile(UUID var0, boolean var1) {
      return new File(Util.getPlayerDataDir(var0, var1), "achievements.json");
   }

   public static File getPropertiesFile(UUID var0, boolean var1) {
      return new File(Util.getPlayerDataDir(var0, var1), "properties.json");
   }

   @Deprecated
   public static File getLegacyAchievementsFile(UUID var0) {
      return new File(Files.legacyPlayerAchievementsDir, var0.toString() + ".cfg");
   }
}
