package de.marcely.bedwars.compat.wrapper.paper;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import io.papermc.paper.chat.ChatRenderer;
import io.papermc.paper.event.player.AsyncChatEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import lombok.Generated;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.message.MiniComponentsUtil;
import de.marcely.bedwars.util.collection.FilteredIterator;
import de.marcely.bedwars.compat.wrapper.WAbstractEventListener;
import de.marcely.bedwars.compat.wrapper.WAsyncChatEvent;

public final class WAsyncChatEventPaper extends WAbstractEventListener<WAsyncChatEvent> {
   public WAsyncChatEventPaper(Consumer<WAsyncChatEvent> var1, Plugin var2, EventPriority var3) {
      super(var1, var2, var3);
   }

   @Override
   protected boolean isTargetEvent(Event var1) {
      return var1 instanceof AsyncChatEvent;
   }

   protected WAsyncChatEvent wrapChatEvent(Event var1) {
      return new WAsyncChatEventPaper.WrappedEvent((AsyncChatEvent)var1);
   }

   @Override
   protected WAsyncChatEvent wrapEvent(Event var1) {
      return this.wrapChatEvent(var1);
   }

   @Override
   protected HandlerList getHandlerList() {
      return AsyncChatEvent.getHandlerList();
   }

   public static Component replaceLiteral(Component var0, String var1, Component var2) {
      return var0.replaceText(var2x -> var2x.once().matchLiteral(var1).replacement(var2));
   }

   public static final class WrappedEvent implements WAsyncChatEvent {
      private final AsyncChatEvent event;
      private String cachedPlainMessage;

      public Player getPlayer() {
         return this.event.getPlayer();
      }

      public Iterator<Player> getRecipients() {
         return new FilteredIterator(this.event.viewers().iterator(), var0 -> var0 instanceof Player ? (Player)var0 : null);
      }

      public String getPlainMessage() {
         return this.cachedPlainMessage == null ? (this.cachedPlainMessage = PlainTextComponentSerializer.plainText().serialize(this.event.message())) : this.cachedPlainMessage;
      }

      public boolean stripPrefix(String var1) {
         Component var2 = stripPrefixFromComponent(this.event.message(), var1);
         if (var2 != null && var2 != Component.newline()) {
            this.event.message(var2);
            this.cachedPlainMessage = null;
            return true;
         } else {
            return false;
         }
      }

      @Nullable
      private static Component stripPrefixFromComponent(Component var0, String var1) {
         if (var0 instanceof TextComponent) {
            TextComponent var2 = (TextComponent)var0;
            String var3 = var2.content();
            if (!var3.isEmpty()) {
               if (!var3.startsWith(var1)) {
                  return Component.newline();
               }

               return var2.content(var3.substring(var1.length()));
            }
         }

         List<Component> var5 = var0.children();

         for (int var7 = 0; var7 < var5.size(); var7++) {
            Component var4 = stripPrefixFromComponent(var5.get(var7), var1);
            if (var4 != null) {
               if (var4 == Component.newline()) {
                  return Component.newline();
               }

               ArrayList<Component> var5c = new ArrayList<>(var5);
               var5c.set(var7, var4);
               return var0.children(var5c);
            }
         }

         return null;
      }

      public void prependMessage(String var1) {
         Component var2 = MiniComponentsUtil.deserialize(var1).append(this.event.message());
         this.event.message(var2);
         this.cachedPlainMessage = null;
      }

      public de.marcely.bedwars.compat.wrapper.WAsyncChatEvent.FormatBuilder createFormatBuilder(String var1) {
         return new WAsyncChatEventPaper.WrappedEvent.a_(var1);
      }

      public boolean isCancelled() {
         return this.event.isCancelled();
      }

      public void setCancelled(boolean var1) {
         this.event.setCancelled(var1);
      }

      @Generated
      public WrappedEvent(AsyncChatEvent var1) {
         this.event = var1;
      }

      public final class a_ implements de.marcely.bedwars.compat.wrapper.WAsyncChatEvent.FormatBuilder {
         private final PlaceholderReplacer replacer;
         private boolean usesMessagePlaceholder = false;
         private boolean usesFormatPlaceholder = false;

         public a_(String var2) {
            this.replacer = PlaceholderReplacer.of(var2);
         }

         public void replacePlaceholders(Consumer<PlaceholderReplacer> var1) {
            var1.accept(this.replacer);
         }

         public String getMessage() {
            this.usesMessagePlaceholder = true;
            return "<bw:msg>";
         }

         public String getFormat() {
            this.usesFormatPlaceholder = true;
            return "<bw:prev>";
         }

         public void escapeFormat() {
         }

         public void apply() {
            Component var1 = MiniComponentsUtil.deserialize(this.replacer.done());
            if (this.usesMessagePlaceholder) {
               var1 = WAsyncChatEventPaper.replaceLiteral(var1, "<bw:msg>", WAsyncChatEventPaper.WrappedEvent.this.event.message());
            }

            this.applyRenderer(var1);
         }

         private void applyRenderer(Component var1) {
            ChatRenderer var2 = WAsyncChatEventPaper.WrappedEvent.this.event.renderer();
            WAsyncChatEventPaper.WrappedEvent.this.event.renderer((var3, var4, var5, var6) -> {
               Component var7 = var1;
               if (this.usesFormatPlaceholder) {
                  var7 = WAsyncChatEventPaper.replaceLiteral(var7, "<bw:prev>", var2.render(var3, var4, var5, var6));
               }

               return var7;
            });
         }
      }
   }
}
