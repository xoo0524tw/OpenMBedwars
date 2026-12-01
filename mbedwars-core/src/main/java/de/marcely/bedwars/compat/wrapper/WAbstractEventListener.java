package de.marcely.bedwars.compat.wrapper;

import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.event.Event;
import org.bukkit.event.EventException;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;

public abstract class WAbstractEventListener<Wrapped> implements Listener {
   private final Consumer<Wrapped> handler;
   private final RegisteredListener registeredListener;

   public WAbstractEventListener(Consumer<Wrapped> var1, Plugin var2, EventPriority var3) {
      this.handler = var1;
      this.registeredListener = new RegisteredListener(this, this::executeEvent, var3, var2, false);
   }

   protected abstract boolean isTargetEvent(Event var1);

   protected abstract Wrapped wrapEvent(Event var1);

   protected abstract HandlerList getHandlerList();

   private void executeEvent(Listener var1, Event var2) { try {
      try {
         if (this.isTargetEvent(var2)) {
            this.handler.accept(this.wrapEvent(var2));
         }
      } catch (Throwable var4) {
         throw new EventException(var4);
      }
    } catch (Throwable _st) { throw WAbstractEventListener._sneakyThrow(_st); } }

   public void register() {
      this.getHandlerList().register(this.registeredListener);
   }

   public void unregister() {
      this.getHandlerList().unregister(this.registeredListener);
   }

   @Generated
   public RegisteredListener getRegisteredListener() {
      return this.registeredListener;
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
