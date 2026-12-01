package de.marcely.bedwars.api.arena.picker.condition;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.remote.RemoteArena;
import java.util.Iterator;

public abstract class ArenaCondition {
   public static final ArenaCondition ALWAYS_TRUE = ArenaConditionGroup.or(new ArenaCondition[0]);

   public abstract boolean check(Arena var1);

   public abstract boolean check(RemoteArena var1);

   public final void filterLocalArenas(Iterable<Arena> var1) {
      Iterator var2 = var1.iterator();

      while (var2.hasNext()) {
         if (!this.check((Arena)var2.next())) {
            var2.remove();
         }
      }
   }

   public final void filterRemoteArenas(Iterable<RemoteArena> var1) {
      Iterator var2 = var1.iterator();

      while (var2.hasNext()) {
         if (!this.check((RemoteArena)var2.next())) {
            var2.remove();
         }
      }
   }
}
