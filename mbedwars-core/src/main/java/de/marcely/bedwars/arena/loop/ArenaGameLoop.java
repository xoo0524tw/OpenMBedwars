package de.marcely.bedwars.arena.loop;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.arena.ArenaOutOfTimeEvent;
import de.marcely.bedwars.api.game.scoreboard.ScoreboardUpdateCause;
import de.marcely.bedwars.tools.Pair;
import de.marcely.bedwars.tools.VarParticle;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ThreadLocalRandom;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import de.marcely.bedwars.api.impl.shop.upgrade.ImplUpgradeState;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.arena.stats.PlayerStats;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.gui.hud.BeautifulExpBar;
import de.marcely.bedwars.hologram.Hologram;
import de.marcely.bedwars.hologram.packet.PacketHologram;
import de.marcely.bedwars.hook.placeholder.PlaceholderHook;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.Border;
import de.marcely.bedwars.arena.handler.ArenaTeamsHandler;
import de.marcely.bedwars.arena.spawner.Spawner;

public final class ArenaGameLoop {
   private final Arena arena;
   private final LobbyGameLoop lobbyLoop;
   private int tickCounter = 0;
   public int lastExpBarSeconds = 0;
   private int baseCheckCounter = 0;
   private final List<Player> invisiblePlayers = new ArrayList<>(2);
   private final Queue<Pair<Player, Team>> leftBaseQueue = new ConcurrentLinkedQueue<>();

   public ArenaGameLoop(Arena var1) {
      this.arena = var1;
      this.lobbyLoop = new LobbyGameLoop(this);
   }

   public void clearInvisiblePlayers() {
      this.invisiblePlayers.clear();
   }

   public void tick() {
      ArenaStatus var1 = this.arena.getStatus();
      this.tickCounter++;
      if (var1 == ArenaStatus.RUNNING) {
         for (Spawner var3 : this.arena.getSpawners()) {
            var3.tick();
         }
      }

      if (this.tickCounter % ConfigValue.performance.expbarUpdateDelay == 0 && this.arena.getExpBar() != null) {
         this.arena.getExpBar().update(this.arena.getLobbyHotbarHandler().getPlayers());
         int var12 = (int)this.arena.getExpBar().getValue();
         if (this.lastExpBarSeconds <= 0) {
            this.lastExpBarSeconds = var12;
         }

         int var15 = this.lastExpBarSeconds;
         this.lastExpBarSeconds = var12;

         for (int var4 = var15; var4 > var12; var4--) {
            if (var1 == ArenaStatus.LOBBY) {
               this.lobbyLoop.tickLobby(var4 - 1);
            } else if (var1 == ArenaStatus.END_LOBBY) {
               this.lobbyLoop.tickEndLobby(var4 - 1);
            }
         }
      }

      if (var1 == ArenaStatus.RUNNING && this.tickCounter % ConfigValue.performance.baseEffectsUpdateDelay == 0) {
         Collection var13 = this.arena.getPlayersHandler().getAll();

         Pair var16;
         while ((var16 = this.leftBaseQueue.poll()) != null) {
            Player var18 = (Player)var16.getKey();
            if (var13.contains(var18)) {
               for (PotionEffect var6 : this.arena.getTeamsHandler().getBasePotionEffects((Team)var16.getValue())) {
                  var18.removePotionEffect(var6.getType());
               }
            }
         }

         for (Team var21 : this.arena.getTeamsHandler().getEnabledTeams()) {
            for (Player var8 : this.arena.getTeamsHandler().getPlayersInBase(var21)) {
               if (!Service.spectatorsContainer.isSpectating(var8)) {
                  Team var9 = this.arena.getPlayersHandler().getTeam(var8);
                  if (var9 != null) {
                     if (var9 == var21) {
                        for (PotionEffect var11 : this.arena.getTeamsHandler().getBasePotionEffects(var21)) {
                           if (!var8.hasPotionEffect(var11.getType())) {
                              var8.addPotionEffect(var11);
                           }
                        }
                     } else {
                        ImplUpgradeState var10 = this.arena.getTeamsHandler().getUpgradeStateOrNull(var21);
                        if (var10 != null && !var10.getQueuedTraps().isEmpty() && !this.arena.canPlayerBypassTrap(var8)) {
                           var10.triggerTrap(var8, var21, false);
                        }
                     }
                  }
               }
            }
         }
      }

      if (this.tickCounter >= 20) {
         this.tickCounter = 0;
         if (var1 == ArenaStatus.LOBBY) {
            if (this.arena.getExpBar() == null) {
               this.lobbyLoop.tickLobby(-1);
            }
         } else if (var1 == ArenaStatus.RUNNING) {
            if (this.arena.hasTimer()) {
               int var14 = this.arena.getRemainingTime() - 1;
               this.arena.setRemainingTime(var14);
               if (var14 >= 0) {
                  if (var14 > 60) {
                     if (var14 % 600 == 0) {
                        this.arena.broadcastMessage(Message.of(Messages.Timer_Ending_Soon).withPlaceholder("minutes", var14 / 60));
                     }
                  } else {
                     switch (var14) {
                        case 1:
                        case 2:
                        case 3:
                        case 4:
                        case 5:
                        case 10:
                        case 20:
                        case 30:
                        case 60:
                           this.arena.broadcastMessage(Message.of(Messages.Timer_Ending).withPlaceholder("seconds", var14));
                           this.arena.broadcast(Sounds.TIMER_ENDING);
                     }
                  }
               } else {
                  ArenaOutOfTimeEvent var17 = new ArenaOutOfTimeEvent(this.arena.getApiArena());
                  Bukkit.getPluginManager().callEvent(var17);
                  if (var17.getNewTime() <= 0) {
                     ArenaTeamsHandler var20 = this.arena.getTeamsHandler();
                     Team[] var22 = var20.getEnabledTeams().stream().filter(var2 -> !var20.isBedDestroyed(var2) && !this.arena.getPlayersHandler().getPlayersInTeam(var2).isEmpty()).toArray(Team[]::new);
                     this.arena.getEndHandler().endRound(var22.length == 1 ? var22[0] : null);
                  } else {
                     this.arena.setRemainingTime(var17.getNewTime());
                  }
               }
            }
         } else if (var1 == ArenaStatus.END_LOBBY && (this.arena.getExpBar() == null || this.arena.getExpBar().getValue() <= -5.0)) {
            this.arena.setExpBar(new BeautifulExpBar(ConfigValue.endlobby_countdown_time));
            this.lobbyLoop.endStatsShown = false;
         }
      }
   }

   public void tickAsync(int var1) {
      ArenaStatus var2 = this.arena.getStatus();
      if (var2 == ArenaStatus.RUNNING) {
         if (var1 % ConfigValue.performance.borderUpdateDelay == 0 && ConfigValue.border && this.arena.getRegenerationType() == RegenerationType.REGION) {
            for (Player var4 : this.arena.getAllParticipants()) {
               Border.renderForPlayer(var4, this.arena.getMinCorner(), this.arena.getMaxCorner());
            }
         }

         if (var1 % ConfigValue.performance.spawnerHologramUpdateDelay == 0) {
            for (Spawner var26 : this.arena.getSpawners()) {
               PacketHologram var5 = var26.getInternalHologram();
               if (var5 != null && var5.getSeeingPlayersAmount() >= 1) {
                  Hologram var6 = (Hologram)var5.getSkinImpl();
                  double var7 = var26.getCurrentDropDuration();
                  double var9 = var26.getRemainingNextDropTime() / 20.0;
                  double var11 = var7 / 2.0;
                  if (var1 % 20 == 0) {
                     String[] var13;
                     if (var26.getOverridingHologramLines() != null) {
                        var13 = new String[var26.getOverridingHologramLines().length];

                        for (int var14 = 0; var14 < var13.length; var14++) {
                           String var15 = var26.getOverridingHologramLines()[var14];
                           if (var15 == null) {
                              var15 = "";
                           } else if (!var15.isEmpty()) {
                              var15 = Messages.getLocalesPack().replacePercentPlaceholders(var15, null);
                           }

                           var13[var14] = var15;
                        }
                     } else {
                        var13 = StringUtil.splitNewlines(Message.of(Messages.ItemSpawner_Hologram_Title).done());
                     }

                     Collection<PlaceholderHook> var39 = Service.hookManager.getHooks(PlaceholderHook.class);

                     for (int var41 = 0; var41 < var13.length; var41++) {
                        String var16 = PlaceholderReplacer.of(var13[var41])
                           .set("spawnercolor", "")
                           .set("spawner", () -> var26.getInternalDropType().getName())
                           .set("time", () -> "" + (int)var9)
                           .done();

                        for (PlaceholderHook var18 : var39) {
                           var16 = var18.replacePlaceholders(null, var16);
                        }

                        var13[var41] = var16;
                     }

                     ((Hologram)var5.getSkinImpl()).setLines(var13);
                  }

                  if (var6.getDisplayedItem() != null) {
                     Location var38 = var6.getItemDisplayLocation().clone();
                     float var40 = ConfigValue.spawnerhologram_speed;
                     if (var9 < var7 / 2.0) {
                        var40 = (float)(var40 * ((var11 - var9) / var11 * 15.0));
                     }

                     float var42 = (var38.getYaw() > 360.0F ? var38.getYaw() - 360.0F : var38.getYaw()) + var40 / 4.0F * ConfigValue.performance.spawnerHologramUpdateDelay;
                     var38.setYaw(var42);
                     double var43 = (var7 - 0.4 <= var9 ? var7 - var9 - 0.4 : 0.0) + var5.getSkinImpl().getInitialLocation().getY();
                     var38.setY(var43);
                     var6.teleportDisplayedItem(var38);
                  }
               }
            }
         }

         if (!ConfigValue.invisibility_hides_armor_remove_particles && ConfigValue.invisibility_hides_armor_extra_particles_count >= 1 && !this.invisiblePlayers.isEmpty()) {
            int var20 = (int)Math.ceil(ConfigValue.invisibility_hides_armor_extra_particles_count / 20.0);
            boolean var27 = ConfigValue.invisibility_hides_armor_extra_particles_count >= 20
               || this.tickCounter % (20 / ConfigValue.invisibility_hides_armor_extra_particles_count) == 0;
            if (var27) {
               for (Player var36 : this.invisiblePlayers) {
                  for (int var37 = 0; var37 < var20; var37++) {
                     Location var8 = var36.getLocation();
                     var8.add(
                        ThreadLocalRandom.current().nextDouble() * 0.6 - 0.3,
                        ThreadLocalRandom.current().nextDouble() * 1.5,
                        ThreadLocalRandom.current().nextDouble() * 0.6 - 0.3
                     );
                     VarParticle.PARTICLE_POTION_INVISIBILITY.play(var8);
                  }
               }
            }
         }

         for (Player var28 : this.arena.getSpectators()) {
            if (var28.getSpectatorTarget() != null && !this.arena.isInside(var28.getLocation())) {
               Service.synchronizer.runOnMainThread(() -> var28.setSpectatorTarget(null));
            }
         }
      }

      if (ConfigValue.scoreboard_enabled && var1 % ConfigValue.scoreboard_refreshrate == 0) {
         for (Player var29 : this.arena.getPlayersHandler().getAll()) {
            Optional var34 = Service.playerStatsStorage.getCached(var29);
            if (var34.isPresent() && (((PlayerStats)var34.get()).isChangedSinceScoreboard() || ((PlayerStats)var34.get()).getInternalGameStats().isChangedSinceScoreboard())) {
               ((PlayerStats)var34.get()).setChangedSinceScoreboard(false);
               ((PlayerStats)var34.get()).getInternalGameStats().setChangedSinceScoreboard(false);
               this.arena.updateScoreboard(ScoreboardUpdateCause.PLAYER_STATS_UPDATE, var34.get());
            }
         }

         this.arena.updateScoreboard(ScoreboardUpdateCause.TICK, null);
      }

      if (var1 % 20 == 0) {
         if (Service.playerArmorInvisibilityHandler.isActive()) {
            for (Player var30 : this.arena.getPlayersHandler().getAll()) {
               boolean var35 = var30.hasPotionEffect(PotionEffectType.INVISIBILITY) && var30.getGameMode() != GameMode.SPECTATOR;
               if (var35) {
                  if (!this.invisiblePlayers.contains(var30)) {
                     this.invisiblePlayers.add(var30);
                     if (ConfigValue.invisibility_hides_armor_remove_particles) {
                        Service.synchronizer
                           .runOnMainThread(
                              () -> {
                                 PotionEffect var1x = var30.getActivePotionEffects()
                                    .stream()
                                    .filter(var0x -> var0x.getType() == PotionEffectType.INVISIBILITY)
                                    .findFirst()
                                    .orElse(null);
                                 if (var1x != null && var1x.hasParticles()) {
                                    var30.removePotionEffect(PotionEffectType.INVISIBILITY);
                                    var30.addPotionEffect(
                                       new PotionEffect(PotionEffectType.INVISIBILITY, var1x.getDuration(), var1x.getAmplifier(), var1x.isAmbient(), false)
                                    );
                                 }
                              }
                           );
                     }
                  }
               } else if (this.invisiblePlayers.remove(var30)) {
                  Service.playerArmorInvisibilityHandler.showArmor(var30, this.arena);
               }
            }

            if (!this.invisiblePlayers.isEmpty()) {
               Iterator var24 = this.invisiblePlayers.iterator();

               while (var24.hasNext()) {
                  Player var31 = (Player)var24.next();
                  if (!var31.isOnline()) {
                     var24.remove();
                  } else {
                     Service.playerArmorInvisibilityHandler.hideArmor(var31, this.arena);
                  }
               }
            }
         }

         if (++this.baseCheckCounter >= ConfigValue.performance.basePlayersUpdateDelay) {
            this.baseCheckCounter = 0;
            this.arena.getTeamsHandler().updatePlayersInBases(this.leftBaseQueue::add);
         }

         if (ConfigValue.actionbar_enabled) {
            for (PlayerRecord var32 : this.arena.getPlayersHandler().getRecords()) {
               var32.getActionBar().tick();
            }
         }
      }
   }

   @Generated
   public Arena getArena() {
      return this.arena;
   }

   @Generated
   public LobbyGameLoop getLobbyLoop() {
      return this.lobbyLoop;
   }

   @Generated
   public int getTickCounter() {
      return this.tickCounter;
   }
}
