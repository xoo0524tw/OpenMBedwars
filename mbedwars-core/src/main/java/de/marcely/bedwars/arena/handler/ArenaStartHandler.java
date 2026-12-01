package de.marcely.bedwars.arena.handler;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.arena.RoundStartEvent;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.player.DefaultPlayerStatSet;
import java.time.Instant;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitRunnable;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.shop.ImplBuyGroup;
import de.marcely.bedwars.api.impl.shop.ImplShopItem;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.core.UnexpectedException;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.BlockUtil;
import de.marcely.bedwars.util.FastUtil;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.util.Util;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.team.TeamBalance;

public final class ArenaStartHandler {
   private final Arena arena;

   public void prepareStart() {
      if (this.arena.getStatus() != ArenaStatus.LOBBY) {
         throw new IllegalStateException("Unable to start arena while not in lobby");
      }

      if (this.arena.getPlayersCount() == 0) {
         throw new IllegalStateException("Unable to start arena if there are no players");
      }

      this.arena.setRoundStartTime(Instant.now());
      this.arena.setRoundStopTime((Instant)null);
      TeamBalance.assignRemainingPlayers(this.arena);
      this.arena.broadcastMessage(Message.of(Messages.Start_Round));
      this.arena.getQuitPlayerMemories().clear();
      if (ConfigValue.timer_enabled) {
         this.arena.setRemainingTime(ConfigValue.timer);
      } else {
         this.arena.setRemainingTime(Integer.MAX_VALUE);
      }

      this.arena.getLobbyHotbarHandler().clear();

      for (PlayerRecord var2 : this.arena.getPlayersHandler().getRecords()) {
         Player var3 = var2.getPlayer();
         Service.playerStatsStorage.getOrLoadSync(var3, var0 -> {
            DefaultPlayerStatSet.ROUNDS_PLAYED.addValue(var0, 1);
            var0.resetGameStats();
         });
         if (var2.getTeam() == null) {
            var2.setTeam((Team)Util.randomElement(this.arena.getTeamsHandler().getEnabledTeams()));
            new UnexpectedException("Player '" + var3.getName() + "' isn't in a team?!").printStackTrace();
         }

         Set var4 = FastUtil.newObjectSet();
         var2.setOneTimePurchaseBoughtItems(var4);
         if (!Registry.BUY_GROUP.isEmpty()) {
            for (ImplBuyGroup var6 : Registry.BUY_GROUP.getValues()) {
               List<ImplShopItem> var7 = (List<ImplShopItem>)var6.levels.get(0);
               if (var7 != null) {
                  for (ShopItem var9 : var7) {
                     if (var9.isKeptOnDeath()) {
                        var4.addAll(var7);
                     }
                  }
               }
            }
         }

         this.arena.saveRejoinProperties(var3);
         String var10 = (String)ConfigValue.lobby_countdowntitles.get(0);
         String var11 = null;
         if (var10 == null) {
            var10 = "";
         } else {
            String[] var12 = StringUtil.splitNewlines(var10);
            if (var12.length >= 1) {
               var10 = var12[0];
               var11 = var12.length > 1 ? var12[1] : "";
            }
         }

         if (var11 == null) {
            Message.of(Messages.Lobby_CountdownTitle_GoodLuck).done(var3);
         }

         Sounds.COUNTDOWN_DONECOUNTING.play(var3);
         BukkitUtil.sendTitle(var3, var10, var11, 0, 70, 30);
         if (var2.getActionBar() != null) {
            var2.getActionBar().setThrottled(false);
         }
      }

      this.arena.getTeamsHandler().resetTeams(true);
      this.arena.getGameLoop().clearInvisiblePlayers();
      if (!StringUtil.remove(ConfigValue.executeon_roundstart, ' ').isEmpty()) {
         Bukkit.dispatchCommand(Bukkit.getConsoleSender(), ConfigValue.executeon_roundstart);
      }
   }

   public void teleportAndBreakLobby() {
      AtomicInteger var1 = new AtomicInteger(this.arena.getPlayersCount());
      Runnable var2 = () -> {
         if (var1.decrementAndGet() == 0) {
            this.finalizeStart();
         }
      };

      for (PlayerRecord var4 : this.arena.getPlayersHandler().getRecords()) {
         Player var5 = var4.getPlayer();
         Team var6 = var4.getTeam();
         if (var4.hasJoinListeners()) {
            var1.incrementAndGet();
            var4.getJoinListeners().add(var2);
         }

         var5.closeInventory();
         this.arena.teleport(var5, this.arena.getTeamsHandler().getSpawnLocation(var6).toLocation(this.arena.getGameWorld()), var2);
      }

      if (ConfigValue.lobbybreak_enabled) {
         Location var7 = this.arena.getLobbyLocation().getIfLoaded();
         if (!this.arena.isInside(var7)) {
            Console.warnArena("The waiting lobby could not be destroyed as it is placed outside an arena.", this.arena);
         } else {
            Location var8 = var7.clone().add(-ConfigValue.lobbybreak_radius, -ConfigValue.lobbybreak_radius, -ConfigValue.lobbybreak_radius);
            final Iterator var9 = BlockUtil.iterateNonEmptyBlocks(var8, ConfigValue.lobbybreak_radius * 2, ConfigValue.lobbybreak_radius * 2, ConfigValue.lobbybreak_radius * 2);
            (new BukkitRunnable() {
               public boolean removedAnyBlock = false;

               public void run() {
                  if (ArenaStartHandler.this.arena.getStatus() != ArenaStatus.RUNNING) {
                     this.cancel();
                  } else {
                     long var1x = System.currentTimeMillis();

                     while (var9.hasNext()) {
                        Block var3 = (Block)var9.next();
                        if (ArenaStartHandler.this.arena.isInside(var3.getLocation()) && var3.getType() != Material.AIR) {
                           var3.setType(Material.AIR, false);
                           this.removedAnyBlock = true;
                        }

                        if (System.currentTimeMillis() - var1x > 5L) {
                           return;
                        }
                     }

                     this.cancel();
                     if (!this.removedAnyBlock) {
                        Console.warnArena("No waiting lobby blocks were found to be destroyed. Did your lobby get deleted?", ArenaStartHandler.this.arena);
                     }
                  }
               }
            }).runTaskTimer(MBedwars.instance, 1L, 1L);
         }
      }
   }

   private void finalizeStart() {
      for (Player var2 : this.arena.getPlayersHandler().getAll()) {
         BukkitUtil.resetPlayer(var2);
      }

      RoundStartEvent var3 = new RoundStartEvent(this.arena.getApiArena(), true);
      Bukkit.getPluginManager().callEvent(var3);
      Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> {
         if (this.arena.getStatus() == ArenaStatus.RUNNING) {
            for (PlayerRecord var3x : this.arena.getPlayersHandler().getRecords()) {
               Player var4 = var3x.getPlayer();
               Team var5 = var3x.getTeam();
               if (!Service.spectatorsContainer.isSpectating(var4)) {
                  var4.setGameMode(GameMode.SURVIVAL);
                  if (var3.isGivingItems()) {
                     this.arena.getRespawnHandler().giveStartOrRespawnItems(var4, var5, true);
                  }

                  for (PotionEffect var7 : this.arena.getTeamsHandler().getGlobalPotionEffects(var5)) {
                     var4.addPotionEffect(var7);
                  }
               }
            }
         }
      }, 2L);
   }

   @Generated
   public ArenaStartHandler(Arena var1) {
      this.arena = var1;
   }
}
