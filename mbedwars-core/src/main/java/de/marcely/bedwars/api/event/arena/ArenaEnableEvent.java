package de.marcely.bedwars.api.event.arena;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.Set;
import org.bukkit.event.HandlerList;

public class ArenaEnableEvent extends ArenaIssuesCheckEvent {
   public ArenaEnableEvent(Arena var1, Set<ArenaIssuesCheckEvent.Issue> var2, @Nullable CommandSenderWrapper var3) {
      super(var1, var2, var3);
   }

   @Override
   public HandlerList getHandlers() {
      return ArenaIssuesCheckEvent.getHandlerList();
   }

   public static HandlerList getHandlerList() {
      return ArenaIssuesCheckEvent.getHandlerList();
   }
}
