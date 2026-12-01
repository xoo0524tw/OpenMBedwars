package de.marcely.bedwars.arena.clone;

import de.marcely.bedwars.api.arena.QueuedCloningArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.arena.Arena;

public final class NativeQueuedCloningArena extends QueuedCloningArena {
   public final Arena arena;

   public NativeQueuedCloningArena(QueuedCloningArena var1) {
      super(var1.getArena(), var1.getApplyingPlayersPerTeam(), var1.isIgnoringLimits(), null);

      for (Consumer var3 : var1.getCallbacks()) {
         this.addCallback(var3);
      }

      this.arena = (Arena)var1.getArena().getNative();
   }

   public NativeQueuedCloningArena(Arena var1, @Nullable Integer var2) {
      this(new QueuedCloningArena(var1.getApiArena(), var2, false, null));
   }

   public void completeCallbacks(@Nullable Arena var1) {
      List<Consumer<Optional<de.marcely.bedwars.api.arena.Arena>>> var2 = this.getCallbacks();
      if (!var2.isEmpty()) {
         Service.synchronizer.runOnMainThread(() -> {
            for (Consumer<Optional<de.marcely.bedwars.api.arena.Arena>> var3 : var2) {
               try {
                  if (var1 != null) {
                     var3.accept(Optional.of(var1.getApiArena()));
                  } else {
                     var3.accept(Optional.empty());
                  }
               } catch (Throwable var5) {
                  var5.printStackTrace();
               }
            }
         });
      }
   }
}
