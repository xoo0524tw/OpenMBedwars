package de.marcely.bedwars.api.event.arena;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.QuitPlayerMemory;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class RoundEndEvent extends Event implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final Team winnerTeam;
   private final Collection<Player> onlineWinners;
   private final Collection<Player> onlineLosers;
   private final Collection<QuitPlayerMemory> offlineWinners;
   private final Collection<QuitPlayerMemory> offlineLosers;

   public RoundEndEvent(
      Arena var1, @Nullable Team var2, Collection<Player> var3, Collection<QuitPlayerMemory> var4, Collection<Player> var5, Collection<QuitPlayerMemory> var6
   ) {
      this.arena = var1;
      this.winnerTeam = var2;
      this.onlineWinners = Collections.unmodifiableCollection(var3);
      this.offlineWinners = Collections.unmodifiableCollection(var4);
      this.onlineLosers = Collections.unmodifiableCollection(var5);
      this.offlineLosers = Collections.unmodifiableCollection(var6);
   }

   public RoundEndEvent(Arena var1, @Nullable Team var2, Map<Player, Team> var3, Collection<QuitPlayerMemory> var4) {
      this(
         var1,
         var2,
         var2 != null
            ? var3.entrySet()
               .stream()
               .filter(var1x -> var1x.getValue() != null && var1x.getValue() == var2)
               .map(var0 -> (Player)var0.getKey())
               .collect(Collectors.toList())
            : Collections.emptyList(),
         var2 != null ? var4.stream().filter(var1x -> var1x.getTeam() == var2).collect(Collectors.toList()) : Collections.emptyList(),
         var2 != null
            ? var3.entrySet()
               .stream()
               .filter(var1x -> var1x.getValue() != null && var1x.getValue() != var2)
               .map(var0 -> (Player)var0.getKey())
               .collect(Collectors.toList())
            : Collections.emptyList(),
         var2 != null ? var4.stream().filter(var1x -> var1x.getTeam() != var2).collect(Collectors.toList()) : Collections.emptyList()
      );
   }

   @Nullable
   public Team getWinnerTeam() {
      return this.winnerTeam;
   }

   public boolean isTie() {
      return this.winnerTeam == null;
   }

   public Collection<Player> getWinners() {
      return this.onlineWinners;
   }

   public Collection<QuitPlayerMemory> getQuitWinners() {
      return this.offlineWinners;
   }

   public Collection<Player> getLosers() {
      return this.onlineLosers;
   }

   public Collection<QuitPlayerMemory> getQuitLosers() {
      return this.offlineLosers;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }

   @Generated
   public Arena getArena() {
      return this.arena;
   }
}
