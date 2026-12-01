package de.marcely.bedwars.command.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.game.spectator.SpectateReason;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.api.remote.RemotePlayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.ClickEvent.Action;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class LocatePlayerCommand extends BaseCommandHandler {
   public static final String SPECTATE_ARG = "spectate";

   public void onFire(CommandSender var1, String var2, String[] var3) {
      boolean var4 = var3.length >= 2 && var3[1].equalsIgnoreCase("spectate");
      boolean var5 = !(var1 instanceof Player);
      if (var3.length == 0) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else if (var3.length >= 2 && !var4 && !var5) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2 + " " + "spectate").send(var1);
      } else {
         String var6 = var3[0];
         RemotePlayer var7 = RemoteAPI.get().getOnlinePlayer(var6);
         if (var7 == null) {
            Message.of(Messages.NotFound_Player).withPlaceholder("player", var6).send(var1);
         } else {
            boolean var8 = !var5 && ((Player)var1).getUniqueId().equals(var7.getUniqueId());
            RemoteArena var9 = var7.getArena();
            if (var9 == null) {
               Message.of(Messages.LocatePlayer_NotInArena).withPlaceholder("player", var7.getName()).withPlaceholder("uuid", var7.getUniqueId()).send(var1);
            } else {
               boolean var10 = !var5 && !var8 && var9.getStatus() == ArenaStatus.RUNNING;
               if (var4 && var10) {
                  this.spectateTargetPlayer((Player)var1, var7, var9);
               } else {
                  List<String> var11 = Arrays.stream(Message.of(Messages.LocatePlayer_InArena).done(var1).split("\\\\n")).collect(Collectors.toCollection(ArrayList::new));
                  if (RemoteAPI.get().isAPIActive()) {
                     var11.removeIf(var0 -> var0.contains("{server}"));
                  }

                  Message.ofLines(var11)
                     .withPlaceholder("player", var7.getName())
                     .withPlaceholder("arena", var9.getName())
                     .withPlaceholder("arena-status", ChatColor.stripColor(var9.getStatus().getSignName(var1)))
                     .withPlaceholder("arena-players", var9.getPlayersCount())
                     .withPlaceholder("arena-max-players", var9.getMaxPlayers())
                     .withPlaceholder("uuid", var7.getUniqueId())
                     .withPlaceholder("server", var7.getServer().getBungeeChannelName())
                     .withPlaceholder("is-online", var7.isOnline())
                     .withPlaceholder("is-local", var7.isLocal())
                     .withPlaceholder("activity", var7.isPlaying() ? "Playing" : (var7.isSpectating() ? "Spectating" : "Unknown"))
                     .send(var1);
                  if (var10) {
                     TextComponent var12 = new TextComponent(TextComponent.fromLegacyText(Message.of(Messages.LocatePlayer_Click_To_Spectate).withPlaceholder("player", var7.getName()).done(var1)));
                     var12.setClickEvent(new ClickEvent(Action.RUN_COMMAND, "/mbedwars locateplayer " + var7.getName() + " " + "spectate"));
                     var12.setHoverEvent(
                        new HoverEvent(net.md_5.bungee.api.chat.HoverEvent.Action.SHOW_TEXT, TextComponent.fromLegacyText(Message.of(Messages.Click).done(var1)))
                     );
                     var1.sendMessage("");
                     ((Player)var1).spigot().sendMessage(var12);
                  }
               }
            }
         }
      }
   }

   private void spectateTargetPlayer(Player var1, RemotePlayer var2, RemoteArena var3) {
      if (var2.isLocal()) {
         Player var4 = var2.asBukkit();
         Arena var5 = var3 != null ? var3.getLocal() : null;
         if (var4 == null) {
            throw new RuntimeException("Bukkit player is null!");
         }

         if (var5 != null) {
            var5.addSpectator(var1, SpectateReason.LOCATE_PLAYER);
         } else {
            var1.setGameMode(GameMode.SPECTATOR);
            Service.teleportationProcessor.consumePendingTeleport(var1, var4.getLocation());
         }
      } else {
         RemotePlayer var6 = RemoteAPI.get().getOnlinePlayer(var1.getUniqueId());
         if (var6 == null) {
            return;
         }

         if (var3 != null) {
            var3.addSpectator(var6, SpectateReason.LOCATE_PLAYER, var3x -> {
               if (!var3x.wasSuccessful()) {
                  this.connectToTargetServer(var2, var6);
               }
            });
         } else {
            this.connectToTargetServer(var2, var6);
         }
      }
   }

   private void connectToTargetServer(RemotePlayer var1, RemotePlayer var2) {
      Message.of(Messages.Connecting_Server).send(var2);
      var2.connectTo(var1.getServer());
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      if (var2.length == 0) {
         return this.completePlayers(true);
      } else if (var2.length == 1) {
         return this.completePlayers(true, var2[0]);
      } else {
         return var2.length == 2 && var1 instanceof Player ? this.completeOptions(var2[1], "spectate") : Collections.emptyList();
      }
   }
}
