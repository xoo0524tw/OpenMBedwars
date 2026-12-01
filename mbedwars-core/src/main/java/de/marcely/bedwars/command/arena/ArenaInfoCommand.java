package de.marcely.bedwars.command.arena;

import de.marcely.bedwars.core.Registry.PluginEntry;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.QuitPlayerMemory;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionVariable;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.HoverEvent.Action;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.command.BaseCommandHandlerWrappedSender;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;

public final class ArenaInfoCommand extends BaseCommandHandlerWrappedSender {
   public void onFire(CommandSenderWrapper var1, String var2, String[] var3) {
      if (var3.length < 1) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         String var4 = var3[0].contains("%") ? String.join(" ", var3) : var3[0];
         RemoteArena var5 = Service.arenasContainer.resolveRemoteArena(var4);
         if (var5 == null) {
            Messages.sendArenaNotFound(var1, var4);
         } else {
            String var6 = "";
            if (var3.length >= 2) {
               var6 = var3[var3.length - 1];
            }

            if (var6.equals("picker")) {
               this.sendPickerVariables(var5, var1);
            } else {
               this.sendArenaInfo(var5, var1, var3);
            }
         }
      }
   }

   private void sendHeader(RemoteArena var1, CommandSenderWrapper var2) {
      String var3 = var1.getDisplayName();
      if (!var1.getRealName().equals(var1.getDisplayName())) {
         var3 = var3 + " (Real name: " + var1.getName() + ")";
      }

      if (var2.isRemotePlayer() || !var1.isLocal()) {
         var3 = var3 + ChatColor.RED + " [REMOTE]";
      }

      var2.sendMessage(ChatColor.DARK_AQUA + "======== " + ChatColor.AQUA + var3 + ChatColor.DARK_AQUA + " ========");
   }

   private void sendArenaInfo(RemoteArena var1, CommandSenderWrapper var2, String[] var3) {
      if (!var1.isLocal()) {
         this.forwardToRemoteServer(var2, var1, var3, 0, true);
      } else {
         Arena var4 = (Arena)var1.getLocal().getNative();
         if (var2 instanceof Player) {
            if (var4.getRegenerationType() == RegenerationType.REGION) {
               for (int var5 = 0; var5 < 2; var5++) {
                  var2.sendMessage("");
               }
            } else {
               for (int var9 = 0; var9 < 4; var9++) {
                  var2.sendMessage("");
               }
            }
         }

         this.sendHeader(var1, var2);
         int var10 = var4.checkIssues(var2, false).size();
         if (var4.getCustomMode() != null) {
            var2.sendMessage(ChatColor.DARK_GREEN + "Custom Mode " + ChatColor.GREEN + var4.getCustomMode().getName());
         }

         if (var2.isRemotePlayer()) {
            var2.sendMessage(ChatColor.DARK_GREEN + "Server " + ChatColor.GREEN + RemoteAPI.get().getLocalServer().getBungeeChannelName());
         }

         if (var4.getCloneInfo().isClone()) {
            var2.sendMessage(ChatColor.DARK_GREEN + "Cloned from " + ChatColor.GREEN + var4.getCloneInfo().getParentArena().getName());
         }

         if (var4.getCloneInfo().isRoot() && var4.getRegenerationType().isNormal() && ConfigValue.auto_cloning_enabled) {
            var2.sendMessage(ChatColor.DARK_GREEN + "Clones " + ChatColor.GREEN + var4.getCloneInfo().getClones().size());
         }

         var2.sendMessage(ChatColor.DARK_GREEN + "Status " + ChatColor.GREEN + var4.getStatus().name());
         var2.sendMessage(ChatColor.DARK_GREEN + "World " + ChatColor.GREEN + (var4.getGameWorldName().equals("%notdefined") ? "Not defined yet" : var4.getGameWorldName()));
         if (var4.getStatus() == ArenaStatus.RUNNING && var4.hasTimer()) {
            var2.sendMessage(ChatColor.DARK_GREEN + "Time left " + ChatColor.GREEN + StringUtil.formatDuration(var4.getRemainingTime() * 1000L));
         }

         if (var4.getStatus().canHavePlayers()) {
            int var6 = RemoteAPI.get().getReservationsCount(var4.getApiArena());
            String var7 = ChatColor.DARK_GREEN + "Players " + ChatColor.GREEN + var4.getPlayersCount() + "/" + var4.getMaxPlayers();
            if (var6 >= 1) {
               var7 = var7 + " (" + var6 + " reserved)";
            }

            sendHoverList(var2, var7, var4.getPlayersHandler().getAll().stream().map(OfflinePlayer::getName));
         }

         var2.sendMessage(ChatColor.DARK_GREEN + "Minimum players " + ChatColor.GREEN + StringUtil.formatNumber(var4.getMinPlayers()));
         if (var4.getStatus().canHavePlayers() && var4.getStatus() != ArenaStatus.LOBBY) {
            sendHoverList(
               var2,
               ChatColor.DARK_GREEN + "Quit Players " + ChatColor.GREEN + StringUtil.formatNumber(var4.getQuitPlayerMemories().size()),
               var4.getQuitPlayerMemories().values().stream().map(QuitPlayerMemory::getUsername)
            );
            Collection<Player> var11 = var4.getSpectators();
            sendHoverList(var2, ChatColor.DARK_GREEN + "Spectators " + ChatColor.GREEN + StringUtil.formatNumber(var11.size()), var11.stream().map(OfflinePlayer::getName));
         }

         if (var4.getRegenerationType().isNormal()) {
            var2.sendMessage(ChatColor.DARK_GREEN + "Players per team " + ChatColor.GREEN + StringUtil.formatNumber(var4.getPlayersPerTeam()));
            var2.sendMessage(ChatColor.DARK_GREEN + "Teams amount " + ChatColor.GREEN + StringUtil.formatNumber(var4.getTeamsHandler().getEnabledTeams().size()));
            var2.sendMessage(ChatColor.DARK_GREEN + "Spawners amount " + ChatColor.GREEN + StringUtil.formatNumber(var4.getSpawners().size()));
         }

         var2.sendMessage(ChatColor.DARK_GREEN + "Regeneration type " + ChatColor.GREEN + var4.getRegenerationType().getId());
         var2.sendMessage(ChatColor.DARK_GREEN + "Is Sleeping " + ChatColor.GREEN + var4.isIdle());
         var2.sendMessage(ChatColor.DARK_GREEN + "Issues amount: " + ChatColor.GREEN + (var10 >= 1 ? StringUtil.formatNumber(var10) : "None"));
         if (var4.getRegenerationType().isNormal()) {
            StringBuilder var12 = new StringBuilder();
            double var13 = Math.round(var4.getEstimatedRegenDuration() * 100.0) / 100.0;
            var12.append("~").append(StringUtil.formatNumber(var13)).append("s");
            if (var4.getRegenDurationsHistory().isEmpty()) {
               var12.append(" (Guessed)");
            } else if (var4.getRegenDurationsHistory().remainingCapacity() >= 1) {
               var12.append(" (Imprecise average)");
            } else {
               var12.append(" (Precise average)");
            }

            var2.sendMessage(ChatColor.DARK_GREEN + "Regeneration time " + ChatColor.GREEN + var12.toString());
         }

         if (var4.getRegenerationType() == RegenerationType.REGION) {
            var2.sendMessage(
               ChatColor.DARK_GREEN + "Pos Min " + ChatColor.GREEN + "X" + var4.getMinCorner().getBlockX() + " Y" + var4.getMinCorner().getBlockY() + " Z" + var4.getMinCorner().getBlockZ()
            );
            var2.sendMessage(
               ChatColor.DARK_GREEN + "Pos Max " + ChatColor.GREEN + "X" + var4.getMaxCorner().getBlockX() + " Y" + var4.getMaxCorner().getBlockY() + " Z" + var4.getMaxCorner().getBlockZ()
            );
         }

         if (var4.getRegenerationType() == RegenerationType.WORLD) {
            var2.sendMessage(ChatColor.DARK_GREEN + "World format " + ChatColor.GREEN + (var4.usesCustomWorldFormat() ? var4.getCustomWorldFormat().getPluginName() : "Vanilla"));
         }
      }
   }

   private void sendPickerVariables(RemoteArena var1, CommandSenderWrapper var2) {
      this.sendHeader(var1, var2);

      for (ArenaConditionVariable var5 : Registry.ARENA_CONDITION_VARIABLE
         .getValues()
         .stream()
         .map(PluginEntry::get)
         .sorted(Comparator.comparing(ArenaConditionVariable::getName))
         .collect(Collectors.toList())) {
         String var6 = var5.getName();
         String var7 = var5.getValue(var1).toString();
         var2.sendMessage(ChatColor.DARK_GREEN + var6 + " " + ChatColor.GREEN + var7);
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSenderWrapper var1, String[] var2) {
      if (var2.length == 0) {
         return this.completeArenas();
      } else {
         return var2.length == 1 ? this.completeArenas(var2[0]) : this.completeOptions(var2[1], "picker");
      }
   }

   private static void sendHoverList(CommandSenderWrapper var0, String var1, Stream<String> var2) {
      AtomicBoolean var3 = new AtomicBoolean();
      sendHoverText(
         var0,
         var1,
         var2.sequential()
            .sorted(Comparator.comparing(String::toLowerCase))
            .map(var1x -> (var3.getAndSet(!var3.get()) ? ChatColor.GRAY : ChatColor.WHITE) + var1x)
            .collect(Collectors.joining(" "))
      );
   }

   private static void sendHoverText(CommandSenderWrapper var0, String var1, String var2) {
      TextComponent var3 = new TextComponent(TextComponent.fromLegacyText(var1));
      var3.setHoverEvent(new HoverEvent(Action.SHOW_TEXT, TextComponent.fromLegacyText(var2)));
      var0.sendMessage(new BaseComponent[]{var3});
   }
}
