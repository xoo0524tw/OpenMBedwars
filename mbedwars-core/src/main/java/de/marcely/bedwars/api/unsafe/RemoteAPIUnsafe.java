package de.marcely.bedwars.api.unsafe;

import de.marcely.bedwars.api.arena.RejoinPlayerIssue;
import de.marcely.bedwars.api.remote.AddRemotePlayerInfo;
import de.marcely.bedwars.api.remote.RejoinRemotePlayerInfo;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.api.remote.RemotePlayer;
import de.marcely.bedwars.api.remote.RemotePlayerAddResult;
import de.marcely.bedwars.api.remote.RemoteSpectatorAddResult;
import de.marcely.bedwars.api.remote.SpectateRemotePlayerInfo;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Optional;
import java.util.function.Consumer;

@Deprecated
public interface RemoteAPIUnsafe {
   void addPlayerToArena(AddRemotePlayerInfo var1, RemoteArena var2, @Nullable Consumer<RemotePlayerAddResult> var3);

   void addSpectatorToArena(SpectateRemotePlayerInfo var1, RemoteArena var2, @Nullable Consumer<RemoteSpectatorAddResult> var3);

   void teleportPlayerToArena(RemotePlayer var1, RemoteArena var2, boolean var3, @Nullable Consumer<Boolean> var4);

   void rejoinPlayer(RejoinRemotePlayerInfo var1, RemoteArena var2, @Nullable Consumer<Optional<RejoinPlayerIssue>> var3);
}
