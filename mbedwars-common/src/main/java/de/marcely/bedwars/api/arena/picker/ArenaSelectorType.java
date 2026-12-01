package de.marcely.bedwars.api.arena.picker;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.api.remote.RemoteServer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

public enum ArenaSelectorType {
   RANDOM((var0, var1) -> var0.isEmpty() ? null : var0.get(ThreadLocalRandom.current().nextInt(var0.size()))),
   BEST(
      (var0, var1) -> {
         if (var0.isEmpty()) {
            return null;
         }

         if (var0.size() == 1) {
            return var0.get(0);
         }

         RemoteArena var2 = var0.get(0);
         var0.removeIf(var0x -> var0x.getPlayersCount() >= var0x.getMaxPlayers());
         int var3 = var0.stream().map(var0x -> var0x.getPlayersCount()).mapToInt(var0x -> var0x).max().orElse(-1);
         var0.removeIf(var1x -> var1x.getPlayersCount() != var3);
         if (var0.isEmpty()) {
            return var2;
         }

         if (var0.size() == 1) {
            return var0.get(0);
         }

         if (RemoteAPI.get().getServers().size() >= 2) {
            RemoteServer var4 = var0.stream()
               .<RemoteServer>map(RemoteArena::getRemoteServer)
               .min(Comparator.comparingInt(RemoteServer::getPlayersCount))
               .orElse(null);
            if (var4 != null) {
               var0.removeIf(var1x -> var1x.getRemoteServer() != var4);
            }
         }

         return var1 != null && var0.contains(var1) ? var1 : var0.get(ThreadLocalRandom.current().nextInt(var0.size()));
      }
   ),
   BEST_PREFER_NON_VOTING((var0, var1) -> {
      if (var0.isEmpty()) {
         return null;
      }

      List var2 = var0.stream().filter(var0x -> var0x.getRegenerationType() != RegenerationType.VOTING).collect(Collectors.toCollection(ArrayList::new));
      if (!var2.isEmpty()) {
         return BEST.instance.run(var2, var1);
      }

      List var3 = var0.stream().filter(var0x -> var0x.getRegenerationType() == RegenerationType.VOTING).collect(Collectors.toCollection(ArrayList::new));
      return BEST.instance.run(var3, var1);
   }),
   BEST_PREFER_RUNNING((var0, var1) -> {
      if (var0.isEmpty()) {
         return null;
      }

      List var2 = var0.stream().filter(var0x -> var0x.getStatus() == ArenaStatus.RUNNING).collect(Collectors.toCollection(ArrayList::new));
      if (!var2.isEmpty()) {
         return BEST.instance.run(var2, var1);
      }

      List var3 = var0.stream().filter(var0x -> var0x.getStatus() != ArenaStatus.RUNNING).collect(Collectors.toCollection(ArrayList::new));
      return BEST.instance.run(var3, var1);
   }),
   PLUGIN;

   public final BiFunction<List<? extends RemoteArena>, RemoteArena, RemoteArena> executor;
   public ArenaSelector instance;

   ArenaSelectorType(BiFunction<List<? extends RemoteArena>, RemoteArena, RemoteArena> var3) {
      this.executor = var3;
   }

   ArenaSelectorType() {
      this.executor = null;
   }

   @Nullable
   public ArenaSelector getInstance() {
      return this.instance;
   }
}
