package de.marcely.bedwars.event.player;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.tools.PlayerSpawnLocationEventWrapper;
import java.util.function.Consumer;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.event.EventPriority;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;

public final class PlayerSpawnLocation implements Consumer<PlayerSpawnLocationEventWrapper> {
   private static final EventPriority EVENT_PRIORITY = EventPriority.HIGH;

   public void onPlayerSpawnLocation(PlayerSpawnLocationEventWrapper var1) {
      if (ConfigValue.autojoin_enabled && !ConfigValue.autojoin_only_send_back) {
         Arena var2 = Service.arenasContainer.resolveLocalArena(ConfigValue.autojoin_arena);
         if (var2 != null) {
            ArenaStatus var3 = var2.getStatus();
            if (var3 == ArenaStatus.LOBBY) {
               Location var4 = var2.getLobbyLocation().getIfLoaded();
               if (var4 != null) {
                  var1.setSpawnLocation(var4);
               } else {
                  var1.sendMessage(ChatColor.RED + "Failed to spawn you at the lobby as the world got unloaded. Please contact an admin.");
               }
            } else if (var3 == ArenaStatus.RUNNING) {
               Location var5 = Service.spectatorsContainer.getSpectateLocation(var2, null, !var1.isAsync());
               if (var5 != null) {
                  var1.setSpawnLocation(var5);
               }
            }
         }
      }
   }

   public static void register(Plugin var0) {
      PlayerSpawnLocationEventWrapper.register(new PlayerSpawnLocation(), var0, EVENT_PRIORITY);
   }

   @Override
   public void accept(PlayerSpawnLocationEventWrapper var1) {
      this.onPlayerSpawnLocation(var1);
   }
}
