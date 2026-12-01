package de.marcely.bedwars.hook.misc;

import me.MathiasMC.PvPLevels.api.PvPLevelsAPI;
import me.MathiasMC.PvPLevels.api.events.PlayerGetXPEvent;
import me.MathiasMC.PvPLevels.data.PlayerConnect;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.hook.HookTarget;
import de.marcely.bedwars.hook.economy.CoinsEvent;
import de.marcely.bedwars.hook.economy.CoinsHook;

public final class PvPLevels extends CoinsHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.Coins_PvPLevels;
   }

   @Override
   public void onEnable(Plugin var1) {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void giveCoins(Player var1, CoinsEvent var2) {
      if (ConfigValue.pvplevels_enabled) {
         switch (var2) {
            case WIN:
               this.giveXp(var1, ConfigValue.pvplevels_exp_win);
               break;
            case LOSE:
               this.giveXp(var1, ConfigValue.pvplevels_exp_lose);
               break;
            case BED_DESTROY:
               this.giveXp(var1, ConfigValue.pvplevels_exp_beddestroy);
               break;
            case KILL_PLAYER:
               this.giveXp(var1, ConfigValue.pvplevels_exp_killplayer);
               break;
            case KILL_PLAYER_FINAL:
               this.giveXp(var1, ConfigValue.pvplevels_exp_killplayer_final);
               break;
            case KILL_PLAYER_LAST_IN_TEAM:
               this.giveXp(var1, ConfigValue.pvplevels_exp_killplayer_lastinteam);
         }
      }
   }

   private void giveXp(Player var1, long var2) {
      PlayerConnect var4 = PvPLevelsAPI.getInstance().getPlayerConnect(var1.getUniqueId().toString());
      PlayerGetXPEvent var5 = new PlayerGetXPEvent(var1, null, var4, var4.getXp() + var2);
      var5.setKey("get");
      var4.setXpLast(var2);
      var5.setCommands(var5.getDefaultCommands());
      Bukkit.getPluginManager().callEvent(var5);
      if (!var5.isCancelled()) {
         var5.execute();
      }
   }
}
