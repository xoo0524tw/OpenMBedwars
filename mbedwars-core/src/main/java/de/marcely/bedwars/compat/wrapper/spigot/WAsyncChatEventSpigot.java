package de.marcely.bedwars.compat.wrapper.spigot;

import java.util.Iterator;
import java.util.function.Consumer;
import lombok.Generated;
import org.apache.commons.lang.StringUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.compat.wrapper.WAbstractEventListener;
import de.marcely.bedwars.compat.wrapper.WAsyncChatEvent;

public final class WAsyncChatEventSpigot extends WAbstractEventListener<WAsyncChatEvent> {
   public WAsyncChatEventSpigot(Consumer<WAsyncChatEvent> var1, Plugin var2, EventPriority var3) {
      super(var1, var2, var3);
   }

   @Override
   protected boolean isTargetEvent(Event var1) {
      return var1 instanceof AsyncPlayerChatEvent;
   }

   protected WAsyncChatEvent wrapChatEvent(Event var1) {
      return new WAsyncChatEventSpigot.WrappedEvent((AsyncPlayerChatEvent)var1);
   }

   @Override
   protected WAsyncChatEvent wrapEvent(Event var1) {
      return this.wrapChatEvent(var1);
   }

   @Override
   protected HandlerList getHandlerList() {
      return AsyncPlayerChatEvent.getHandlerList();
   }

   public static final class WrappedEvent implements WAsyncChatEvent {
      private final AsyncPlayerChatEvent event;
      private String cachedPlainMessage;

      public Player getPlayer() {
         return this.event.getPlayer();
      }

      public Iterator<Player> getRecipients() {
         return this.event.getRecipients().iterator();
      }

      public String getPlainMessage() {
         return this.cachedPlainMessage == null ? (this.cachedPlainMessage = this.event.getMessage()) : this.cachedPlainMessage;
      }

      public boolean stripPrefix(String var1) {
         String var2 = this.getPlainMessage();
         if (!var2.startsWith(var1)) {
            return false;
         }

         String var3 = this.event.getMessage();
         String var4 = StringUtils.replaceOnce(var3, var1, "");
         if (var3.equals(var4)) {
            return false;
         }

         this.event.setMessage(var4);
         this.cachedPlainMessage = null;
         return true;
      }

      public void prependMessage(String var1) {
         this.event.setMessage(var1 + this.event.getMessage());
         this.cachedPlainMessage = null;
      }

      public WAsyncChatEventSpigot.WrappedEvent.a_ createSpigotFormatBuilder(String var1) {
         return new WAsyncChatEventSpigot.WrappedEvent.a_(var1);
      }

      @Override
      public de.marcely.bedwars.compat.wrapper.WAsyncChatEvent.FormatBuilder createFormatBuilder(String var1) {
         return this.createSpigotFormatBuilder(var1);
      }

      public boolean isCancelled() {
         return this.event.isCancelled();
      }

      public void setCancelled(boolean var1) {
         this.event.setCancelled(var1);
      }

      @Generated
      public WrappedEvent(AsyncPlayerChatEvent var1) {
         this.event = var1;
      }

      public final class a_ implements de.marcely.bedwars.compat.wrapper.WAsyncChatEvent.FormatBuilder {
         private String format;

         public void replacePlaceholders(Consumer<PlaceholderReplacer> var1) {
            PlaceholderReplacer var2 = PlaceholderReplacer.of(this.format);
            var1.accept(var2);
            this.format = var2.done();
         }

         public String getMessage() {
            return WAsyncChatEventSpigot.WrappedEvent.this.event.getMessage();
         }

         public String getFormat() {
            return WAsyncChatEventSpigot.WrappedEvent.this.event.getFormat();
         }

         public void escapeFormat() {
            this.format = this.format.replace("%", "%%");
         }

         public void apply() {
            WAsyncChatEventSpigot.WrappedEvent.this.event.setFormat(this.format);
         }

         @Generated
         public a_(String var2) {
            this.format = var2;
         }
      }
   }
}
