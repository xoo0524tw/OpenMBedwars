package de.marcely.bedwars.arena.stats;

import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.api.world.hologram.HologramEntity;
import de.marcely.bedwars.libraries.configmanager2.ConfigManager;
import de.marcely.bedwars.libraries.configmanager2.objects.Config;
import de.marcely.bedwars.libraries.configmanager2.objects.Tree;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.hologram.RankingStatueController;
import de.marcely.bedwars.util.StringUtil;

@Deprecated
public final class OldRankingData {
   public static void migrateLegacyRankings() {
      ConfigManager var0 = new ConfigManager(Files.legacyRankingFile, false);
      if (var0.exists()) {
         var0.load();

         for (Tree var2 : var0.getRootTree().getTreeChilds()) {
            Config var3 = var2.getConfigChild("place");
            Config var4 = var2.getConfigChild("w");
            Config var5 = var2.getConfigChild("x");
            Config var6 = var2.getConfigChild("y");
            Config var7 = var2.getConfigChild("z");
            Config var8 = var2.getConfigChild("r");
            if (var3 != null
               && var4 != null
               && var5 != null
               && var6 != null
               && var7 != null
               && var8 != null
               && Bukkit.getWorld(var4.getValue()) != null
               && StringUtil.isDouble(var5.getValue())
               && StringUtil.isDouble(var6.getValue())
               && StringUtil.isDouble(var7.getValue())
               && StringUtil.isDouble(var8.getValue())
               && StringUtil.isInt(var3.getValue())) {
               int var9 = Integer.valueOf(var3.getValue());
               Location var10 = new Location(
                  Bukkit.getWorld(var4.getValue()),
                  Double.valueOf(var5.getValue()),
                  Double.valueOf(var6.getValue()),
                  Double.valueOf(var7.getValue()),
                  (float)Double.valueOf(var8.getValue()).doubleValue(),
                  0.0F
               );
               HologramEntity var11 = ImplWorldStorage.getOrLoad(var10.getWorld()).spawnHologram(HologramControllerType.RANKING_STATUE, var10);
               RankingStatueController var12 = (RankingStatueController)var11.getController();
               var11.setPersistent(true);
               var12.setPlace(var9);
            }
         }

         var0.getFile().delete();
      }
   }
}
