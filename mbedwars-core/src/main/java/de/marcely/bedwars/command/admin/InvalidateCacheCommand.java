package de.marcely.bedwars.command.admin;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.bukkit.command.CommandSender;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class InvalidateCacheCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      AtomicInteger var4 = new AtomicInteger(3);
      AtomicInteger var5 = new AtomicInteger();
      AtomicInteger var6 = new AtomicInteger();
      AtomicInteger var7 = new AtomicInteger();
      Runnable var8 = () -> {
         if (var4.decrementAndGet() == 0) {
            boolean var5x = var5.get() == 0 && var6.get() == 0 && var7.get() == 0;
            if (var5x) {
               Message.of(Messages.InvalidateCache_AlreadyEmpty).send(var1);
            } else {
               Message.of(Messages.InvalidateCache).withPlaceholder("stats", var5.get()).withPlaceholder("achievements", var7.get()).withPlaceholder("properties", var6.get()).send(var1);
            }
         }
      };
      Service.playerStatsStorage.unloadAllCached(var2x -> {
         var5.set(var2x);
         var8.run();
      });
      Service.playerPropertiesStorage.unloadAllCached(var2x -> {
         var6.set(var2x);
         var8.run();
      });
      Service.playerAchievementsStorage.unloadAllCached(var2x -> {
         var7.set(var2x);
         var8.run();
      });
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return Collections.emptyList();
   }
}
