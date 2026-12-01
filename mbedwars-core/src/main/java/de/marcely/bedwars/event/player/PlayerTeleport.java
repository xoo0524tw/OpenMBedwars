package de.marcely.bedwars.event.player;

import de.marcely.bedwars.api.Permissions;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.KickReason;
import de.marcely.bedwars.api.event.player.PlayerTeleportOutOfArenaEvent;
import de.marcely.bedwars.api.game.spectator.KickSpectatorReason;
import de.marcely.bedwars.tools.VarSound;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spectator.Spectator;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;

public final class PlayerTeleport implements Listener {
   private static final Set<TeleportCause> ARENA_BOUND_TELEPORT_CAUSES = Arrays.stream(TeleportCause.values())
      .filter(
         var0 -> var0 == TeleportCause.UNKNOWN
            || var0 == TeleportCause.ENDER_PEARL
            || var0.name().equals("CHORUS_FRUIT")
            || var0.name().equals("DISMOUNT")
            || var0.name().equals("EXIT_BED")
      )
      .collect(Collectors.toCollection(() -> EnumSet.noneOf(TeleportCause.class)));
   private static final VarSound ENDER_PEARL_SOUND = Version.getInfo().isOlderThan(Version.R3_20) ? VarSound.from(BukkitUtil.parseSound("ENTITY_ENDERMAN_TELEPORT")) : null;

   @EventHandler
   public void onPlayerTeleport(PlayerTeleportEvent var1) {
      Player var2 = var1.getPlayer();
      Location var3 = var1.getTo();
      TeleportCause var4 = var1.getCause();
      Arena var5 = Service.arenasContainer.getArenaByPlayer(var2);
      boolean var6 = var5 != null;
      boolean var7 = false;
      if (var4 == TeleportCause.PLUGIN) {
         byte var8 = Service.teleportationProcessor.consumePendingTeleport(var2, var3);
         if (var8 >= 2) {
            var7 = var8 == 6;
         } else if (var8 == 1) {
            var1.setCancelled(true);
            return;
         }
      }

      Spectator var10 = Service.spectatorsContainer.getSpectator(var2);
      if (var10 != null && !var10.isProcessingKick()) {
         boolean var9 = this.handleSpectatorTeleport(var10, var6, var7, var1);
         if (var9) {
            return;
         }
      }

      if (var6) {
         this.handleArenaTeleport(var5, var7, var1);
      } else {
         if (!var7) {
            Arena var11 = Service.arenasContainer.getArenaAt(var3);
            if (var11 != null && !Permissions.TELEPORT_INSIDE_ARENA.has(var2)) {
               var1.setCancelled(true);
            }
         }
      }
   }

   private void handleArenaTeleport(Arena var1, boolean var2, PlayerTeleportEvent var3) {
      Player var4 = var3.getPlayer();
      Location var5 = var3.getFrom();
      Location var6 = var3.getTo();
      TeleportCause var7 = var3.getCause();
      boolean var8 = var1.getStatus() == ArenaStatus.RUNNING || var1.getStatus() == ArenaStatus.END_LOBBY && !ConfigValue.endlobby_tptolobby;
      if (var8 && ARENA_BOUND_TELEPORT_CAUSES.contains(var7)) {
         if (!var1.isInside(var6)) {
            var3.setCancelled(true);
         } else {
            if (var7 == TeleportCause.ENDER_PEARL && ENDER_PEARL_SOUND != null) {
               Bukkit.getScheduler().runTask(MBedwars.instance, () -> {
                  if (!var3.isCancelled()) {
                     ENDER_PEARL_SOUND.play(var6);
                  }
               });
            }
         }
      } else if (!var2) {
         boolean var9 = !var6.getWorld().equals(var1.getGameWorld());
         boolean var10 = !var5.getWorld().equals(var6.getWorld());
         boolean var11 = var9 || var10 || var5.distanceSquared(var6) >= 144.0;
         if (var11) {
            PlayerTeleportOutOfArenaEvent var12 = new PlayerTeleportOutOfArenaEvent(var4, var1.getApiArena(), var5, var6, var7);
            Bukkit.getPluginManager().callEvent(var12);
            if (!var12.isCancelled()) {
               boolean var13 = var8 ? ConfigValue.kick_outofarena : ConfigValue.kick_outofarena_lobby;
               boolean var14 = !var9 && Permissions.ADMIN.has(var4);
               if (var13 && !var14) {
                  var1.getPlayersHandler().kickPlayer(var4, KickReason.TELEPORT);
               }
            }
         }
      }
   }

   private boolean handleSpectatorTeleport(Spectator var1, boolean var2, boolean var3, PlayerTeleportEvent var4) {
      if (var3) {
         return false;
      }

      Player var5 = var4.getPlayer();
      Arena var6 = (Arena)var1.getArena().getNative();
      Location var7 = var4.getTo();
      TeleportCause var8 = var4.getCause();
      if (var8 == TeleportCause.SPECTATE) {
         if (!ConfigValue.spectator_permit_other_player_view) {
            var4.setCancelled(true);
            var5.setSpectatorTarget(null);
         }

         return true;
      } else {
         if (var8 == TeleportCause.UNKNOWN) {
            return true;
         }

         if (!var2 && !var6.isInsideSpectatorBounds(var7)) {
            var4.setCancelled(true);
            Service.spectatorsContainer.kickSpectator(var5, KickSpectatorReason.LEAVE);
         }

         return false;
      }
   }
}
