package de.marcely.bedwars.compat.wrapper;

import java.util.Iterator;
import java.util.function.Consumer;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;

public interface WAsyncChatEvent extends Cancellable {
   Player getPlayer();

   Iterator<Player> getRecipients();

   String getPlainMessage();

   boolean stripPrefix(String var1);

   void prependMessage(String var1);

   WAsyncChatEvent.FormatBuilder createFormatBuilder(String var1);

   interface FormatBuilder {
      void replacePlaceholders(Consumer<PlaceholderReplacer> var1);

      String getMessage();

      String getFormat();

      void escapeFormat();

      void apply();
   }
}
