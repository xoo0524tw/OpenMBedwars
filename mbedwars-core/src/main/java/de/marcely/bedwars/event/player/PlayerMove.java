package de.marcely.bedwars.event.player;

import de.marcely.bedwars.config.ConfigTypes.VoidKillMode;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import de.marcely.bedwars.tools.VarParticle;
import de.marcely.bedwars.tools.location.IntXYZ;
import de.marcely.bedwars.tools.location.XYZYP;
import java.util.UUID;
import org.bukkit.ChatColor;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.util.Vector;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spectator.Spectator;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.MMaterial;
import de.marcely.bedwars.compat.material.MaterialType;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.network.http.SimplePlayerDTO;

public final class PlayerMove implements Listener {
   @EventHandler
   public void onPlayerMove(PlayerMoveEvent var1) {
      Player var2 = var1.getPlayer();
      if (var2.isValid()) {
         Spectator var3 = Service.spectatorsContainer.getSpectator(var2);
         if (var3 != null) {
            handleSpectatorMove(var3, var1);
         } else {
            Arena var4 = Service.arenasContainer.getArenaByPlayer(var2);
            if (var4 != null) {
               if (var4.getStatus() == ArenaStatus.RUNNING) {
                  handleRunningMove(var4, var1);
               } else if (var4.getStatus().isLobby()) {
                  handleLobbyMove(var4, var1);
               }
            }
         }
      }
   }

   private static void handleRunningMove(Arena var0, PlayerMoveEvent var1) {
      Player var2 = var1.getPlayer();
      Location var3 = var1.getTo();
      Block var4 = var3.getBlock();
      Material var5 = var4.getType();
      MMaterial var6 = MMaterial.fromMaterial(var5, MaterialType.BLOCK);
      if (!ConfigValue.diein_water || var6 != MMaterial.FLOWING_WATER && var6 != MMaterial.STATIONARY_WATER) {
         Material var7 = MaterialUtil.toItemMaterial(var5);
         if (var7 == ConfigValue.trap_item.getType() && !var0.canPlayerBypassTrap(var2)) {
            IntXYZ var8 = new IntXYZ(var3);
            UUID var9 = (UUID)var0.getPlacedBeds().get(var8);
            if (var9 != null) {
               SimplePlayerDTO var10 = SimplePlayerDTO.fromArena(var0, var9);
               Team var11 = var0.getPlayersHandler().getRecord(var2).getTeam();
               if (var10 != null && var11 != var10.getTeam() && !var0.getPlayersHandler().getPlayersInTeam(var10.getTeam()).isEmpty()) {
                  var1.setCancelled(true);
                  var4.setType(Material.AIR);
                  var0.getPlacedBeds().remove(var8);
                  ConfigValue.effects_given_on_trap_trigger.forEach(var1x -> var2.addPotionEffect(var1x, true));
                  Service.playerAchievementsStorage.getOrLoadSync(var2, var0x -> var0x.earn(DefaultPlayerAchievement.WALK_OVER_TRAP));
                  if (var10.isOnline()) {
                     Message.of(Messages.Trap).send(var10.asBukkit());
                  }

                  Service.asyncSpontaneousProcessor.execute(() -> {
                     Sounds.TRAP_CAUSE.play(var2);
                     VarParticle.PARTICLE_SMOKE.play(var3);
                     if (var10.isOnline()) {
                        Sounds.TRAP_OWNER.play(var10.asBukkit());
                     }
                  });
               }
            }
         }

         Runnable var12 = () -> {
            var2.setLastDamageCause(Version.getHandler().createEntityDamageEvent(var2, DamageCause.VOID, 4.0));
            var2.setHealth(0.0);
         };
         if (ConfigValue.diein_boundary_method == VoidKillMode.BOTTOM_ARENA_BORDER) {
            if (var0.getRegenerationType() == RegenerationType.REGION && var3.getY() < var0.getMinCorner().getY()
               || var0.getRegenerationType() == RegenerationType.WORLD && var3.getY() < 0.0) {
               var12.run();
            }
         } else if (ConfigValue.diein_boundary_method == VoidKillMode.Y_LEVEL && var3.getY() < ConfigValue.diein_boundary_y_level) {
            Team var13 = var0.getPlayersHandler().getTeam(var2);
            XYZYP var14 = var0.getTeamsHandler().getSpawnLocation(var13);
            if (var14 != null && ConfigValue.diein_boundary_y_level >= var14.getY()) {
               var2.sendMessage(ChatColor.RED + "Misconfiguration warning: diein-boundary-y-level is above team spawn?!");
            } else {
               var12.run();
            }
         }
      } else {
         var2.setHealth(0.0);
      }
   }

   private static void handleLobbyMove(Arena var0, PlayerMoveEvent var1) {
      Player var2 = var1.getPlayer();
      if (var1.getTo().getY() <= BukkitUtil.getMinHeight(var1.getTo().getWorld())) {
         Runnable var3 = () -> {
            Location var2x = var0.getLobbyLocation().getIfLoaded();
            if (var2x != null) {
               var0.teleport(var2, var2x);
            } else {
               var2.sendMessage(ChatColor.RED + "Failed to teleport you to the lobby as the world got unloaded. Please contact an admin.");
            }
         };
         var2.setFallDistance(0.0F);
         if (var0.getStatus() == ArenaStatus.END_LOBBY && !ConfigValue.endlobby_tptolobby) {
            Team var4 = var0.getPlayersHandler().getTeam(var2);
            if (var4 != null) {
               var0.teleport(var2, var0.getTeamsHandler().getSpawnLocation(var4).toLocation(var0.getGameWorld()));
            } else {
               var3.run();
            }
         } else {
            var3.run();
         }

         Sounds.LOBBY_OUTOFMAP.play(var2);
         var2.playEffect(var2.getLocation(), Effect.ENDER_SIGNAL, 0);
      }
   }

   private static void handleSpectatorMove(Spectator var0, PlayerMoveEvent var1) {
      Player var2 = var1.getPlayer();
      Location var3 = var1.getTo();
      Arena var4 = var0.getInternalArena();
      if (var4.getStatus() == ArenaStatus.RUNNING || var4.getStatus() == ArenaStatus.END_LOBBY) {
         if (!var0.isProcessingKick()) {
            if (!var4.isInsideSpectatorBounds(var3)) {
               var2.playEffect(var3, Effect.ENDER_SIGNAL, 5);
               var2.setAllowFlight(true);
               if (var4.isInside(var1.getFrom())) {
                  Vector var5 = var3.toVector().subtract(var1.getTo().toVector()).multiply(1.3);
                  var4.teleport(var2, var1.getFrom());
                  BukkitUtil.setClampedVelocity(var2, var5);
               } else {
                  var4.teleport(var2, Service.spectatorsContainer.getSpectateLocation(var4, null));
               }

               Sounds.SPECTATOR_BORDER.play(var2);
            }
         }
      }
   }
}
