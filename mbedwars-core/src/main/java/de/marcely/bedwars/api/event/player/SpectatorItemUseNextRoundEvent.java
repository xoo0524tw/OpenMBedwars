package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.game.spectator.Spectator;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class SpectatorItemUseNextRoundEvent extends PlayerEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Spectator spectator;
   private Collection<RemoteArena> considerations;

   public SpectatorItemUseNextRoundEvent(Spectator var1, Collection<RemoteArena> var2) {
      super(var1.getPlayer());
      this.spectator = var1;
      this.considerations = var2;
   }

   public Spectator getSpectator() {
      return this.spectator;
   }

   public Collection<RemoteArena> getConsiderations() {
      return this.considerations;
   }

   public void setConsiderations(Collection<RemoteArena> var1) {
      Validate.notNull(var1, "considerations");
      this.considerations = new ArrayList<>(var1);
   }

   @Nullable
   public RemoteArena getBestOption() {
      return this.considerations.stream().max(Comparator.comparingInt(RemoteArena::getPlayersCount)).orElse(null);
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
