package de.marcely.bedwars.arena.handler;

import de.marcely.bedwars.api.arena.AddPlayerCause;
import de.marcely.bedwars.api.arena.AddPlayerIssue;
import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.KickReason;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.event.arena.ArenaVotingPoolUpdateEvent;
import de.marcely.bedwars.api.event.player.PlayerArenaVoteEvent;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import de.marcely.bedwars.api.impl.arena.ImplArena;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.event.ArenaUpdateListener;
import de.marcely.bedwars.gui.hud.BeautifulExpBar;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenaVotingHandler implements de.marcely.bedwars.api.arena.ArenaVotingHandler, ArenaUpdateListener {
   private final Arena arena;
   private final Map<Arena, ArenaVotingHandler.VoteEntry> activePool = new IdentityHashMap<>(0);
   private final Map<Player, ArenaVotingHandler.VoteEntry> playerVotes = new IdentityHashMap<>(0);
   private Arena participatingVotingArena;
   private boolean listeningForUpdates;

   public ArenaVotingHandler(de.marcely.bedwars.arena.Arena var1) {
      this.arena = var1.getApiArena();
   }

   public Arena getArena() {
      return this.arena;
   }

   public Collection<Arena> getActivePool() {
      return Collections.unmodifiableCollection(this.activePool.keySet());
   }

   public Collection<Arena> getTotalPool() {
      return getArenasWithMaxPlayers(this.arena.getMaxPlayers());
   }

   public static Collection<Arena> getArenasWithMaxPlayers(int var0) {
      return Service.arenasContainer
         .getAll()
         .stream()
         .filter(var1 -> var1.getRegenerationType().isNormal() && var1.getMaxPlayers() == var0)
         .map(var0x -> var0x.getApiArena())
         .collect(Collectors.toList());
   }

   public Collection<Player> getVoters(Arena var1) {
      Validate.notNull(var1, "arena");
      ArenaVotingHandler.VoteEntry var2 = this.activePool.get(var1);
      return var2 != null ? Collections.unmodifiableCollection(var2.voters) : null;
   }

   @Nullable
   public Arena getChoice(Player var1) {
      Validate.notNull(var1, "player");
      ArenaVotingHandler.VoteEntry var2 = this.playerVotes.get(var1);
      return var2 != null ? var2.arena : null;
   }

   public boolean setChoice(Player var1, @Nullable Arena var2) {
      if (var2 == null) {
         return this.unsetChoice(var1);
      }

      Validate.notNull(var1, "player");
      Validate.isTrue(this.arena.getPlayers().contains(var1), "player is not in the arena");
      ArenaVotingHandler.VoteEntry var3 = this.activePool.get(var2);
      Validate.isTrue(var3 != null, "arena is not in the active pool");
      ArenaVotingHandler.VoteEntry var4 = this.playerVotes.compute(var1, (var4x, var5) -> {
         PlayerArenaVoteEvent var6 = new PlayerArenaVoteEvent(var1, this.arena, var5 != null ? var5.arena : null, var2);
         Bukkit.getPluginManager().callEvent(var6);
         if (var6.isCancelled()) {
            return (ArenaVotingHandler.VoteEntry)var5;
         }

         if (var5 != null) {
            var5.voters.remove(var1);
         }

         var3.voters.add(var1);
         return var3;
      });
      return var4.arena != var2;
   }

   public boolean unsetChoice(Player var1) {
      Validate.notNull(var1, "player");
      AtomicBoolean var2 = new AtomicBoolean();
      this.playerVotes.computeIfPresent(var1, (var3, var4) -> {
         PlayerArenaVoteEvent var5 = new PlayerArenaVoteEvent(var1, this.arena, var4.arena, null);
         Bukkit.getPluginManager().callEvent(var5);
         if (var5.isCancelled()) {
            return (ArenaVotingHandler.VoteEntry)var4;
         }

         var4.voters.remove(var1);
         var2.set(true);
         return null;
      });
      return var2.get();
   }

   public void onUpdate(de.marcely.bedwars.arena.Arena var1, de.marcely.bedwars.event.ArenaUpdateListener.UpdateType var2) {
      ImplArena var3 = var1.getApiArena();
      if (!this.activePool.containsKey(var3)) {
         if (this.activePool.size() < ConfigValue.arenavoting_maxarenas
            && var2 == de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.STATUS
            && var3.getStatus() == ArenaStatus.LOBBY
            && var3.getRegenerationType().isNormal()
            && var3.getMaxPlayers() == this.arena.getMaxPlayers()) {
            this.updateActivePool();
         }
      } else {
         if (var2 == de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.REMOVE || var2 == de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.STATUS) {
            this.updateActivePool();
         }

         if (var2 == de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.PLAYER_ADD) {
            int var4 = this.arena.getPlayers().size() + var1.getPlayersCount();
            if (var4 > this.arena.getMaxPlayers()) {
               this.updateActivePool();
            }
         }
      }
   }

   public void onPlayerJoin() {
      if (this.activePool.isEmpty()) {
         this.updateActivePool();
      }

      if (!this.listeningForUpdates) {
         this.listeningForUpdates = true;
         Service.arenasContainer.addListener(this);
      }
   }

   public void onPlayerQuit(Player var1) {
      this.unsetChoice(var1);
      if (this.arena.getPlayers().isEmpty()) {
         this.updateActivePool();
         if (this.listeningForUpdates) {
            this.listeningForUpdates = false;
            Service.arenasContainer.removeListener(this);
         }
      }
   }

   public void updateActivePool() {
      if (this.arena.getRegenerationType() == RegenerationType.VOTING) {
         if (this.arena.exists()) {
            int var1 = Math.max(1, ConfigValue.arenavoting_maxarenas);
            boolean var2 = BukkitUtil.hasRegisteredListeners(ArenaVotingPoolUpdateEvent.getHandlerList());
            List<Arena> var4 = Collections.emptyList();
            List<Arena> var3;
            if (this.arena.getPlayers().isEmpty()) {
               var3 = new ArrayList<>(0);
            } else {
               var3 = this.getTotalPool()
                  .stream()
                  .filter(var0 -> var0.getStatus() == ArenaStatus.LOBBY)
                  .filter(var0 -> var0.getPlayers().isEmpty())
                  .filter(var1x -> var1x.getParticipatingVotingPool() == null || var1x.getParticipatingVotingPool() == this.arena)
                  .collect(Collectors.toCollection(ArrayList<Arena>::new));
               Collections.shuffle(var3);
               if (var2) {
                  var4 = Collections.unmodifiableList(new ArrayList(var3));
               }

               if (var3.size() > var1) {
                  Iterator var5 = var3.iterator();

                  while (var5.hasNext()) {
                     if (!this.activePool.containsKey(var5.next())) {
                        var5.remove();
                     }

                     if (var3.size() <= var1) {
                        break;
                     }
                  }

                  if (var3.size() > var1) {
                     var3.removeAll(
                        var3.stream()
                           .filter(var0 -> var0.getDisplayName().equalsIgnoreCase(var0.getDisplayName()))
                           .limit(var3.size() - var1)
                           .collect(Collectors.toList())
                     );
                  }

                  while (var3.size() > var1) {
                     var3.remove(0);
                  }
               }
            }

            if (var2) {
               ArenaVotingPoolUpdateEvent var8 = new ArenaVotingPoolUpdateEvent(this.arena, var1, var4, var3);
               Bukkit.getPluginManager().callEvent(var8);
               var3 = var8.getPool();
            }

            Iterator var9 = this.activePool.values().iterator();

            while (var9.hasNext()) {
               ArenaVotingHandler.VoteEntry var6 = (ArenaVotingHandler.VoteEntry)var9.next();
               if (!var3.contains(var6.arena)) {
                  de.marcely.bedwars.arena.Arena var7 = (de.marcely.bedwars.arena.Arena)var6.arena.getNative();
                  this.playerVotes.keySet().removeAll(var6.voters);
                  var7.getVotingHandler().participatingVotingArena = null;
                  var9.remove();
               }
            }

            for (Arena var11 : var3) {
               de.marcely.bedwars.arena.Arena var12 = (de.marcely.bedwars.arena.Arena)var11.getNative();
               this.activePool.computeIfAbsent(var11, var0 -> new ArenaVotingHandler.VoteEntry(var0, new ArrayList<>()));
               var12.getVotingHandler().participatingVotingArena = this.arena;
            }
         }
      }
   }

   public void concludeVoting() {
      de.marcely.bedwars.arena.Arena var1 = (de.marcely.bedwars.arena.Arena)this.arena.getNative();
      ArrayList<Player> var2 = new ArrayList<>(var1.getPlayersHandler().getAll());
      Runnable var3 = () -> {
         int var1x = (int)(var1.calculateLobbyCountdown() * 1.5);
         var1.setExpBar(new BeautifulExpBar(var1x));
      };
      if (this.activePool.isEmpty()) {
         this.arena.broadcast(Message.of(Messages.ArenaVoting_Recount_NoArenaToVote));
         var3.run();
      } else {
         List<Arena> var4 = this.activePool
            .values()
            .stream()
            .filter(var1x -> var1x.voters.size() == this.activePool.values().stream().max(Comparator.comparingInt(var0 -> var0.voters.size())).get().voters.size())
            .map(var0 -> var0.arena)
            .collect(Collectors.toList());
         var4.removeIf(var1x -> var2.size() < var1x.getMinPlayers());
         if (var4.isEmpty()) {
            this.arena.broadcast(Message.of(Messages.TooLess_Players));
            var3.run();
         } else {
            var4.removeIf(var1x -> var1x.getStatus() != ArenaStatus.LOBBY || var2.size() + var1x.getPlayers().size() > var1x.getMaxPlayers());
            if (var4.isEmpty()) {
               var3.run();
            } else {
               Collections.shuffle(var4);
               Arena var5 = (Arena)var4.get(0);
               this.arena.broadcast(Message.of(Messages.ArenaVoting_End).withPlaceholder("arena", var5.getDisplayName()));

               for (Player var7 : var2) {
                  this.arena.kickPlayer(var7, KickReason.VOTING_SWITCH_ARENA);
                  AddPlayerIssue var8 = var5.addPlayer(var7, null, AddPlayerCause.VOTING_SWITCH_ARENA);
                  if (var8 != null) {
                     Message var9 = (Message)var8.getHintMessage(var5);
                     if (var9 != null) {
                        var9.send(var7);
                     }

                     Service.teleportationProcessor.teleportToHub(var7);
                  }
               }
            }
         }
      }
   }

   @Generated
   public Arena getParticipatingVotingArena() {
      return this.participatingVotingArena;
   }

   public static final class VoteEntry {
      public final Arena arena;
      public final Collection<Player> voters;

      @Generated
      public VoteEntry(Arena var1, Collection<Player> var2) {
         this.arena = var1;
         this.voters = var2;
      }
   }
}
