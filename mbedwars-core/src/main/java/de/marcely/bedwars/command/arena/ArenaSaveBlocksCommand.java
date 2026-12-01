package de.marcely.bedwars.command.arena;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import java.util.stream.Collectors;
import org.bukkit.scheduler.BukkitRunnable;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.regen.SaveBlocksOperation;
import de.marcely.bedwars.command.BaseCommandHandlerWrappedSender;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;

public final class ArenaSaveBlocksCommand extends BaseCommandHandlerWrappedSender {
   public void onFire(final CommandSenderWrapper var1, String var2, String[] var3) {
      if (var3.length == 0) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         String var4 = String.join(" ", var3);
         RemoteArena var5 = Service.arenasContainer.resolveRemoteArena(var4);
         if (var5 == null && var4.equals("*")) {
            final Queue var6 = Service.arenasContainer
               .getAll()
               .stream()
               .filter(var0 -> var0.getCloneInfo().isRoot() && var0.getRegenerationType().isNormal() && var0.getGameWorld() != null && var0.getStatus() == ArenaStatus.STOPPED)
               .collect(Collectors.toCollection(ArrayDeque::new));
            Message.of(Messages.ArenaBulk_PerformingAction).withPlaceholder("amount", StringUtil.formatNumber(var6.size())).send(var1);
            (new BukkitRunnable() {
               public void run() {
                  Arena var1x = (Arena)var6.poll();
                  if (var1x == null) {
                     this.cancel();
                  } else {
                     if (var1x.getApiArena().exists()) {
                        ArenaSaveBlocksCommand.this.saveArenaBlocks(var1x, var1);
                     }
                  }
               }
            }).runTaskTimer(MBedwars.instance, 30L, 20L);
         }

         if (var5 == null) {
            Messages.sendArenaNotFound(var1, var4);
         } else if (!var5.isLocal()) {
            this.forwardToRemoteServer(var1, var5, var3, 0, true);
         } else {
            Arena var8 = (Arena)var5.getLocal().getNative();
            if (var8.getCloneInfo().isClone()) {
               Message.of(Messages.ErrorAction_ArenaCloned).send(var1);
            } else if (!var8.getRegenerationType().isNormal()) {
               Message.of(Messages.ArenaType_NotSupported).withPlaceholder("type", var8.getRegenerationType().name()).withPlaceholder("name", var8.getName()).send(var1);
            } else if (var8.getGameWorld() == null) {
               String var7 = var8.getRegenerationType() == RegenerationType.REGION ? "setcorners" : "setworld";
               Message.of(Messages.Problem_Arena_World).withPlaceholder("arena", var8.getName()).send(var1);
               var1.sendMessage(Message.of(Messages.FixProblemWith).done(var1) + "/" + this.getBukkitLabel(var2) + " arena " + var7 + " " + var8.getName());
            } else if (var8.getStatus() != ArenaStatus.STOPPED) {
               Message.of(Messages.Arena_HasToBeStopped).withPlaceholder("arena", var8.getName()).withPlaceholder("command", "/bw arena setenabled " + var8.getName() + " false").send(var1);
            } else {
               this.saveArenaBlocks(var8, var1);
            }
         }
      }
   }

   private void saveArenaBlocks(Arena var1, CommandSenderWrapper var2) {
      SaveBlocksOperation.builder().arena(var1).executor(var2).successMessage(true).build().run();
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
