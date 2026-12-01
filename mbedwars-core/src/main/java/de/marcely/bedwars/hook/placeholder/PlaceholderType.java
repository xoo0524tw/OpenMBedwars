package de.marcely.bedwars.hook.placeholder;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Arrays;
import java.util.function.Function;
import java.util.function.Supplier;
import lombok.Generated;
import de.marcely.bedwars.hook.placeholder.player.PlayerAchievementsEarnedCountPlaceholder;
import de.marcely.bedwars.hook.placeholder.player.PlayerActivityPlaceholder;
import de.marcely.bedwars.hook.placeholder.player.PlayerArenaCountdownPlaceholder;
import de.marcely.bedwars.hook.placeholder.player.PlayerArenaCurrentTeamColorPlaceholder;
import de.marcely.bedwars.hook.placeholder.player.PlayerArenaCurrentTeamInitialsPlaceholder;
import de.marcely.bedwars.hook.placeholder.player.PlayerArenaCurrentTeamPlaceholder;
import de.marcely.bedwars.hook.placeholder.player.PlayerArenaNamePlaceholder;
import de.marcely.bedwars.hook.placeholder.player.PlayerArenaRunningTimePlaceholder;
import de.marcely.bedwars.hook.placeholder.player.PlayerArenaTeamXSizePlaceholder;
import de.marcely.bedwars.hook.placeholder.player.PlayerArenaTeamXStatusPlaceholder;
import de.marcely.bedwars.hook.placeholder.arena.ArenaAuthorsPlaceholder;
import de.marcely.bedwars.hook.placeholder.arena.ArenaDisplayNamePlaceholder;
import de.marcely.bedwars.hook.placeholder.arena.ArenaMaxPlayersPlaceholder;
import de.marcely.bedwars.hook.placeholder.arena.ArenaMinPlayersPlaceholder;
import de.marcely.bedwars.hook.placeholder.arena.ArenaPlayersPlaceholder;
import de.marcely.bedwars.hook.placeholder.arena.ArenaStatusPlaceholder;
import de.marcely.bedwars.hook.placeholder.arena.ArenaTeamSizePlaceholder;
import de.marcely.bedwars.hook.placeholder.arena.ArenaTeamsPlaceholder;

public enum PlaceholderType {
   Arena_DisplayName(ArenaDisplayNamePlaceholder::new, true),
   Arena_Authors(ArenaAuthorsPlaceholder::new, true),
   Arena_Players(ArenaPlayersPlaceholder::new, true),
   Arena_MaxPlayers(ArenaMaxPlayersPlaceholder::new, true),
   Arena_MinPlayers(ArenaMinPlayersPlaceholder::new, true),
   Arena_Status(ArenaStatusPlaceholder::new, true),
   Arena_Teams(ArenaTeamsPlaceholder::new, true),
   Arena_TeamSize(ArenaTeamSizePlaceholder::new, true),
   PlayerArena_Name(PlayerArenaNamePlaceholder::new),
   PlayerArena_DisplayName(ArenaDisplayNamePlaceholder::new, false),
   PlayerArena_Authors(ArenaAuthorsPlaceholder::new, false),
   PlayerArena_Countdown(PlayerArenaCountdownPlaceholder::new),
   PlayerArena_Players(ArenaPlayersPlaceholder::new, false),
   PlayerArena_RunningTime(PlayerArenaRunningTimePlaceholder::new),
   PlayerArena_MaxPlayers(ArenaMaxPlayersPlaceholder::new, false),
   PlayerArena_MinPlayers(ArenaMinPlayersPlaceholder::new, false),
   PlayerArena_Status(ArenaStatusPlaceholder::new, false),
   PlayerArena_Teams(ArenaTeamsPlaceholder::new, false),
   PlayerArena_TeamSize(ArenaTeamSizePlaceholder::new, false),
   PlayerArena_Current_Team(PlayerArenaCurrentTeamPlaceholder::new),
   PlayerArena_Current_TeamColor(PlayerArenaCurrentTeamColorPlaceholder::new),
   PlayerArena_Current_TeamInitials(PlayerArenaCurrentTeamInitialsPlaceholder::new),
   PlayerArena_Team_X_Size(PlaceholderType.PlaceholderArraySupplier.perTeam(PlayerArenaTeamXSizePlaceholder::new)),
   PlayerArena_Team_X_Status(PlaceholderType.PlaceholderArraySupplier.perTeam(PlayerArenaTeamXStatusPlaceholder::new)),
   Player_Activity(PlayerActivityPlaceholder::new),
   Player_Achievements_EarnedCount(PlayerAchievementsEarnedCountPlaceholder::new),
   PlayerPickerPlaceholder,
   Stats,
   GameStats;

   private final Function<RemoteArena, Placeholder[]> Da;
   private final boolean Db;
   private final boolean Dc;

   PlaceholderType() {
      this.Da = null;
      this.Db = false;
      this.Dc = false;
   }

   PlaceholderType(Supplier<Placeholder> var3) {
      this.Da = var1x -> new Placeholder[]{(Placeholder)var3.get()};
      this.Db = true;
      this.Dc = false;
   }

   PlaceholderType(PlaceholderType.PlaceholderArraySupplier<Placeholder> var3) {
      this.Da = var1x -> (Placeholder[])var3.get();
      this.Db = true;
      this.Dc = false;
   }

   PlaceholderType(Function<RemoteArena, Placeholder> var3, boolean var4) {
      this.Da = var1x -> new Placeholder[]{(Placeholder)var3.apply(var1x)};
      this.Db = !var4;
      this.Dc = var4;
   }

   @Nullable
   public Placeholder[] createPlaceholders(@Nullable RemoteArena var1) {
      return this.Da.apply(var1);
   }

   @Generated
   public boolean isGlobal() {
      return this.Db;
   }

   @Generated
   public boolean isPerArena() {
      return this.Dc;
   }

   public interface PlaceholderArraySupplier<T> {
      T[] get();

      static PlaceholderType.PlaceholderArraySupplier perTeam(Function<Team, Placeholder> var0) {
         return () -> Arrays.stream(Team.VALUES).map(var0).toArray(Placeholder[]::new);
      }
   }
}
