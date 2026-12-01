package de.marcely.bedwars.arena.regen.processor;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.tools.ExecutionChain;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.plugin.AuthorNagException;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.wrapper.Wrappers;
import de.marcely.bedwars.core.Service;

public abstract class WorldRegenerationProcessor {
   private ExecutionChain executionChain;

   protected abstract ExecutionChain buildChain(Arena var1, File var2, ExecutionChain var3);

   public boolean start(Arena var1, File var2, BiConsumer<Boolean, String> var3) {
      if (this.isRunning()) {
         return false;
      }

      this.executionChain = ExecutionChain.init(MBedwars.instance).error(var2x -> this.handleError(var2x, var3));
      this.buildChain(var1, var2, this.executionChain);
      this.executionChain.then(() -> {
         var3.accept(true, null);
         this.executionChain = null;
      }).run();
      return true;
   }

   public boolean stop() {
      if (this.executionChain != null) {
         this.executionChain.cancel();
         this.executionChain = null;
         return true;
      } else {
         return false;
      }
   }

   public boolean isRunning() {
      return this.executionChain != null;
   }

   protected void prepareWorldUnload(Arena var1, File var2, Runnable var3, Consumer<Exception> var4, boolean var5) {
      if (!var2.exists()) {
         throw new IllegalStateException("Regeneration file for " + var1.getName() + " is missing");
      }

      World var6 = var1.getGameWorld();
      if (var6 != null) {
         this.evacuateWorld(var6, var5x -> {
            if (var5x.isPresent()) {
               var4.accept(new IllegalStateException("Failed to unload the world. " + var5x.get()));
            } else if (var5) {
               var3.run();
            } else {
               Bukkit.unloadWorld(var6, false);
               var1.setWorld((World)null, false);
               if (BukkitUtil.isWorldLoaded(var6)) {
                  var4.accept(new IllegalStateException("Failed to unload the world. Is it a main world?"));
               } else {
                  var3.run();
               }
            }
         });
      }
   }

   private void handleError(Exception var1, BiConsumer<Boolean, String> var2) {
      if (var1 instanceof IllegalStateException && var1.getMessage() != null) {
         var2.accept(false, var1.getMessage());
      } else {
         var1.printStackTrace();
         var2.accept(false, null);
      }

      this.executionChain = null;
   }

   protected void configureLoadedWorld(World var1) {
      Wrappers.world().setMobGriefing(var1, true);
      Wrappers.world().setTntExplodes(var1, true);
   }

   protected void evacuateWorld(World var1, Consumer<Optional<String>> var2) {
      this.evacuateWorldWithRetries(var1, var2, 10);
   }

   private void evacuateWorldWithRetries(World var1, Consumer<Optional<String>> var2, int var3) {
      if (this.isRunning()) {
         List<Player> var4 = var1.getPlayers();
         if (var4.isEmpty()) {
            var2.accept(Optional.empty());
         } else if (var3 == 0) {
            var2.accept(Optional.of(this.diagnoseEvacuationFailure(var1, var4)));
         } else {
            try {
               if (var3 != 1) {
                  for (Player var11 : var1.getPlayers()) {
                     if (!Service.teleportationProcessor.hasPendingTeleport(var11)) {
                        Service.teleportationProcessor.teleportToHub(var11, false);
                     }
                  }

                  return;
               }

               for (Player var6 : var4) {
                  Service.weakMetadataStore.remove(var6, Key.ASYNC_TELEPORT);
                  Service.teleportationProcessor.teleportToHub(var6, false, false);
               }
            } finally {
               Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> this.evacuateWorldWithRetries(var1, var2, var3 - 1), 10L);
            }
         }
      }
   }

   private String diagnoseEvacuationFailure(World var1, List<Player> var2) {
      World var3 = BukkitUtil.getMainWorld();
      if (var3.equals(var1)) {
         return "Your arena's world is the main world and it's not possible to move players out of it";
      }

      Player var4 = (Player)var2.get(0);
      PlayerTeleportEvent var5 = new PlayerTeleportEvent(var4, var4.getLocation(), var3.getSpawnLocation(), TeleportCause.PLUGIN);
      String var6 = null;
      String var7 = null;

      for (RegisteredListener var11 : var5.getHandlers().getRegisteredListeners()) {
         if (var11.getPlugin().isEnabled()) {
            try {
               var11.callEvent(var5);
               boolean var12 = var5.getTo().getWorld().equals(var1);
               if (var6 != null && !var12) {
                  var6 = null;
               } else if (var6 == null && var12) {
                  var6 = var11.getPlugin().getName();
               }

               if (var5.isCancelled() && var7 == null) {
                  var7 = var11.getPlugin().getName();
               } else if (!var5.isCancelled() && var7 != null) {
                  var7 = null;
               }
            } catch (AuthorNagException var14) {
               Plugin var13 = var11.getPlugin();
               if (var13.isNaggable()) {
                  var13.setNaggable(false);
                  Bukkit.getLogger()
                     .log(
                        Level.SEVERE,
                        String.format(
                           "Nag author(s): '%s' of '%s' about the following: %s",
                           var13.getDescription().getAuthors(),
                           var13.getDescription().getFullName(),
                           var14.getMessage()
                        )
                     );
               }
            } catch (Throwable var15) {
               Bukkit.getLogger()
                  .log(Level.SEVERE, "Could not pass event " + var5.getEventName() + " to " + var11.getPlugin().getDescription().getFullName(), var15);
            }
         }
      }

      if (var6 == null && var7 == null) {
         return "Couldn't teleport players away. It seems no plugin caused it - maybe caused by your fork or a server configuration?Remaining players: "
            + var1.getPlayers().stream().<CharSequence>map(OfflinePlayer::getName).collect(Collectors.joining(", "))
            + "; Main World: "
            + BukkitUtil.getMainWorld().getName();
      }

      ArrayList var16 = new ArrayList(2);
      if (var6 != null) {
         var16.add(var6 + " (Changed target location)");
      }

      if (var7 != null) {
         var16.add(var7 + " (Cancelled event)");
      }

      return "The following plugin(s) have blocked it: " + String.join(" and ", var16);
   }
}
