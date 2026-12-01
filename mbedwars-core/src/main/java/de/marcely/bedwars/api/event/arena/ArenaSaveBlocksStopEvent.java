package de.marcely.bedwars.api.event.arena;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.io.File;
import java.time.Duration;
import lombok.Generated;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ArenaSaveBlocksStopEvent extends Event implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final File file;
   private final Duration duration;
   private final CommandSenderWrapper executor;
   private final boolean success;

   public ArenaSaveBlocksStopEvent(Arena var1, File var2, Duration var3, @Nullable CommandSenderWrapper var4, boolean var5) {
      this.arena = var1;
      this.file = var2;
      this.duration = var3;
      this.executor = var4;
      this.success = var5;
   }

   public File getFile() {
      return this.file;
   }

   public Duration getDuration() {
      return this.duration;
   }

   @Nullable
   public CommandSenderWrapper getExecutor() {
      return this.executor;
   }

   public boolean isSuccess() {
      return this.success;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }

   @Generated
   public Arena getArena() {
      return this.arena;
   }
}
