package de.marcely.bedwars.api.game.specialitem;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.api.event.player.PlayerUseSpecialItemEvent;
import org.bukkit.ChatColor;
import org.bukkit.plugin.Plugin;

public final class DeadSpecialItemUseHandler implements SpecialItemUseHandler {
   public static SpecialItemUseHandler INSTANCE = new DeadSpecialItemUseHandler();

   public Plugin getPlugin() {
      return BedwarsAPI.getPlugin();
   }

   public SpecialItemUseSession openSession(PlayerUseSpecialItemEvent var1) {
      var1.getPlayer().sendMessage(ChatColor.DARK_PURPLE + "No handler has been added yet");
      var1.getPlayer().sendMessage(ChatColor.LIGHT_PURPLE + " Use SpecialItem#setHandler(SpecialItemUseHandler handler) to add one");
      SpecialItemUseSession var2 = new SpecialItemUseSession(var1) {
         @Override
         protected void handleStop() {
         }
      };
      var2.stop();
      return var2;
   }
}
