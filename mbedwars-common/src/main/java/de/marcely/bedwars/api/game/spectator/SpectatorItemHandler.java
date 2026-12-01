package de.marcely.bedwars.api.game.spectator;

import de.marcely.bedwars.api.GameAPI;
import org.bukkit.plugin.Plugin;

public abstract class SpectatorItemHandler {
   private final String id;
   private final Plugin plugin;

   public SpectatorItemHandler(String var1, Plugin var2) {
      this.id = var1;
      this.plugin = var2;
   }

   public abstract void handleUse(Spectator var1, SpectatorItem var2);

   public abstract boolean isVisible(Spectator var1, SpectatorItem var2);

   public final String getId() {
      return this.id;
   }

   public final Plugin getPlugin() {
      return this.plugin;
   }

   public SpectatorItemHandlerType getType() {
      return SpectatorItemHandlerType.PLUGIN;
   }

   public final boolean isRegistered() {
      SpectatorItemHandler var1 = GameAPI.get().getSpectatorItemHandler(this.getId());
      return var1 == this;
   }
}
