package de.marcely.bedwars.command.arena;

import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.bukkit.ChatColor;
import de.marcely.bedwars.command.BaseCommandHandlerWrappedSender;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenaListCommand extends BaseCommandHandlerWrappedSender {
   public void onFire(CommandSenderWrapper var1, String var2, String[] var3) {
      boolean var4 = !RemoteAPI.get().isLocalOnly();
      if (var4) {
         Collection<? extends RemoteArena> var5 = RemoteAPI.get().getArenas(false);
         if (var5.isEmpty()) {
            var1.sendMessage(Message.of(Messages.List_Arenas_Remote).done(var1) + Message.of(Messages.None).done(var1));
         } else {
            AtomicBoolean var6 = new AtomicBoolean();
            var1.sendMessage(
               Message.of(Messages.List_Arenas_Remote).done(var1)
                  + "["
                  + var5.size()
                  + "] "
                  + var5.stream().sequential()
                     .map(var0 -> {
                        String var1x = var0.getName();
                        if (!var0.getRealName().equals(var0.getDisplayName())) {
                           var1x = var1x + " (" + var0.getDisplayName() + ")";
                        }

                        return var1x;
                     })
                     .sorted(Comparator.comparing(String::toLowerCase))
                     .map(var1x -> (var6.getAndSet(!var6.get()) ? ChatColor.GRAY : ChatColor.WHITE) + var1x)
                     .collect(Collectors.joining(" "))
            );
         }
      }

      Messages var7 = var4 ? Messages.List_Arenas_Local : Messages.List_Arenas;
      if (Service.arenasContainer.getAll().isEmpty()) {
         var1.sendMessage(Message.of(var7).done(var1) + Message.of(Messages.None).done(var1));
      } else {
         AtomicBoolean var8 = new AtomicBoolean();
         var1.sendMessage(
            Message.of(var7).done(var1)
               + "["
               + Service.arenasContainer.getAll().size()
               + "] "
               + String.join(
                  " ",
                  Service.arenasContainer.getAll().stream().sequential()
                     .map(var0 -> {
                        String var1x = var0.getName();
                        if (var0.hasCustomName()) {
                           var1x = var1x + " (" + var0.getCustomName() + ")";
                        }

                        return var1x;
                     })
                     .sorted(Comparator.comparing(String::toLowerCase))
                     .map(var1x -> (var8.getAndSet(!var8.get()) ? ChatColor.GRAY : ChatColor.WHITE) + var1x)
                     .toArray(String[]::new)
               )
         );
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSenderWrapper var1, String[] var2) {
      return Collections.emptyList();
   }

   public Integer getContentAmount(CommandSenderWrapper var1) {
      return RemoteAPI.get().getArenas().size();
   }
}
