package de.marcely.bedwars.hook.economy;

import de.marcely.bedwars.api.hook.HookCategory;
import org.bukkit.entity.Player;
import de.marcely.bedwars.hook.PluginHook;

public abstract class CoinsHook extends PluginHook {
   public abstract void giveCoins(Player var1, CoinsEvent var2);

   @Override
   public HookCategory getCategory() {
      return HookCategory.CURRENCY;
   }
}
