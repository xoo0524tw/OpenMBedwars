package de.marcely.bedwars.command.arena;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.event.arena.ArenaIssuesCheckEvent.Issue;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.command.BaseCommandHandlerWrappedSender;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;

public final class ArenaSetEnabledCommand extends BaseCommandHandlerWrappedSender {
   public void onFire(final CommandSenderWrapper var1, String var2, String[] var3) {
      if (var3.length < 2) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         final Boolean var4 = StringUtil.parseBoolean(var3[1]);
         if (var4 == null) {
            Message.of(Messages.Use_TrueOrFalse).send(var1);
         } else if (var3[0].equals("*")) {
            final AtomicReference var6 = new AtomicReference<>(
               (Queue)RemoteAPI.get().getArenas().stream().filter(RemoteArena::isLocal).collect(Collectors.toCollection(ArrayDeque::new))
            );
            Message.of(Messages.ArenaBulk_PerformingAction).withPlaceholder("amount", StringUtil.formatNumber(((Queue)var6.get()).size())).send(var1);
            (new BukkitRunnable() {
               public void run() {
                  RemoteArena var1x = (RemoteArena)((Queue)var6.get()).poll();
                  if (var1x == null) {
                     this.cancel();
                  } else {
                     if (var1x.exists()) {
                        ArenaSetEnabledCommand.this.setArenaEnabled(var1, var1x, var4, true);
                     }
                  }
               }
            }).runTaskTimer(MBedwars.instance, 30L, 3L);
         } else {
            RemoteArena var5 = Service.arenasContainer.resolveRemoteArena(var3[0]);
            if (var5 == null) {
               Messages.sendArenaNotFound(var1, var3[0]);
            } else {
               this.setArenaEnabled(var1, var5, var4, false);
            }
         }
      }
   }

   private void setArenaEnabled(CommandSenderWrapper var1, RemoteArena var2, boolean var3, boolean var4) {
      if (!var2.isLocal()) {
         this.forwardToRemoteServer(var1, var2, new String[]{var2.getRealName(), "" + var3}, 0);
      } else {
         this.setArenaEnabled(var1, (Arena)var2.getLocal().getNative(), var3, var4);
      }
   }

   private void setArenaEnabled(CommandSenderWrapper var1, Arena var2, boolean var3, boolean var4) {
      if (!var3) {
         if (var2.getStatus() != ArenaStatus.RUNNING && var2.getStatus() != ArenaStatus.END_LOBBY) {
            var2.setStatus(ArenaStatus.STOPPED);
            Message.of(Messages.Disabled_Arena).withPlaceholder("arena", var2.getName()).send(var1);
         } else if (var2.isSavingBlocks()) {
            Message.of(Messages.Regeneration_Fail_SavingBlocks).withPlaceholder("arena", var2.getName()).send(var1);
         } else {
            BukkitTask var8 = Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> Message.of(Messages.Disabling_Gracefully_Arena).withPlaceholder("arena", var2.getName()).send(var1), 8L);
            var2.regenerate(var3x -> {
               var2.setStatus(ArenaStatus.STOPPED);
               var8.cancel();
               Message.of(Messages.Disabled_Arena).withPlaceholder("arena", var2.getName()).send(var1);
            }, var1);
         }
      } else {
         Set<Issue> var5 = var2.checkIssues(var1, true);
         if (var5.isEmpty()) {
            var2.setStatus(ArenaStatus.LOBBY);
            Message.of(Messages.Enabled_Arena).withPlaceholder("arena", var2.getName()).send(var1);
         } else {
            var1.sendMessage(Message.of(Messages.FixProblemsBeforeEnabled).done(var1) + (var4 ? ChatColor.GRAY + " (" + var2.getName() + ")" : ""));

            for (Issue var7 : var5) {
               if (var7.getDetail() == null) {
                  var1.sendMessage(ChatColor.GRAY + "- " + ChatColor.RED + var7.getMessage());
               } else {
                  var1.sendMessage(ChatColor.GRAY + "- " + ChatColor.RED + var7.getMessage() + ChatColor.DARK_RED + " (" + var7.getDetail() + ")");
               }
            }
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSenderWrapper var1, String[] var2) {
      if (var2.length == 0) {
         return this.completeArenasOrWildcard();
      } else if (var2.length == 1) {
         return this.completeArenasOrWildcard(var2[0]);
      } else {
         return var2.length == 2 ? this.completeOptions(var2[1], "true", "false") : Collections.emptyList();
      }
   }
}
