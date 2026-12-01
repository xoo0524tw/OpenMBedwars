package de.marcely.bedwars.api.remote;

import de.marcely.bedwars.api.arena.AddPlayerCause;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.arena.picker.ArenaPicker;
import de.marcely.bedwars.api.arena.picker.ArenaPickerAPI;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public final class AddRemotePlayerInfo implements Cloneable {
   private List<RemotePlayer> players = new ArrayList<>(2);
   private Team targetTeam = null;
   private boolean autoAssignTeam = false;
   private Collection<RemotePlayer> autoAssignTeamIncludePlayers = Collections.emptyList();
   private boolean fallbackAsSpectator = false;
   private boolean forcefully = false;
   private AddPlayerCause cause = AddPlayerCause.PLUGIN;
   private String fallbackArenaPicker = null;

   public AddRemotePlayerInfo addPlayer(RemotePlayer var1) {
      Validate.notNull(var1, "player");
      this.players.add(var1);
      return this;
   }

   public AddRemotePlayerInfo addPlayers(RemotePlayer... var1) {
      Validate.notNullDeep(var1, "players");

      for (RemotePlayer var5 : var1) {
         this.addPlayer(var5);
      }

      return this;
   }

   public AddRemotePlayerInfo addPlayers(Collection<RemotePlayer> var1) {
      Validate.notNull(var1, "players");
      this.players.addAll(var1);
      return this;
   }

   public Collection<RemotePlayer> getPlayers() {
      return Collections.unmodifiableCollection(this.players);
   }

   public AddRemotePlayerInfo setTargetTeam(@Nullable Team var1) {
      this.targetTeam = var1;
      return this;
   }

   @Nullable
   public Team getTargetTeam() {
      return this.targetTeam;
   }

   public AddRemotePlayerInfo setAutoAssignTeam(boolean var1) {
      this.autoAssignTeam = var1;
      return this;
   }

   public boolean isAutoAssignTeam() {
      return this.autoAssignTeam;
   }

   public AddRemotePlayerInfo setAutoAssignTeamIncludePlayers(Collection<RemotePlayer> var1) {
      this.autoAssignTeamIncludePlayers = var1;
      return this;
   }

   public Collection<RemotePlayer> getAutoAssignTeamIncludePlayers() {
      return this.autoAssignTeamIncludePlayers;
   }

   public AddRemotePlayerInfo setSpectatorFallback(boolean var1) {
      this.fallbackAsSpectator = var1;
      return this;
   }

   public boolean isSpectatorFallbackActive() {
      return this.fallbackAsSpectator;
   }

   public AddRemotePlayerInfo setCause(AddPlayerCause var1) {
      Validate.notNull(var1, "cause");
      this.cause = var1;
      return this;
   }

   public AddPlayerCause getCause() {
      return this.cause;
   }

   public AddRemotePlayerInfo setForcefully(boolean var1) {
      this.forcefully = var1;
      return this;
   }

   public boolean isForcefully() {
      return this.forcefully;
   }

   public AddRemotePlayerInfo setFallbackArenaPicker(@Nullable String var1) {
      this.fallbackArenaPicker = var1;
      return this;
   }

   @Nullable
   public String getFallbackArenaPicker() {
      return this.fallbackArenaPicker;
   }

   public ArenaPicker parseAndFitFallbackArenaPicker(int var1) {
      if (this.fallbackArenaPicker == null) {
         throw new IllegalStateException("There is no fallback arena picker");
      }

      try {
         ArenaPicker var2 = ArenaPickerAPI.get().parsePicker(this.fallbackArenaPicker);
         return var1 <= 0 ? var2 : var2.asSlotsComparator(var1);
      } catch (Throwable var3) {
         throw sneakyThrow(var3);
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException sneakyThrow(Throwable e) throws E {
      throw (E)e;
   }

   public AddRemotePlayerInfo clone() {
      try {
         AddRemotePlayerInfo var1 = (AddRemotePlayerInfo)super.clone();
         var1.players = new ArrayList<>(this.players);
         return var1;
      } catch (CloneNotSupportedException var2) {
         var2.printStackTrace();
         return null;
      }
   }
}
