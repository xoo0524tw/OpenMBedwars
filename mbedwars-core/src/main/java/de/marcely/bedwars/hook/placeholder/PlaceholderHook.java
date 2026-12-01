package de.marcely.bedwars.hook.placeholder;

import de.marcely.bedwars.api.player.PlayerStatSet;
import java.util.Collection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.hook.PluginHook;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.hook.placeholder.stats.GameStatsPlaceholder;
import de.marcely.bedwars.hook.placeholder.stats.StatsPlaceholder;

public abstract class PlaceholderHook extends PluginHook {
   @Override
   public void onEnable(Plugin var1) {
      for (PlayerStatSet var3 : Registry.PLAYER_STAT_SET.getValues()) {
         this.registerPlaceholder(new StatsPlaceholder(var3));
         this.registerPlaceholder(new GameStatsPlaceholder(var3));
         String var4 = StringUtil.replaceFirst(var3.getId(), "bedwars:", "");
         if (!var3.getId().equals(var4)) {
            this.registerPlaceholder(new StatsPlaceholder(var3, var4));
            this.registerPlaceholder(new GameStatsPlaceholder(var3, var4));
         }
      }
   }

   public abstract String replacePlaceholders(Player var1, String var2);

   public abstract void registerPlaceholder(Placeholder var1);

   public abstract void unregisterPlaceholder(Placeholder var1);

   public abstract void unregisterAll();

   public abstract Collection<Placeholder> getPlaceholders();
}
