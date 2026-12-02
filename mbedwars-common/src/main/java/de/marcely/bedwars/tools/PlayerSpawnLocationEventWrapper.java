package de.marcely.bedwars.tools;

import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.Location;
import org.bukkit.event.EventPriority;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;

public interface PlayerSpawnLocationEventWrapper {
   boolean isAsync();

   UUID getPlayerUUID();

   String getPlayerName();

   Location getSpawnLocation();

   void setSpawnLocation(Location var1);

   void sendMessage(String var1);

   static RegisteredListener register(Consumer<PlayerSpawnLocationEventWrapper> var0, Plugin var1) {
      return register(var0, var1, EventPriority.NORMAL);
   }

   static RegisteredListener register(Consumer<PlayerSpawnLocationEventWrapper> var0, Plugin var1, EventPriority var2) {
      Validate.notNull(var0, "handler");
      Validate.notNull(var1, "plugin");
      Validate.notNull(var2, "priority");
      return BedwarsAPILayer.INSTANCE.registerPlayerSpawnLocationEventWrapper(var0, var1, var2);
   }
}
