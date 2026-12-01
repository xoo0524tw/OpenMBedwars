package de.marcely.bedwars.hook.economy;

import cloud.evaped.nickapi.api.APIManager;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.hook.HookTarget;

public final class NickAPI_Coins extends CoinsHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.Coins_NickAPI;
   }

   @Override
   public void onEnable(Plugin var1) {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void giveCoins(Player var1, CoinsEvent var2) {
      if (ConfigValue.coins_enabled) {
         switch (var2) {
            case WIN:
               this.addCoins(var1, ConfigValue.coins_give_win);
               break;
            case LOSE:
               this.addCoins(var1, ConfigValue.coins_give_lose);
               break;
            case BED_DESTROY:
               this.addCoins(var1, ConfigValue.coins_give_beddestroy);
               break;
            case KILL_PLAYER:
               this.addCoins(var1, ConfigValue.coins_give_killplayer);
               break;
            case KILL_PLAYER_FINAL:
               this.addCoins(var1, ConfigValue.coins_give_killplayer_final);
               break;
            case KILL_PLAYER_LAST_IN_TEAM:
               this.addCoins(var1, ConfigValue.coins_give_killplayer_lastinteam);
         }
      }
   }

   private void addCoins(Player var1, int var2) {
      APIManager.getCoinsAPI().addCoins(var1.getUniqueId(), var2);
   }
}
