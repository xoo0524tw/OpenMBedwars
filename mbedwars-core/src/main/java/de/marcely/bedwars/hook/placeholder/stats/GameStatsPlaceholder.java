package de.marcely.bedwars.hook.placeholder.stats;

import de.marcely.bedwars.api.player.PlayerStatSet;
import java.util.Optional;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.stats.PlayerStats;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.hook.placeholder.Placeholder;

public final class GameStatsPlaceholder extends Placeholder {
   public final PlayerStatSet Df;

   public GameStatsPlaceholder(PlayerStatSet var1) {
      this(var1, var1.getId());
   }

   public GameStatsPlaceholder(PlayerStatSet var1, String var2) {
      super("gamestats-" + var2);
      this.Df = var1;
   }

   @Override
   public boolean requiresPlayer() {
      return true;
   }

   @Override
   public String resolve(Player var1) {
      return this.resolveRelational(var1, var1);
   }

   @Override
   public String resolveRelational(Player var1, Player var2) {
      Optional var3 = Service.playerStatsStorage.getCached(var2);
      if (!var3.isPresent()) {
         Service.playerStatsStorage.getOrLoad(var2, var0 -> {});
         String var4 = Message.of(Messages.PlaceholderAPI_Stats_Loading).done(var1);
         return var4.isEmpty() ? null : var4;
      } else {
         return this.Df.getDisplayedValue(((PlayerStats)var3.get()).getInternalGameStats());
      }
   }
}
