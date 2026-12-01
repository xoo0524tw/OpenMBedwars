package de.marcely.bedwars.api.event;

import de.marcely.bedwars.api.MigrationProcess;
import de.marcely.bedwars.tools.Validate;
import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class MigrationProcessRunEvent extends Event implements Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final MigrationProcess process;
   private final Collection<CountDownLatch> haltLatches = new CopyOnWriteArrayList<>();
   private boolean cancel = false;

   public MigrationProcessRunEvent(MigrationProcess var1) {
      this.process = var1;
   }

   public MigrationProcess getProcess() {
      return this.process;
   }

   public void addHaltLatch(CountDownLatch var1) {
      Validate.notNull(var1, "latch");
      this.haltLatches.add(var1);
   }

   public Collection<CountDownLatch> getHaltLatches() {
      return Collections.unmodifiableCollection(this.haltLatches);
   }

   public void setCancelled(boolean var1) {
      this.cancel = var1;
   }

   public boolean isCancelled() {
      return this.cancel;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
