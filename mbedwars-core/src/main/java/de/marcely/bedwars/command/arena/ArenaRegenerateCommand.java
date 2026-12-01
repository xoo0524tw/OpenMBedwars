package de.marcely.bedwars.command.arena;

import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.command.BaseCommandHandlerWrappedSender;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;

public final class ArenaRegenerateCommand extends BaseCommandHandlerWrappedSender {
   public void onFire(final CommandSenderWrapper var1, String var2, String[] var3) {
      if (var3.length == 0) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         String var4 = String.join(" ", var3);
         RemoteArena var5 = Service.arenasContainer.resolveRemoteArena(var4);
         if (var5 == null && var4.equals("*")) {
            final ArrayDeque var7 = new ArrayDeque(Service.arenasContainer.getAll());
            Message.of(Messages.ArenaBulk_PerformingAction).withPlaceholder("amount", StringUtil.formatNumber(var7.size())).send(var1);
            (new BukkitRunnable() {
               public void run() {
                  Arena var1x = (Arena)var7.poll();
                  if (var1x == null) {
                     this.cancel();
                  } else {
                     if (var1x.getApiArena().exists()) {
                        ArenaRegenerateCommand.this.regenerateArena(var1x, var1, false);
                     }
                  }
               }
            }).runTaskTimer(MBedwars.instance, 30L, 3L);
         } else if (var5 == null) {
            Messages.sendArenaNotFound(var1, var4);
         } else if (!var5.isLocal()) {
            this.forwardToRemoteServer(var1, var5, var3, 0, true);
         } else {
            Arena var6 = (Arena)var5.getLocal().getNative();
            this.regenerateArena(var6, var1, true);
         }
      }
   }

   private void regenerateArena(Arena var1, CommandSenderWrapper var2, boolean var3) {
      if (!var1.getRegenerationType().isNormal()) {
         if (var3) {
            Message.of(Messages.ArenaType_NotSupported).withPlaceholder("type", var1.getRegenerationType().name()).withPlaceholder("name", var1.getName()).send(var2);
         }
      } else if (var1.isSavingBlocks()) {
         Message.of(Messages.Regeneration_Fail_SavingBlocks).withPlaceholder("arena", var1.getName()).send(var2);
      } else if (var1.isInRegenerationQueue()) {
         Message.of(Messages.Reseting_Start_Failed_AlreadyRunning).withPlaceholder("arena", var1.getName()).send(var2);
      } else {
         AtomicBoolean var4 = new AtomicBoolean();
         var1.regenerate(
            var3x -> {
               Messages var4x = null;
               var4.set(true);
               if (var3x.isSuccess()) {
                  var4x = Messages.Regeneration_Done;
               } else if (var3x.isCancelled()) {
                  var4x = Messages.Regeneration_Stopped;
               } else if (var3x.getFailReason() != null) {
                  var4x = Messages.Regeneration_Fail;
               } else {
                  var4x = Messages.Reseting_Start_Failed;
               }

               Message.of(var4x)
                  .withPlaceholder("arena", var1.getName())
                  .withPlaceholder("time", StringUtil.formatNumber(var3x.getDuration().toMillis() / 1000.0))
                  .withPlaceholder("error", var3x.getFailReason())
                  .send(var2);
            },
            var2
         );
         Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> {
            if (!var4.get()) {
               Message.of(Messages.Reseting_Now).withPlaceholder("arena", var1.getName()).send(var2);
            }
         }, 1L);
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSenderWrapper var1, String[] var2) {
      if (var2.length == 0) {
         return this.completeArenasOrWildcard();
      } else {
         return var2.length == 1 ? this.completeArenasOrWildcard(var2[0]) : Collections.emptyList();
      }
   }
}
