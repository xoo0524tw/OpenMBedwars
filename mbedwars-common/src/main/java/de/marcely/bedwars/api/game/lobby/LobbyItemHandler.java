package de.marcely.bedwars.api.game.lobby;

import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.arena.Arena;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public abstract class LobbyItemHandler {
   private final String id;
   private final Plugin plugin;

   public LobbyItemHandler(String var1, Plugin var2) {
      this.id = var1;
      this.plugin = var2;
   }

   public abstract void handleUse(Player var1, Arena var2, LobbyItem var3);

   public abstract boolean isVisible(Player var1, Arena var2, LobbyItem var3);

   public final String getId() {
      return this.id;
   }

   public final Plugin getPlugin() {
      return this.plugin;
   }

   public LobbyItemHandlerType getType() {
      return LobbyItemHandlerType.PLUGIN;
   }

   public final boolean isRegistered() {
      LobbyItemHandler var1 = GameAPI.get().getLobbyItemHandler(this.getId());
      return var1 == this;
   }
}
