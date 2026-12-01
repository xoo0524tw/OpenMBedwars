package de.marcely.bedwars.hook.economy;

import ch.dkrieger.coinsystem.core.CoinSystem;
import ch.dkrieger.coinsystem.core.player.CoinPlayer;
import java.util.Collection;
import java.util.function.BiConsumer;
import net.pretronic.dkcoins.api.currency.Currency;
import net.pretronic.dkcoins.api.user.DKCoinsUser;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.hook.HookTarget;

public final class DKCoins extends CoinsHook {
   private BiConsumer<Player, Integer> Bq = null;

   @Override
   public HookTarget getTarget() {
      return HookTarget.Coins_DKCoins;
   }

   @Override
   public void onEnable(Plugin var1) {
      if (var1.getDescription().getVersion().contains("McNative loader")) {
         this.Bq = new DKCoins.McNativeCoinGiver();
      } else {
         this.Bq = new DKCoins.LegacyCoinGiver();
      }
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
      this.Bq.accept(var1, var2);
   }

   public static final class LegacyCoinGiver implements BiConsumer<Player, Integer> {
      private LegacyCoinGiver() {
      }

      public void addCoins(Player var1, Integer var2) {
         CoinPlayer var3 = CoinSystem.getInstance().getPlayerManager().getPlayer(var1.getUniqueId());
         var3.addCoins(var2.intValue());
      }

      @Override
      public void accept(Player var1, Integer var2) {
         this.addCoins(var1, var2);
      }
   }

   public static final class McNativeCoinGiver implements BiConsumer<Player, Integer> {
      private McNativeCoinGiver() {
      }

      public void addCoins(Player var1, Integer var2) {
         DKCoinsUser var3 = net.pretronic.dkcoins.api.DKCoins.getInstance().getUserManager().getUser(var1.getUniqueId());
         Collection var4 = net.pretronic.dkcoins.api.DKCoins.getInstance().getCurrencyManager().getCurrencies();
         if (!var4.isEmpty()) {
            var3.getDefaultAccount().addCredit((Currency)var4.iterator().next(), var2.intValue());
         }
      }

      @Override
      public void accept(Player var1, Integer var2) {
         this.addCoins(var1, var2);
      }
   }
}
