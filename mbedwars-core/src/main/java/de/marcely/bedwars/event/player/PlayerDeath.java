package de.marcely.bedwars.event.player;

import de.marcely.bedwars.event.Events.CustomEventListener;
import de.marcely.bedwars.event.Events.CustomEventListener.a_;
import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.PlayerDamageInfo;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerDeathInventoryDropEvent;
import de.marcely.bedwars.api.event.player.PlayerIngameDeathEvent;
import de.marcely.bedwars.api.event.player.PlayerKillPlayerEvent;
import de.marcely.bedwars.api.event.player.PlayerDeathInventoryDropEvent.Handler;
import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import de.marcely.bedwars.api.player.DefaultPlayerStatSet;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Helper;
import de.marcely.bedwars.tools.VarParticle;
import java.text.DecimalFormat;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spectator.Spectator;
import de.marcely.bedwars.arena.spectator.SpectatorsContainer;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.compat.wrapper.Wrappers;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.economy.CoinsEvent;
import de.marcely.bedwars.hook.economy.CoinsHook;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.network.http.SimplePlayerDTO;
import de.marcely.bedwars.nms.handler.VersionHandler15;
import de.marcely.bedwars.util.FastUtil;
import de.marcely.bedwars.util.Util;

public final class PlayerDeath implements CustomEventListener<PlayerDeathEvent>, Listener {
   public a_ getEventType() {
      return a_.PLAYER_DEATH;
   }

   @EventHandler(priority = EventPriority.HIGH)
   public void handleEvent(PlayerDeathEvent var1) {
      Player var2 = var1.getEntity();
      PlayerRecord var3 = Service.arenasContainer.getPlayerRecord(var2);
      if (ConfigValue.deathmessage_remove) {
         var1.setDeathMessage("");
      }

      if (var3 != null && var3.getArena().getStatus() == ArenaStatus.RUNNING) {
         Arena var22 = var3.getArena();
         Team var5 = var3.getTeam();
         EntityDamageEvent var6 = var2.getLastDamageCause();
         PlayerDamageInfo var7 = resolveKillerDamageInfo(var2, var22, var5);
         if (var7 != null && var7.isOutdated()) {
            var7 = null;
         }

         SimplePlayerDTO var8 = var7 != null ? SimplePlayerDTO.fromArena(var22, var7.getDamager()) : null;
         Player var9 = var8 != null ? var8.asBukkit() : null;
         boolean var10 = var22.getTeamsHandler().isBedDestroyed(var5);
         PlayerIngameDeathEvent var11 = null;
         boolean var12 = true;
         if (var10) {
            Service.playerStatsStorage.getOrLoad(var2, var0 -> DefaultPlayerStatSet.FINAL_DEATHS.addValue(var0, 1));
         }

         if (var9 != null) {
            if (var8.isPlaying()) {
               int var13 = var8.getPlayerRecord().getRecentKillsCount(var5, ConfigValue.stats_antiabuse_count_kills_min_duration);
               var12 = !ConfigValue.stats_antiabuse_enabled || var13 < ConfigValue.stats_antiabuse_count_kills_count;
               var8.getPlayerRecord().recordKill(var2, var5);
            }

            if (var8.isPlaying() && var9.getHealth() <= 1.0) {
               Service.playerAchievementsStorage.getOrLoadSync(var9, var0 -> var0.earn(DefaultPlayerAchievement.KILL_WITH_HALF_HEART));
            }

            if (var7.getProjectileDamager() instanceof Arrow) {
               Service.playerAchievementsStorage.getOrLoad(var9, var0 -> var0.earn(DefaultPlayerAchievement.KILL_WITH_BOW));
            }

            var11 = new PlayerKillPlayerEvent(
               var1, var22.getApiArena(), var10, null, FastUtil.newObjectSet(), ConfigValue.death_spectate_enabled ? ConfigValue.death_spectate_time : -1, var9, var7, var12
            );
         }

         for (Player var14 : var22.getSpectators()) {
            if (var14.getSpectatorTarget() == var2) {
               var14.setSpectatorTarget(null);
            }
         }

         if (var11 == null) {
            var11 = new PlayerIngameDeathEvent(
               var1, var22.getApiArena(), var10, null, FastUtil.newObjectSet(), ConfigValue.death_spectate_enabled ? ConfigValue.death_spectate_time : -1
            );
         }

         if (!ConfigValue.deathmessage_remove && ConfigValue.deathmessage_custom_enabled) {
            Message var24 = null;
            if (var9 != null && var6 != null) {
               Team var28 = var8.getTeam();
               String var15 = (String)Util.randomElement(ConfigValue.deathmessage_custom_killed);
               if (var15 != null) {
                  double var16 = var9.getHealth();
                  var24 = Message.ofString(var15)
                     .withPlaceholder("player", BukkitUtil.getPlayerDisplayName(var2))
                     .withPlaceholder("team", var5.getDisplayName())
                     .withPlaceholder("teamcolor", "" + var5.getBungeeChatColor())
                     .withPlaceholder("killer", BukkitUtil.getPlayerDisplayName(var9))
                     .withPlaceholder("killerteam", var28.getDisplayName())
                     .withPlaceholder("killerteamcolor", "" + var28.getBungeeChatColor())
                     .withPlaceholder("heartpercent", "" + (int)(var16 / 20.0 * 100.0))
                     .withPlaceholder("heartvisibleamount", new DecimalFormat("0.#").format(var16 / 2.0))
                     .withPlaceholder("heartamount", (int)var16);
               }

               for (CoinsHook var17 : Service.hookManager.getHooks(CoinsHook.class)) {
                  if (var22.getTeamsHandler().isBedDestroyed(var5) && var22.getPlayersHandler().getPlayersInTeam(var5).size() == 1) {
                     var17.giveCoins(var9, CoinsEvent.KILL_PLAYER_LAST_IN_TEAM);
                  } else if (var22.getTeamsHandler().isBedDestroyed(var5)) {
                     if (var22.getPlayersHandler().getPlayersInTeam(var5).size() == 1) {
                        var17.giveCoins(var9, CoinsEvent.KILL_PLAYER_LAST_IN_TEAM);
                     } else {
                        var17.giveCoins(var9, CoinsEvent.KILL_PLAYER_FINAL);
                     }
                  } else {
                     var17.giveCoins(var9, CoinsEvent.KILL_PLAYER);
                  }
               }
            } else if (var6 != null) {
               String var27;
               switch (var6.getCause()) {
                  case VOID:
                     var27 = (String)Util.randomElement(ConfigValue.deathmessage_custom_void);
                     break;
                  case BLOCK_EXPLOSION:
                  case ENTITY_EXPLOSION:
                     var27 = (String)Util.randomElement(ConfigValue.deathmessage_custom_explosion);
                     break;
                  case FALL:
                     var27 = (String)Util.randomElement(ConfigValue.deathmessage_custom_fall);
                     break;
                  case FIRE:
                  case FIRE_TICK:
                     var27 = (String)Util.randomElement(ConfigValue.deathmessage_custom_fire);
                     break;
                  default:
                     var27 = (String)Util.randomElement(ConfigValue.deathmessage_custom_default);
               }

               if (var27 != null) {
                  var24 = Message.ofString(var27)
                     .withPlaceholder("player", BukkitUtil.getPlayerDisplayName(var2))
                     .withPlaceholder("team", var5.getDisplayName())
                     .withPlaceholder("teamcolor", "" + var5.getBungeeChatColor());
               }
            }

            if (var24 != null) {
               var11.setDeathMessage(var24);
            } else {
               var11.setDeathMessage(Message.ofString(""));
            }

            if (ConfigValue.deathmessage_private) {
               var22.getAllParticipants().forEach(var11::addDeathMessageTarget);
            } else {
               var11.getDeathMessageTargets().addAll(Bukkit.getOnlinePlayers());
            }
         }

         if (ConfigValue.particles_ondeath && var6 != null && var6.getCause() == DamageCause.VOID) {
            Service.asyncSpontaneousProcessor.execute(() -> {
               Location var2x = BukkitUtil.floorLocation(var2.getLocation());
               int var3x = var22.getGameWorld().getMaxHeight() / 2;
               if (var22.getRegenerationType() == RegenerationType.REGION) {
                  var3x = (int)var22.getMaxCorner().getX();
               }

               for (int var4x = var2x.getBlockY(); var4x < var3x; var4x++) {
                  var2x.setY(var4x);
                  VarParticle.PARTICLE_CLOUD.play(var2x);
                  Sounds.PLAYERDEATH_EFFECT.play(var2x);
               }
            });
         }

         AtomicReference<List<ItemStack>> var25 = new AtomicReference<>(var1.getDrops());
         boolean var29 = var1.getKeepInventory() && var1.getDrops().isEmpty();
         if (var29) {
            PlayerInventory var31 = var2.getInventory();
            Consumer<ItemStack> var35 = var2x -> {
               if (var2x != null && var2x.getType() != Material.AIR) {
                  if (var25.get() == var1.getDrops()) {
                     var25.set(new ArrayList<>());
                  }

                  var25.get().add(var2x);
               }
            };

            for (ItemStack var20 : var31.getContents()) {
               var35.accept(var20);
            }

            if (var25.get().isEmpty()) {
               var29 = false;
               var25.set(var1.getDrops());
            }
         }

         PlayerDeathInventoryDropEvent var32 = new PlayerDeathInventoryDropEvent(var2, var22.getApiArena());
         var1.setKeepLevel(false);
         if (ConfigValue.drop_only_itemspawner) {
            var32.addHandlerToBottom(Handler.DEFAULT_KEEP_SPAWNERS);
         } else if (ConfigValue.no_drops) {
            var32.addHandlerToBottom(Handler.DEFAULT_REMOVE_ALL);
         }

         if (ConfigValue.drops_killer_auto_pickup) {
            var32.addHandlerToBottom(Handler.DEFAULT_AUTO_PICKUP);
         }

         Bukkit.getPluginManager().callEvent(var32);
         if (!var32.getHandlerQueue().isEmpty()) {
            AtomicInteger var36 = new AtomicInteger(var1.getDroppedExp());

            for (Handler var43 : var32.getHandlerQueue()) {
               try {
                  var43.execute(var2, var22.getApiArena(), var9, (List)var25.get(), var36);
               } catch (Throwable var21) {
                  MBedwars.instance.getLogger().log(Level.SEVERE, "Could not pass drop event handler to " + var43.getPlugin().getDescription().getFullName(), var21);
               }
            }

            var1.setDroppedExp(var36.get());
         }

         if (!var25.get().isEmpty()) {
            if (var29) {
               Location var37 = var2.getLocation();

               for (ItemStack var44 : var25.get()) {
                  var37.getWorld().dropItemNaturally(var37, var44);
               }
            } else {
               var1.setKeepInventory(false);
            }
         }

         if (!var22.isPlayerTrapBypassKeepOnDeath(var2)) {
            var22.removePlayerTrapBypass(var2);
         }

         if (ConfigValue.death_skipscreen) {
            autoRespawn(var2, (Runnable)null);
         }

         Bukkit.getPluginManager().callEvent((Event)var11);
         boolean var26 = var11.isCountingDeathStats();
         var29 = var11 instanceof PlayerKillPlayerEvent && ((PlayerKillPlayerEvent)var11).isCountingKillStats();
         if (var26) {
            Service.playerStatsStorage.getOrLoad(var2, var0 -> {
               DefaultPlayerStatSet.DEATHS.addValue(var0, 1);
               DefaultPlayerStatSet.KILL_STREAK.setValue(var0, 0);
            });
         }

         if (var8 != null && var29) {
            Service.playerStatsStorage.getOrLoad(var8.getUniqueId(), var1x -> {
               DefaultPlayerStatSet.KILLS.addValue(var1x, 1);
               DefaultPlayerStatSet.KILL_STREAK.addValue(var1x, 1);
               if (var10) {
                  DefaultPlayerStatSet.FINAL_KILLS.addValue(var1x, 1);
               }

               int var2x = DefaultPlayerStatSet.KILL_STREAK.getValue(var1x).intValue();
               int var3x = DefaultPlayerStatSet.TOP_KILL_STREAK.getValue(var1x).intValue();
               if (var2x > var3x) {
                  DefaultPlayerStatSet.TOP_KILL_STREAK.setValue(var1x, var2x);
               }
            });
         }

         if (var9 != null && !var12 && !var29) {
            Message.of(Messages.AntiAbuse_StatsNotCounted).send(var9);
         }

         if (!var11.getDeathMessageTargets().isEmpty()) {
            var1.setDeathMessage("");
            Message var33 = (Message)var11.getDeathMessage();
            if (var33.isFreed()) {
               new SecurityException("An other plugin freed the deathMessage instance of PlayerIngameDeathEvent. Do not do this!").printStackTrace();
            }

            for (Player var42 : var11.getDeathMessageTargets()) {
               var33.send(var42, false);
            }

            var33.free();
         }

         if (var2.isOnline()) {
            Service.weakMetadataStore.set(var2, Key.AWAITING_RESPAWN_PASSTHROUGH, var11);
         }
      } else {
         Spectator var4 = Service.spectatorsContainer.getSpectator(var2);
         if (var4 != null && ConfigValue.death_skipscreen) {
            autoRespawn(var2, () -> SpectatorsContainer.applySpectatorState(var4));
         }
      }
   }

   private static PlayerDamageInfo resolveKillerDamageInfo(Player var0, Arena var1, Team var2) {
      PlayerDamageInfo var3 = (PlayerDamageInfo)Service.weakMetadataStore.remove(var0, Key.LAST_DAMAGE);
      if (ConfigValue.reward_recent_deaths_to_bed_destroyer && wasBedRecentlyDestroyed(var1, var2)) {
         Instant var4 = var1.getTeamsHandler().getBedDestructionTime(var2);
         Player var5 = var1.getTeamsHandler().getBedDestroyer(var2);
         return var4 != null && var5 != null && (var3 == null || !var3.getInstant().isAfter(var4)) ? Util.createDamageInfo(var5, var0, var4) : var3;
      } else {
         return var3;
      }
   }

   public static boolean wasBedRecentlyDestroyed(Arena var0, Team var1) {
      Instant var2 = var0.getTeamsHandler().getBedDestructionTime(var1);
      return var2 != null && Duration.between(var2, Instant.now()).getSeconds() <= ConfigValue.rage_quit_auto_detect_max_time;
   }

   private static void autoRespawn(Player var0, @Nullable Runnable var1) {
      if (var0.isOnline()) {
         boolean var2 = Version.getInfo().getMajorVersion() >= 15;
         if (var2 && Helper.get().isBedrockPlayer(var0)) {
            var2 = false;
         }

         if (var2) {
            World var3 = var0.getWorld();
            if (Wrappers.world().isImmediateRespawn(var3)) {
               if (var1 != null) {
                  Bukkit.getScheduler().runTaskLater(MBedwars.instance, var1, 10L);
               }
            } else {
               VersionHandler15 var4 = (VersionHandler15)Version.getHandler();
               var4.setCreditsScreen(var0, true);
               Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> {
                  var4.setCreditsScreen(var0, false);
                  if (var1 != null) {
                     var1.run();
                  }
               }, 10L);
            }
         } else {
            Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> {
               Version.getHandler().forceRespawn(var0);
               if (var1 != null) {
                  var1.run();
               }
            }, 5L);
         }
      }
   }
}
