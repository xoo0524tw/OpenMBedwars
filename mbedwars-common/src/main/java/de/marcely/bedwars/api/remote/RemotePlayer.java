package de.marcely.bedwars.api.remote;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.time.Instant;
import java.util.UUID;
import net.md_5.bungee.api.chat.BaseComponent;
import org.bukkit.entity.Player;

public interface RemotePlayer {
   String getName();

   UUID getUniqueId();

   void sendMessage(String... var1);

   void sendMessage(BaseComponent... var1);

   RemoteServer getServer();

   @Nullable
   RemoteArena getArena();

   boolean isPlaying();

   boolean isSpectating();

   boolean isOnline();

   boolean isLocal();

   @Nullable
   Player asBukkit();

   void connectTo(String var1);

   default void connectTo(RemoteServer var1) {
      Validate.notNull(var1, "server");
      this.connectTo(var1.getBungeeChannelName());
   }

   void sendToHub();

   Instant getLoginTime();
}
