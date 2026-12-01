package de.marcely.bedwars.network.http;

import de.marcely.bedwars.network.http.SkinTexturePlayerProperty.StoredSkin;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Either;
import de.marcely.bedwars.tools.Skin;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.stats.PlayerProperties;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;

public final class SkinFetcher {
   private final Map<UUID, Collection<Consumer<Optional<Skin>>>> pendingRequests = new HashMap<>();
   private final Object lock = new Object();

   @Nullable
   public Skin fetchSync(Either<UUID, Player> var1) {
      AtomicReference var2 = new AtomicReference();
      this.fetchAsync(var1, var1x -> var1x.ifPresent(var2::set));
      return (Skin)var2.get();
   }

   public void fetchAsync(Either<UUID, Player> var1, Consumer<Optional<Skin>> var2) {
      Player var3 = var1.hasRight() ? (Player)var1.right() : Bukkit.getPlayer((UUID)var1.left());
      UUID var4 = var1.hasLeft() ? (UUID)var1.left() : var3.getUniqueId();
      if (var3 != null) {
         Skin var5 = Version.getHandler().getPlayerSkin(var3);
         if (var5 != null) {
            Service.playerPropertiesStorage.getOrLoad(var3, var1x -> SkinTexturePlayerProperty.saveSkin(var1x, var5));
            var2.accept(Optional.of(var5));
            return;
         }
      }

      AtomicBoolean var9 = new AtomicBoolean();
      synchronized (this.lock) {
         this.pendingRequests.compute(var4, (var2x, var3x) -> {
            if (var3x == null) {
               var9.set(true);
               var3x = new LinkedList<>();
            }

            var3x.add(Service.synchronizer.wrapConsumer(var2));
            return var3x;
         });
      }

      if (var9.get()) {
         fetchByUUID(var4, var2x -> {
            Collection<Consumer<Optional<Skin>>> var3x;
            synchronized (this.lock) {
               var3x = this.pendingRequests.remove(var4);
            }

            var3x.forEach(var1xx -> var1xx.accept(var2x));
         });
      }
   }

   public static void fetchByUUID(UUID var0, Consumer<Optional<Skin>> var1) {
      Service.playerPropertiesStorage.getOrLoad(var0, var1x -> {
         StoredSkin var2 = SkinTexturePlayerProperty.loadSkin(var1x);
         Skin var3 = var2.getSkin();
         if (var3 == null || !Bukkit.getOnlineMode() && var2.isExpired()) {
            fetchFromMojang(var1x, var3, var1);
         } else {
            var1.accept(Optional.of(var3));
         }
      });
   }

   private static void fetchFromMojang(PlayerProperties var0, @Nullable Skin var1, Consumer<Optional<Skin>> var2) {
      if (!MBedwars.getState().isTaskable()) {
         var2.accept(Optional.ofNullable(var1));
      } else {
         Bukkit.getScheduler().runTaskAsynchronously(MBedwars.instance, () -> {
            Response var3 = null;
            Skin var4 = null;

            try {
               UUID var5;
               if (Bukkit.getOnlineMode()) {
                  var5 = var0.getPlayerUUID();
               } else {
                  Either var12 = resolveOnlineUUID(var0);
                  if (!var12.hasLeft()) {
                     if ((Boolean)var12.right()) {
                        var4 = Skin.STEVE;
                     }

                     return;
                  }

                  var5 = (UUID)var12.left();
               }

               var3 = MojangAPI.fetchSkin(var5);
               if (var3 == null) {
                  return;
               }

               if (!var3.rateLimited) {
                  var4 = (Skin)var3.parse();
                  return;
               }

               var4 = Skin.STEVE;
            } catch (Exception var10) {
               String var6 = var3 != null ? var3.getUrl() : "unknown";
               Console.warn("Tried to fetch API for skin, url used: " + var6);
               var10.printStackTrace();
               return;
            } finally {
               if (var4 != null) {
                  SkinTexturePlayerProperty.saveSkin(var0, var4);
               }

               var2.accept(Optional.ofNullable(var4 != null ? var4 : var1));
            }
         });
      }
   }

   private static Either<UUID, Boolean> resolveOnlineUUID(PlayerProperties var0) {
      String var1 = (String)var0.get("bedwars:username").orElse(null);
      if (var1 == null) {
         OfflinePlayer var2 = Bukkit.getOfflinePlayer(var0.getPlayerUUID());
         var1 = var2.getName();
      }

      if (var1 == null) {
         return Either.right(false);
      }

      Response var4 = MojangAPI.fetchUUID(var1);
      if (var4 == null) {
         return Either.right(false);
      }

      if (var4.rateLimited) {
         return Either.right(true);
      }

      Optional var3 = (Optional)var4.parse();
      return !var3.isPresent() ? Either.right(true) : Either.left((UUID)var3.get());
   }
}
