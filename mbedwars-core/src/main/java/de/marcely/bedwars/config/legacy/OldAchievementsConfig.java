package de.marcely.bedwars.config.legacy;

import de.marcely.bedwars.achievements.Achievement;
import de.marcely.bedwars.libraries.configmanager2.ConfigManager;
import de.marcely.bedwars.libraries.configmanager2.objects.Config;
import de.marcely.bedwars.core.Files;

@Deprecated
public final class OldAchievementsConfig {
   private static final ConfigManager CONFIG_MANAGER = new ConfigManager(Files.legacyAchievementsFile, false);

   public static void migrate() {
      if (CONFIG_MANAGER.exists()) {
         CONFIG_MANAGER.load();
         if (!CONFIG_MANAGER.getRootTree().getChilds().isEmpty()) {
            for (Config var1 : CONFIG_MANAGER.getRootTree().getConfigChilds()) {
               String var2 = var1.getName().replace("-enabled", "");
               Achievement var3 = Achievement.fromId(var2);
               if (var3 != null && var3.getModern() != null) {
                  var3.getModern().setEnabled(var1.getValue().equalsIgnoreCase("true"));
               }
            }
         }

         CONFIG_MANAGER.getFile().delete();
      }
   }
}
