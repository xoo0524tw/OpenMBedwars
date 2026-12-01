package de.marcely.bedwars.command.admin;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ReloadCommand extends BaseCommandHandler {
   public final Collection<ReloadCommand.PendingConfirmation> pendingConfirmations = new CopyOnWriteArrayList<>();

   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (!Service.pluginConfigsLoader.isActive() && Service.pluginConfigsLoader.isLoaded()) {
         ReloadCommand.PendingConfirmation var4 = this.findPendingConfirmation(var1);
         if (var4 == null) {
            boolean var5 = Service.arenasContainer.getActiveArenas().stream().anyMatch(var0 -> var0.getStatus() == ArenaStatus.RUNNING);
            if (var5) {
               Message.of(Messages.Configurations_Reload_Confirm).send(var1);
               this.pendingConfirmations.add(new ReloadCommand.PendingConfirmation(var1, Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> this.findPendingConfirmation(var1), 600L)));
               return;
            }
         } else {
            var4.expirationTask.cancel();
         }

         Message.of(Messages.Configurations_Reload_Start).send(var1);
         if (!MBedwars.instance.reload(var1)) {
            Message.of(Messages.Configurations_Reload_AlreadyLoading).send(var1);
         }
      } else {
         Message.of(Messages.Configurations_Reload_AlreadyLoading).send(var1);
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return Collections.emptyList();
   }

   @Nullable
   private ReloadCommand.PendingConfirmation findPendingConfirmation(CommandSender var1) {
      for (ReloadCommand.PendingConfirmation var3 : this.pendingConfirmations) {
         if (var3.sender.equals(var1)) {
            return var3;
         }
      }

      return null;
   }

   public static final class PendingConfirmation {
      public final CommandSender sender;
      public final BukkitTask expirationTask;

      @Generated
      public PendingConfirmation(CommandSender var1, BukkitTask var2) {
         this.sender = var1;
         this.expirationTask = var2;
      }
   }
}
