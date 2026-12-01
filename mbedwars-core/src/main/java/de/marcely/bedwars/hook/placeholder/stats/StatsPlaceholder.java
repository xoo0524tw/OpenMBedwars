package de.marcely.bedwars.hook.placeholder.stats;

import de.marcely.bedwars.api.player.PlayerStatSet;
import de.marcely.bedwars.api.player.PlayerStats;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.hook.placeholder.Placeholder;

public final class StatsPlaceholder extends Placeholder {
   public final PlayerStatSet Dj;

   public StatsPlaceholder(PlayerStatSet var1) {
      this(var1, var1.getId());
   }

   public StatsPlaceholder(PlayerStatSet var1, String var2) {
      super("stats-" + var2);
      this.Dj = var1;
   }

   @Override
   public boolean requiresPlayer() {
      return true;
   }

   @Override
   public String resolve(Player var1) {
      return this.resolveRelational(var1, var1);
   }

   @Override
   public String resolveRelational(Player var1, Player var2) {
      Optional var3 = Service.playerStatsStorage.getCached(var2);
      if (var3.isPresent()) {
         return this.Dj.getDisplayedValue((PlayerStats)var3.get());
      }

      if (Bukkit.isPrimaryThread()) {
         Service.playerStatsStorage.getOrLoad(var2, var0 -> {});
         return getLoadingText(var1);
      }

      CountDownLatch var7 = new CountDownLatch(1);
      AtomicReference var4 = new AtomicReference();
      Service.playerStatsStorage.getOrLoad(var2, var2x -> {
         var4.set(var2x);
         var7.countDown();
      });

      try {
         var7.await(50L, TimeUnit.MILLISECONDS);
      } catch (InterruptedException var6) {
      }

      return var4.get() != null ? this.Dj.getDisplayedValue((PlayerStats)var4.get()) : getLoadingText(var1);
   }

   private static String getLoadingText(@Nullable Player var0) {
      String var1 = Message.of(Messages.PlaceholderAPI_Stats_Loading).done(var0);
      return var1.isEmpty() ? null : var1;
   }
}
