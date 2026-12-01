package de.marcely.bedwars.hologram;

import de.marcely.bedwars.api.world.hologram.skin.HolographicHologramSkin.PlayerSpecificLinesSupplier;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.bukkit.entity.Player;
import de.marcely.bedwars.config.game.HologramLinesConfig;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.hook.placeholder.stats.PlaceholderReplacerStats;
import de.marcely.bedwars.message.Message;

public final class StatsHologram {
   public static final PlayerSpecificLinesSupplier LINES_SUPPLIER = StatsHologram::supplyLines;

   private static void supplyLines(Player var0, Consumer<List<String>> var1) {
      Service.playerStatsStorage.getOrLoad(var0, var2 -> {
         ArrayList var3 = new ArrayList(HologramLinesConfig.STATS_HOLOGRAM_LINES.size());

         for (Message var5 : HologramLinesConfig.STATS_HOLOGRAM_LINES) {
            var5 = var5.withPlaceholder("player", var0.getName()).withPlaceholder("uuid", "" + var0.getUniqueId()).withPlaceholder("world", var0.getWorld().getName());
            var3.add(PlaceholderReplacer.of(var5.done(var0, false)).fallback(PlaceholderReplacerStats.createReplacer(var2)).done());
         }

         var1.accept(var3);
      });
   }
}
