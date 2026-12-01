package de.marcely.bedwars.storage;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.game.location.XYZW;
import de.marcely.bedwars.libraries.configmanager2.ConfigManager;
import de.marcely.bedwars.libraries.configmanager2.objects.Config;
import de.marcely.bedwars.libraries.configmanager2.objects.Tree;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.util.HashMap;
import java.util.Map;

@Deprecated
public class LegacySignsLoader {
   @Nullable
   public static Map<XYZW, String> loadLegacySigns() {
      File var0 = getLegacySignsFile();
      if (!var0.exists()) {
         return null;
      }

      try {
         ObjectInputStream var1 = new ObjectInputStream(new FileInputStream(var0));
         Map var2 = (Map)var1.readObject();
         var1.close();
         var0.delete();
         return var2;
      } catch (Exception var3) {
         var3.printStackTrace();
         return null;
      }
   }

   @Nullable
   public static Map<XYZW, Integer> loadLegacyStatsSigns() {
      try {
         ConfigManager var0 = new ConfigManager(getLegacyStatsSignsFile(), false);
         if (!var0.exists()) {
            return null;
         }

         HashMap var1 = new HashMap();
         var0.load();

         for (Tree var3 : var0.getRootTree().getTreeChilds()) {
            Config var4 = var3.getConfigChild("place");
            Config var5 = var3.getConfigChild("w");
            Config var6 = var3.getConfigChild("x");
            Config var7 = var3.getConfigChild("y");
            Config var8 = var3.getConfigChild("z");
            var1.put(
               new XYZW(var5.getValue(), Double.parseDouble(var6.getValue()), Double.parseDouble(var7.getValue()), Double.parseDouble(var8.getValue())),
               Integer.parseInt(var4.getValue())
            );
         }

         getLegacyStatsSignsFile().delete();
         return var1;
      } catch (Exception var9) {
         var9.printStackTrace();
         return null;
      }
   }

   private static File getLegacySignsFile() {
      return new File(BedwarsAPI.getPlugin().getDataFolder(), "data/signs.cfg");
   }

   private static File getLegacyStatsSignsFile() {
      return new File(BedwarsAPI.getPlugin().getDataFolder(), "data/stats-sign.cfg");
   }
}
