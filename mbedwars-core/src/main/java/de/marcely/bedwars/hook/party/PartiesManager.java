package de.marcely.bedwars.hook.party;

import de.marcely.bedwars.api.arena.AddPlayerCause;
import de.marcely.bedwars.api.arena.AddPlayerIssue;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.KickReason;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerJoinArenaEvent;
import de.marcely.bedwars.api.game.spectator.KickSpectatorReason;
import de.marcely.bedwars.api.game.spectator.SpectateReason;
import de.marcely.bedwars.api.hook.PartiesHook;
import de.marcely.bedwars.api.hook.PartiesHook.Member;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.logging.Level;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;

public final class PartiesManager implements Listener {
   private boolean Bh = false;

   public void register() {
      if (!this.Bh) {
         this.Bh = true;
         Bukkit.getServer().getPluginManager().registerEvents(this, MBedwars.instance);
      }
   }

   @EventHandler(priority = EventPriority.MONITOR)
   public void onPlayerJoinArena(PlayerJoinArenaEvent var1) {
      if (ConfigValue.parties_member_follow_enabled) {
         if (var1.getIssues().isEmpty()) {
            Arena var2 = (Arena)var1.getArena().getNative();
            Player var3 = var1.getPlayer();
            Bukkit.getScheduler()
               .runTaskLater(
                  MBedwars.instance,
                  () -> {
                     if (var2.getPlayersHandler().contains(var3)) {
                        for (PartiesHook var4 : Registry.PARTIES_HOOK.getKeys()) {
                           try {
                              var4.getMember(var3, var2xx -> {
                                 if (var2xx.isPresent()) {
                                    this.handlePartyFollow(var3, (Member)var2xx.get());
                                 }
                              });
                           } catch (Throwable var6) {
                              MBedwars.instance
                                 .getLogger()
                                 .log(
                                    Level.SEVERE,
                                    "Could not call PartiesHook#getMember(...) to " + var4.getManagingPlugin().getDescription().getFullName(),
                                    var6
                                 );
                           }
                        }
                     }
                  },
                  1L
               );
         }
      }
   }

   private void handlePartyFollow(Player var1, Member var2) {
      if (var2.isLeader()) {
         Collection<Member> var3 = (Collection<Member>)var2.getParty().getMembers(false);
         ArrayList var4 = new ArrayList(var3.size());

         for (Member var6 : var3) {
            Player var7 = Bukkit.getPlayer(var6.getUniqueId());
            if (var7 != null) {
               var4.add(var7);
            }
         }

         if (!var4.isEmpty()) {
            Service.synchronizer.runOnMainThread(() -> this.pullMembersToArena(var1, var4));
         }
      } else {
         for (Member var10 : var2.getParty().getLeaders()) {
            Player var11 = Bukkit.getPlayer(var10.getUniqueId());
            if (var11 != null) {
               Service.synchronizer.runOnMainThread(() -> this.followPlayerToArena(var1, var11));
               break;
            }
         }
      }
   }

   protected void followPlayerToArena(Player var1, Player var2) {
      if (var1.isOnline()) {
         PlayerRecord var3 = Service.arenasContainer.getPlayerRecord(var2);
         if (var3 != null) {
            Arena var4 = var3.getArena();
            PlayerRecord var5 = Service.arenasContainer.getPlayerRecord(var1);
            boolean var6 = false;
            boolean var7 = false;
            if (var5 != null) {
               Arena var8 = var5.getArena();
               if (var8 == var4) {
                  if (var8.getStatus() == ArenaStatus.LOBBY) {
                     var5.setTeam(var3.getTeam());
                  }

                  return;
               }

               var8.getPlayersHandler().kickPlayer(var1, KickReason.PARTY_SWITCH_ARENA);
               var6 = true;
            }

            if (var4.getStatus() == ArenaStatus.LOBBY) {
               boolean var10 = Service.spectatorsContainer.kickSpectator(var1, KickSpectatorReason.FOLLOW_PARTY);
               AddPlayerIssue var9 = var4.getPlayersHandler().addPlayer(var1, var3.getTeam(), AddPlayerCause.PARTY_SWITCH_ARENA);
               var7 = var9 == null;
               if (!var6 && var10) {
                  var6 = true;
               }
            } else if (var4.getStatus() == ArenaStatus.RUNNING) {
               Service.spectatorsContainer.addSpectator(var1, var4, SpectateReason.FOLLOW_PARTY);
               var7 = true;
            }

            if (!var7 && var6) {
               Service.teleportationProcessor.teleportToHub(var1);
            }
         }
      }
   }

   protected void pullMembersToArena(Player var1, Collection<Player> var2) {
      if (!var2.isEmpty()) {
         PlayerRecord var3 = Service.arenasContainer.getPlayerRecord(var1);
         if (var3 != null) {
            Arena var4 = var3.getArena();
            Team var5 = var3.getTeam();
            if (var5 == null) {
               Map<Team, Integer> var6 = var2.stream()
                  .map(var1x -> var4.getPlayersHandler().getRecord(var1x))
                  .filter(var0 -> var0 != null && var0.getTeam() != null)
                  .<Team>map(PlayerRecord::getTeam)
                  .collect(Collectors.toMap(var0 -> (Team)var0, var0 -> 1, Integer::sum));
               var5 = var4.getTeamsHandler().getEnabledTeams().stream().min(Comparator.comparingInt(var2x -> var4.getPlayersHandler().getPlayersInTeam(var2x).size() - var6.getOrDefault(var2x, 0))).orElse(null);
               var3.setTeam(var5);
            }

            for (Player var7 : var2) {
               PlayerRecord var8 = Service.arenasContainer.getPlayerRecord(var7);
               if (var8 != null) {
                  Arena var9 = var8.getArena();
                  if (var9 == var4) {
                     if (var9.getStatus() == ArenaStatus.LOBBY) {
                        var8.setTeam(var5);
                     }
                     continue;
                  }

                  var9.getPlayersHandler().kickPlayer(var7, KickReason.PARTY_SWITCH_ARENA);
               }

               if (var4.getStatus() == ArenaStatus.LOBBY) {
                  boolean var12 = Service.spectatorsContainer.kickSpectator(var7, KickSpectatorReason.FOLLOW_PARTY);
                  AddPlayerIssue var10 = var4.getPlayersHandler().addPlayer(var7, var5, AddPlayerCause.PARTY_SWITCH_ARENA);
                  if (var12 && var10 != null) {
                     Service.teleportationProcessor.teleportToHub(var7);
                  }
               } else if (var4.getStatus() == ArenaStatus.RUNNING) {
                  Service.spectatorsContainer.addSpectator(var7, var4, SpectateReason.FOLLOW_PARTY);
               }
            }
         }
      }
   }
}
