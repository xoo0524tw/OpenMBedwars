package de.marcely.bedwars.tools.gui.type;

import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.tools.Validate;
import de.marcely.bedwars.tools.gui.GUI;
import de.marcely.bedwars.tools.gui.WriteListener;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class AnvilGUI implements GUI {
   private final List<Consumer<Player>> closeListeners = new ArrayList<>();
   private Map<Player, Inventory> openPlayers = new IdentityHashMap<>();
   private String title = "";
   private String defaultMessage;
   private Set<WriteListener> listeners = new HashSet<>();

   public AnvilGUI() {
      this("");
   }

   public AnvilGUI(String var1) {
      Validate.notNull(var1, "defaultMessage");
      this.defaultMessage = var1;
   }

   public void open(Player var1) {
      this.openPlayers.put(var1, BedwarsAPILayer.INSTANCE.open(this, var1));
   }

   public void closeAll() {
      for (Player var2 : this.openPlayers.keySet()) {
         var2.closeInventory();
      }

      this.openPlayers.clear();
   }

   public void setTitle(String var1) {
      Validate.notNull(var1, "title");
      this.title = var1;
   }

   public String getTitle() {
      return this.title;
   }

   public boolean areItemsMoveable() {
      return false;
   }

   public Collection<Player> getPlayers() {
      return Collections.unmodifiableCollection(this.openPlayers.keySet());
   }

   public boolean hasOpen(Player var1) {
      Validate.notNull(var1, "player");
      return this.openPlayers.containsKey(var1);
   }

   public boolean addCloseListener(Consumer<Player> var1) {
      Validate.notNull(var1, "callback");
      return this.closeListeners.contains(var1) ? false : this.closeListeners.add(var1);
   }

   public boolean removeCloseListener(Consumer<Player> var1) {
      Validate.notNull(var1, "callback");
      return this.closeListeners.remove(var1);
   }

   public void clear() {
   }

   public void onClose(Player var1) {
      this.openPlayers.remove(var1);
   }

   public String getDefaultMessage() {
      return this.defaultMessage;
   }

   public Set<WriteListener> getListeners() {
      return Collections.unmodifiableSet(this.listeners);
   }

   public boolean addListener(WriteListener var1) {
      Validate.notNull(var1, "listener");
      return this.listeners.add(var1);
   }

   public boolean removeListener(WriteListener var1) {
      return this.listeners.remove(var1);
   }

   @Generated
   public List<Consumer<Player>> getCloseListeners() {
      return this.closeListeners;
   }
}
