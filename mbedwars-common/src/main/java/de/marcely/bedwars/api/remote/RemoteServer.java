package de.marcely.bedwars.api.remote;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collection;

public interface RemoteServer {
   Collection<? extends RemoteArena> getArenas();

   boolean isLocal();

   boolean isOnline();

   @Nullable
   String getBungeeChannelName();

   boolean isHub();

   int getMinecraftVersion();

   int getMinecraftPatchVersion();

   int getPlayersCount();

   Collection<? extends RemotePlayer> getPlayers();

   int getMaxPlayersCount();

   int getAPIVersion();

   String getPluginVersion();

   void executeBedwarsCommand(RemotePlayer var1, String var2, String[] var3);

   void executeBedwarsCommandAsConsole(String var1, String[] var2);

   void sendConsoleMessage(String... var1);

   void sendCustomMessage(String var1, byte[] var2);

   @Nullable
   RemoteArena getArenaByExactRealName(String var1);
}
