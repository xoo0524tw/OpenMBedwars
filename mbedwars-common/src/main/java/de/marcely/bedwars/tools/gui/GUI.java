package de.marcely.bedwars.tools.gui;

import java.util.Collection;
import java.util.function.Consumer;
import org.bukkit.entity.Player;

public interface GUI {
   void open(Player var1);

   void closeAll();

   void setTitle(String var1);

   String getTitle();

   boolean areItemsMoveable();

   default boolean ignoresCancelEvent() {
      return false;
   }

   Collection<Player> getPlayers();

   boolean hasOpen(Player var1);

   boolean addCloseListener(Consumer<Player> var1);

   boolean removeCloseListener(Consumer<Player> var1);

   Collection<Consumer<Player>> getCloseListeners();

   void clear();

   @Deprecated
   default void onClose(Player var1) {
   }
}
