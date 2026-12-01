package de.marcely.bedwars.api.remote;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.ArenaPersistentStorage;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.arena.RejoinPlayerIssue;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.arena.ArenaIssuesCheckEvent.Issue;
import de.marcely.bedwars.api.event.remote.RemoteArenaPropertiesChangeEvent.Property;
import de.marcely.bedwars.api.game.spectator.SpectateReason;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.ItemStack;

public interface RemoteArena {
   String getName();

   String getRealName();

   String getDisplayName();

   boolean isLocal();

   @Nullable
   Arena getLocal();

   RemoteServer getRemoteServer();

   ArenaStatus getStatus();

   RegenerationType getRegenerationType();

   Collection<? extends RemotePlayer> getRemotePlayers();

   int getPlayersCount();

   int getPlayersPerTeam();

   int getMinPlayers();

   int getMaxPlayers();

   Set<Team> getEnabledTeams();

   String[] getAuthors();

   String getDisplayedAuthors(@Nullable CommandSender var1);

   String getDisplayedAuthors();

   ItemStack getIcon();

   int getSpectatorsCount();

   Set<Issue> getIssues(@Nullable CommandSender var1);

   default Set<Issue> getIssues() {
      return this.getIssues(null);
   }

   @Nullable
   String getGameWorldName();

   boolean isCloned();

   @Nullable
   RemoteArena getCloneParent();

   RemoteArena[] getClones();

   boolean hasCustomMode();

   @Nullable
   String getCustomModeName();

   void addPlayer(AddRemotePlayerInfo var1, @Nullable Consumer<RemotePlayerAddResult> var2);

   @Deprecated
   default void addPlayer(RemotePlayer var1, @Nullable Team var2, @Nullable Consumer<RemotePlayerAddResult> var3) {
      Validate.notNull(var1, "player");
      this.addPlayer(new AddRemotePlayerInfo().addPlayer(var1).setTargetTeam(var2), var3);
   }

   default void addPlayer(RemotePlayer var1, @Nullable Consumer<RemotePlayerAddResult> var2) {
      this.addPlayer(var1, null, var2);
   }

   default void addPlayer(RemotePlayer var1) {
      this.addPlayer(var1, null, null);
   }

   @Deprecated
   default void addPlayer(RemotePlayer var1, @Nullable Team var2) {
      this.addPlayer(var1, var2, null);
   }

   void addSpectator(SpectateRemotePlayerInfo var1, @Nullable Consumer<RemoteSpectatorAddResult> var2);

   @Deprecated
   void addSpectator(RemotePlayer var1, SpectateReason var2, boolean var3, @Nullable Consumer<RemoteSpectatorAddResult> var4);

   @Deprecated
   default void addSpectator(RemotePlayer var1, SpectateReason var2, @Nullable Consumer<RemoteSpectatorAddResult> var3) {
      this.addSpectator(var1, var2, true, var3);
   }

   default void addSpectator(RemotePlayer var1, @Nullable Consumer<RemoteSpectatorAddResult> var2) {
      this.addSpectator(var1, SpectateReason.PLUGIN, true, var2);
   }

   @Deprecated
   default void addSpectator(RemotePlayer var1, boolean var2, @Nullable Consumer<RemoteSpectatorAddResult> var3) {
      this.addSpectator(var1, SpectateReason.PLUGIN, var2, var3);
   }

   @Deprecated
   default void addSpectator(RemotePlayer var1, SpectateReason var2, boolean var3) {
      this.addSpectator(var1, var2, var3, null);
   }

   @Deprecated
   default void addSpectator(RemotePlayer var1, SpectateReason var2) {
      this.addSpectator(var1, var2, true, null);
   }

   default void addSpectator(RemotePlayer var1) {
      this.addSpectator(var1, SpectateReason.PLUGIN, true, null);
   }

   @Deprecated
   default void addSpectator(RemotePlayer var1, boolean var2) {
      this.addSpectator(var1, SpectateReason.PLUGIN, var2, null);
   }

   void teleportHere(RemotePlayer var1, boolean var2, @Nullable Consumer<Boolean> var3);

   @Deprecated
   default void teleportHere(RemotePlayer var1, boolean var2) {
      this.teleportHere(var1, var2, null);
   }

   default void teleportHere(RemotePlayer var1) {
      this.teleportHere(var1, true, null);
   }

   default void teleportHere(RemotePlayer var1, @Nullable Consumer<Boolean> var2) {
      this.teleportHere(var1, true, var2);
   }

   void rejoinPlayer(RejoinRemotePlayerInfo var1, @Nullable Consumer<Optional<RejoinPlayerIssue>> var2);

   void rejoinPlayer(RemotePlayer var1, @Nullable Consumer<Optional<RejoinPlayerIssue>> var2);

   void rejoinPlayer(RemotePlayer var1);

   ArenaPersistentStorage getPersistentStorage();

   void syncProperties(Property... var1);

   boolean exists();
}
