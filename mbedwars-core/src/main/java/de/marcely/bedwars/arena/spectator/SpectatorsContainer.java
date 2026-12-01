package de.marcely.bedwars.arena.spectator;

import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.arena.KickReason;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.SpectatorJoinArenaEvent;
import de.marcely.bedwars.api.event.player.SpectatorQuitArenaEvent;
import de.marcely.bedwars.api.game.scoreboard.ScoreboardType;
import de.marcely.bedwars.api.game.spectator.KickSpectatorReason;
import de.marcely.bedwars.api.game.spectator.SpectateReason;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.location.XYZYP;
import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.arena.Arena;

public final class SpectatorsContainer {
   private final Map<Player, Spectator> spectators = new ConcurrentHashMap<>();

   public boolean isSpectating(Player var1) {
      return this.spectators.containsKey(var1);
   }

   @Nullable
   public Spectator getSpectator(Player var1) {
      return this.spectators.get(var1);
   }

   @Nullable
   public Spectator getByEntityId(World var1, int var2) {
      if (Bukkit.isPrimaryThread()) {
         Entity var7 = Version.getHandler().getEntityById(var1, var2);
         return var7 != null && var7.getType() == EntityType.PLAYER ? this.getSpectator((Player)var7) : null;
      }

      for (Arena var4 : Service.arenasContainer.getActiveArenas()) {
         if (var1.equals(var4.getGameWorld())) {
            for (Player var6 : var4.getSpectators()) {
               if (var6.getEntityId() == var2) {
                  return this.spectators.get(var6);
               }
            }
         }
      }

      return null;
   }

   public Collection<Spectator> getAll() {
      return this.spectators.values();
   }

   public Collection<Player> getSpectatingPlayers() {
      return this.spectators.keySet();
   }

   @Nullable
   public Spectator addSpectator(Player var1, Arena var2, SpectateReason var3) {
      return this.addSpectator(var1, var2, var3, null);
   }

   @Nullable
   public Spectator addSpectator(Player var1, Arena var2, SpectateReason var3, @Nullable Instant var4) {
      if (!var1.isOnline()) {
         throw new IllegalStateException("Player is not online");
      }

      Location var5 = var3 != SpectateReason.DEATH ? this.getSpectateLocation(var2, var2.getPlayersHandler().getTeam(var1)) : this.getDeathSpectateLocation(var2, var1);
      if (this.spectators.containsKey(var1)) {
         return null;
      }

      if (var2.getGameWorld() == null) {
         var2.sendWorldProblemHint(var1);
         return null;
      }

      if (var5 == null && var3 != SpectateReason.DEATH) {
         Message.of(Messages.SpectatorAdd_Failed_MissingLocation).send(var1);
         return null;
      }

      if (var3 == SpectateReason.DEATH && !var2.getPlayersHandler().contains(var1)) {
         throw new IllegalArgumentException("Can't use death reason when player isn't ingame");
      }

      Spectator var6 = new Spectator(var1, var2, var3, var4);
      SpectatorJoinArenaEvent var7 = new SpectatorJoinArenaEvent(var6);
      Bukkit.getPluginManager().callEvent(var7);
      if (var7.isCancelled()) {
         return null;
      }

      if (var3 != SpectateReason.DEATH) {
         Arena var8 = Service.arenasContainer.getArenaByPlayer(var1);
         if (var8 != null) {
            var8.getPlayersHandler().kickPlayer(var1, KickReason.SPECTATE);
         }
      }

      if (!var1.isOnline()) {
         Bukkit.getPluginManager().callEvent(new SpectatorQuitArenaEvent(var6, KickSpectatorReason.SERVER_DISCONNECT));
         return null;
      }

      this.spectators.put(var1, var6);
      var2.getSpectators().add(var1);
      if (var3 == SpectateReason.DEATH && var2.isInside(var1.getLocation())) {
         applySpectatorState(var6);
      } else {
         var2.teleport(var1, var5, () -> applySpectatorState(var6));
      }

      if (var3.isDisplayingJoinMessage()) {
         Message.of(Messages.Spectator_Join).withPlaceholder("arena", var2.getDisplayName()).send(var1);
         Message.of(Messages.Spectator_HowToQuit).send(var1);
      }

      return var6;
   }

   public static void applySpectatorState(Spectator var0) {
      if (!var0.isProcessingKick()) {
         Player var1 = var0.getPlayer();
         Arena var2 = var0.getInternalArena();
         SpectateReason var3 = var0.getReason();
         if (var3.isBackingUpInventory()) {
            Service.inventoryDataProvider.backupInventory(var1);
         }

         Service.locatorBarHandler.hideForPlayer(var1);
         BukkitUtil.resetPlayer(var1);
         var0.setupInventory();
         var1.setGameMode(GameMode.SPECTATOR);
         var1.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, BukkitUtil.INFINITE_POTION_DURATION, 0));
         var1.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_DIGGING, BukkitUtil.INFINITE_POTION_DURATION, 1000));
         if (ConfigValue.spectator_nightvision) {
            var1.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, BukkitUtil.INFINITE_POTION_DURATION, 0));
         }

         Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> {
            if (var0.isPresent() && !var0.isProcessingKick()) {
               if (Version.getPlayerVersion(var1).getVersion() <= 16) {
                  Version.getHandler().sendGameModePacket(var1, -1);
               } else {
                  Version.getHandler().sendGameModePacket(var1, 2);
               }

               Version.getHandler().sendPlayerInfoGameMode(var1, Collections.singletonList(var1), GameMode.SURVIVAL);
               var1.setAllowFlight(true);
               var1.setFlying(true);
               var1.setFlySpeed(0.1F);
            }
         }, 2L);
         if (var3 != SpectateReason.DEATH) {
            var2.applyAllTeamColorsToPlayer(var1);
            var2.applyTimeAndWeather(var1, true);
            BukkitUtil.updateTabVisibility(var1, var2, true, true);
            GameAPI.get().getScoreboardHandler().display(var1, var2.getApiArena(), ScoreboardType.SPECTATOR);
         }
      }
   }

   public boolean kickSpectator(Player var1, KickSpectatorReason var2) {
      Spectator var3 = this.spectators.get(var1);
      if (var3 != null && !var3.isProcessingKick()) {
         var3.setProcessingKick(true);
         boolean var4 = true;

         try {
            Arena var5 = var3.getInternalArena();
            var1.removePotionEffect(PotionEffectType.INVISIBILITY);
            var1.removePotionEffect(PotionEffectType.SLOW_DIGGING);
            var1.setAllowFlight(false);
            var1.closeInventory();
            if (var3.getReason() != SpectateReason.DEATH) {
               var1.getActivePotionEffects().forEach(var1x -> var1.removePotionEffect(var1x.getType()));
               var1.setAllowFlight(false);
               var5.applyTimeAndWeather(var1, false);
               var5.clearAllTeamColorsForPlayer(var1);
               BukkitUtil.updateTabVisibility(var1, var5, true, false);
               Service.scoreboardHandler.hide(var1);
               Version.getHandler().sendPlayerInfoGameMode(var1, Collections.singletonList(var1), var1.getGameMode());
               Version.getHandler().sendGameModePacket(var1, var1.getGameMode());
               if (var2.isApplyingStoredInventory()) {
                  Service.inventoryDataProvider.restoreInventory(var1, HubOption.NONE);
               }

               if (var2.isDisplayingLeaveMessage()) {
                  Message.of(Messages.Spectator_Leave).withPlaceholder("arena", var5.getDisplayName()).send(var1);
               }

               if (var2 == KickSpectatorReason.SERVER_DISCONNECT) {
                  var4 = false;
                  Bukkit.getScheduler().runTask(MBedwars.instance, () -> this.finishKick(var3, var2));
               } else if (var2.isTeleportingToHub()) {
                  var4 = false;
                  Service.teleportationProcessor.teleportToHub(var1, true, () -> this.finishKick(var3, var2));
               }
            }
         } finally {
            if (var4) {
               this.finishKick(var3, var2);
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private void finishKick(Spectator var1, KickSpectatorReason var2) {
      Player var3 = var1.getPlayer();
      Service.locatorBarHandler.showForPlayer(var3);
      var1.getInternalArena().getSpectators().remove(var3);
      this.spectators.remove(var3);
      Bukkit.getPluginManager().callEvent(new SpectatorQuitArenaEvent(var1, var2));
   }

   @Nullable
   public Location getDeathSpectateLocation(Arena var1, Player var2) {
      if (ConfigValue.death_spectate_at_death_location) {
         Location var3 = var2.getLocation();
         return !(var3.getY() <= 0.0) && var1.isInside(var3) ? var3 : this.getSpectateLocation(var1, var1.getPlayersHandler().getTeam(var2));
      } else {
         return this.getSpectateLocation(var1, var1.getPlayersHandler().getTeam(var2));
      }
   }

   @Nullable
   public Location getSpectateLocation(Arena var1, @Nullable Team var2) {
      return this.getSpectateLocation(var1, var2, true);
   }

   @Nullable
   public Location getSpectateLocation(Arena var1, @Nullable Team var2, boolean var3) {
      Location var4 = null;
      if (!var1.getRegenerationType().isNormal()) {
         return null;
      }

      if (var1.getSpectatorLocation() != null) {
         var4 = var1.getSpectatorLocation().toLocation(var1.getGameWorld());
         if (var4 != null && !var1.isInside(var4)) {
            var4 = null;
         }
      }

      if (var4 == null) {
         XYZYP var5 = var2 != null ? var1.getTeamsHandler().getSpawnLocation(var2) : null;
         if (var5 == null) {
            var5 = var1.getTeamsHandler().getSpawnLocation((Team)var1.getTeamsHandler().getEnabledTeams().iterator().next());
         }

         if (var5 != null) {
            var4 = var5.toLocation(var1.getGameWorld());
         }
      }

      if (var4 == null) {
         if (var1.getRegenerationType() == RegenerationType.WORLD) {
            var4 = var1.getGameWorld().getSpawnLocation();
         } else if (var1.getRegenerationType() == RegenerationType.REGION) {
            int var8 = (int)((var1.getMaxCorner().getX() - var1.getMinCorner().getX()) / 2.0 + var1.getMinCorner().getX());
            int var6 = (int)((var1.getMaxCorner().getY() - var1.getMinCorner().getY()) / 2.0 + var1.getMinCorner().getY());
            int var7 = (int)((var1.getMaxCorner().getZ() - var1.getMinCorner().getZ()) / 2.0 + var1.getMinCorner().getZ());
            var4 = new Location(var1.getGameWorld(), var8, var6, var7);
         }
      }

      if (var3) {
         var4 = BukkitUtil.findSafeLocation(var4);
      }

      return var4;
   }
}
