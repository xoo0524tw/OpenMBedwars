package de.marcely.bedwars.api.arena;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class QueuedCloningArena {
   private final Arena arena;
   private final Integer playersPerTeam;
   private final boolean ignoreLimits;
   private final List<Consumer<Optional<Arena>>> callbacks;

   public QueuedCloningArena(Arena var1) {
      this(var1, null, false, null);
   }

   public QueuedCloningArena(Arena var1, @Nullable Integer var2, boolean var3, @Nullable Consumer<Optional<Arena>> var4) {
      Validate.notNull(var1, "arena");
      Validate.isTrue(var2 == null || var2 >= 1, "playersPerTeam must be either null or >= 1");
      this.arena = var1;
      this.playersPerTeam = var2;
      this.ignoreLimits = var3;
      this.callbacks = new ArrayList<>(5);
      if (var4 != null) {
         this.callbacks.add(var4);
      }
   }

   public Arena getArena() {
      return this.arena;
   }

   @Nullable
   public Integer getApplyingPlayersPerTeam() {
      return this.playersPerTeam;
   }

   public boolean isIgnoringLimits() {
      return this.ignoreLimits;
   }

   public List<Consumer<Optional<Arena>>> getCallbacks() {
      return Collections.unmodifiableList(this.callbacks);
   }

   public void addCallback(Consumer<Optional<Arena>> var1) {
      Validate.notNull(var1, "callback");
      this.callbacks.add(var1);
   }
}
