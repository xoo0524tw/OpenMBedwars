package de.marcely.bedwars.hook.placeholder.player;

import java.util.Optional;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.stats.PlayerAchievements;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.placeholder.Placeholder;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;

public final class PlayerAchievementsEarnedCountPlaceholder extends Placeholder {
   public PlayerAchievementsEarnedCountPlaceholder() {
      super("achievements-earned-count");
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
      Optional var3 = Service.playerAchievementsStorage.getCached(var2);
      if (!var3.isPresent()) {
         Service.playerAchievementsStorage.getOrLoad(var2, var0 -> {});
         String var4 = Message.of(Messages.PlaceholderAPI_Stats_Loading).done(var1);
         return var4.isEmpty() ? null : var4;
      } else {
         return StringUtil.formatNumber(((PlayerAchievements)var3.get()).getEarnedIds().size());
      }
   }
}
