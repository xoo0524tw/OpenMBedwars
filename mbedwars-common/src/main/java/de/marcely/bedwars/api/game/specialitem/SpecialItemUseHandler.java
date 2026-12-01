package de.marcely.bedwars.api.game.specialitem;

import de.marcely.bedwars.api.event.player.PlayerUseSpecialItemEvent;
import org.bukkit.plugin.Plugin;

public interface SpecialItemUseHandler {
   Plugin getPlugin();

   SpecialItemUseSession openSession(PlayerUseSpecialItemEvent var1);
}
