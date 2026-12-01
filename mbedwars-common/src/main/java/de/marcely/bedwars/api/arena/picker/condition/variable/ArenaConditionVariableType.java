package de.marcely.bedwars.api.arena.picker.condition.variable;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.function.Function;

public enum ArenaConditionVariableType {
   PLAYERS_PER_TEAM(
      ArenaConditionVariableValueNumber.class,
      var0 -> new ArenaConditionVariableValueNumber(var0.getPlayersPerTeam()),
      var0 -> new ArenaConditionVariableValueNumber(var0.getPlayersPerTeam())
   ),
   TEAMS(
      ArenaConditionVariableValueNumber.class,
      var0 -> new ArenaConditionVariableValueNumber(var0.getEnabledTeams().size()),
      var0 -> new ArenaConditionVariableValueNumber(var0.getEnabledTeams().size())
   ),
   MIN_PLAYERS(
      ArenaConditionVariableValueNumber.class,
      var0 -> new ArenaConditionVariableValueNumber(var0.getMinPlayers()),
      var0 -> new ArenaConditionVariableValueNumber(var0.getMinPlayers())
   ),
   MAX_PLAYERS(
      ArenaConditionVariableValueNumber.class,
      var0 -> new ArenaConditionVariableValueNumber(var0.getMaxPlayers()),
      var0 -> new ArenaConditionVariableValueNumber(var0.getMaxPlayers())
   ),
   INGAME_PLAYERS(
      ArenaConditionVariableValueNumber.class,
      var0 -> new ArenaConditionVariableValueNumber(var0.getPlayers().size()),
      var0 -> new ArenaConditionVariableValueNumber(var0.getPlayersCount())
   ),
   REMAINING_SLOTS(ArenaConditionVariableValueNumber.class, var0 -> {
      int var1 = RemoteAPI.get().getReservationsCount(var0);
      int var2 = Math.max(0, var0.getMaxPlayers() - var0.getPlayers().size() - var1);
      return new ArenaConditionVariableValueNumber(var2);
   }, var0 -> new ArenaConditionVariableValueNumber(var0.getMaxPlayers() - var0.getPlayersCount())),
   STATUS(
      ArenaConditionVariableValueNumber.class,
      var0 -> new ArenaConditionVariableValueNumber(var0.getStatus().ordinal() + 1),
      var0 -> new ArenaConditionVariableValueNumber(var0.getStatus().ordinal() + 1)
   ),
   NAME(
      ArenaConditionVariableValueString.class,
      var0 -> new ArenaConditionVariableValueString(var0.getName()),
      var0 -> new ArenaConditionVariableValueString(var0.getName())
   ),
   DISPLAY_NAME(
      ArenaConditionVariableValueString.class,
      var0 -> new ArenaConditionVariableValueString(var0.getDisplayName()),
      var0 -> new ArenaConditionVariableValueString(var0.getDisplayName())
   ),
   TYPE(
      ArenaConditionVariableValueString.class,
      var0 -> new ArenaConditionVariableValueString(var0.getRegenerationType().getId()),
      var0 -> new ArenaConditionVariableValueString(var0.getRegenerationType().getId())
   ),
   GAME_WORLD(
      ArenaConditionVariableValueString.class,
      var0 -> new ArenaConditionVariableValueString(var0.getGameWorldName()),
      var0 -> new ArenaConditionVariableValueString(var0.getGameWorldName())
   ),
   CLONED_ARENA_NAME(
      ArenaConditionVariableValueString.class,
      var0 -> var0.getCloneParent() == null
         ? new ArenaConditionVariableValueString("NOT_CLONED")
         : new ArenaConditionVariableValueString(var0.getCloneParent().getName()),
      var0 -> {
         RemoteArena var1 = var0.getCloneParent();
         return var1 == null ? new ArenaConditionVariableValueString("NOT_CLONED") : new ArenaConditionVariableValueString(var1.getRealName());
      }
   ),
   SERVER_CHANNEL_NAME(ArenaConditionVariableValueString.class, var0 -> {
      String var1 = RemoteAPI.get().getLocalServer().getBungeeChannelName();
      return new ArenaConditionVariableValueString(var1 != null ? var1 : "LOCAL");
   }, var0 -> {
      String var1 = var0.getRemoteServer().getBungeeChannelName();
      return new ArenaConditionVariableValueString(var1 != null ? var1 : "LOCAL");
   }),
   SERVER_PLAYING_ARENAS_COUNT(
      ArenaConditionVariableValueNumber.class,
      var0 -> new ArenaConditionVariableValueNumber(
         (int)RemoteAPI.get().getLocalServer().getArenas().stream().filter(var0x -> var0x.getPlayersCount() >= 1).count()
      ),
      var0 -> new ArenaConditionVariableValueNumber((int)var0.getRemoteServer().getArenas().stream().filter(var0x -> var0x.getPlayersCount() >= 1).count())
   ),
   CUSTOM_MODE(
      ArenaConditionVariableValueString.class,
      var0 -> !var0.hasCustomMode() ? new ArenaConditionVariableValueString("") : new ArenaConditionVariableValueString(var0.getCustomMode().getName()),
      var0 -> !var0.hasCustomMode() ? new ArenaConditionVariableValueString("") : new ArenaConditionVariableValueString(var0.getCustomModeName())
   ),
   PLUGIN;

   public final Class<? extends ArenaConditionVariableValue<?>> valueClass;
   public final Function<Arena, ArenaConditionVariableValue<?>> localFetcher;
   public final Function<RemoteArena, ArenaConditionVariableValue<?>> remoteFetcher;
   public ArenaConditionVariable<?> instance;

   ArenaConditionVariableType(
      Class<? extends ArenaConditionVariableValue<?>> var3,
      Function<Arena, ArenaConditionVariableValue<?>> var4,
      Function<RemoteArena, ArenaConditionVariableValue<?>> var5
   ) {
      this.valueClass = var3;
      this.localFetcher = var4;
      this.remoteFetcher = var5;
   }

   ArenaConditionVariableType() {
      this.valueClass = null;
      this.localFetcher = null;
      this.remoteFetcher = null;
   }

   @Nullable
   public ArenaConditionVariable<?> getInstance() {
      return this.instance;
   }
}
