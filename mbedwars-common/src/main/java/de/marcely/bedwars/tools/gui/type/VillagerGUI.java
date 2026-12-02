package de.marcely.bedwars.tools.gui.type;

import de.marcely.bedwars.api.event.player.PlayerTradeVillagerGUIEvent;
import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import de.marcely.bedwars.tools.gui.GUI;
import de.marcely.bedwars.tools.gui.VillagerOffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.entity.Player;

public class VillagerGUI implements GUI {
   private final List<Consumer<Player>> closeListeners = new ArrayList<>();
   private Set<Player> openPlayers = new HashSet<>();
   private String title;
   private Set<VillagerOffer> offers = new LinkedHashSet<>();
   private Set<Consumer<PlayerTradeVillagerGUIEvent>> tradeListeners = new LinkedHashSet<>();

   public VillagerGUI() {
      this("");
   }

   public VillagerGUI(String var1) {
      Validate.notNull(var1, "title");
      this.title = var1;
   }

   public void open(Player var1) {
      BedwarsAPILayer.INSTANCE.open(this, var1);
      this.openPlayers.add(var1);
   }

   public void closeAll() {
      for (Player var2 : this.openPlayers) {
         var2.closeInventory();
      }

      this.openPlayers.clear();
   }

   public void setTitle(String var1) {
      Validate.notNull(var1, "title");
   }

   public String getTitle() {
      return this.title;
   }

   public boolean areItemsMoveable() {
      return true;
   }

   public Collection<Player> getPlayers() {
      return Collections.unmodifiableCollection(this.openPlayers);
   }

   public boolean hasOpen(Player var1) {
      Validate.notNull(var1, "player");
      return this.openPlayers.contains(var1);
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
      this.offers.clear();
   }

   public final void onClose(Player var1) {
      this.openPlayers.remove(var1);
   }

   public Set<VillagerOffer> getOffers() {
      return Collections.unmodifiableSet(this.offers);
   }

   @Nullable
   public VillagerOffer getOffer(UUID var1) {
      for (VillagerOffer var3 : this.offers) {
         if (var3.getId().equals(var1)) {
            return var3;
         }
      }

      return null;
   }

   public boolean addOffer(VillagerOffer var1) {
      Validate.notNull(var1, "offer");
      return this.offers.add(var1);
   }

   public boolean removeOffer(VillagerOffer var1) {
      return this.offers.remove(var1);
   }

   public Set<Consumer<PlayerTradeVillagerGUIEvent>> getTradeListeners() {
      return this.tradeListeners;
   }

   public boolean registerTradeListener(Consumer<PlayerTradeVillagerGUIEvent> var1) {
      return this.tradeListeners.add(var1);
   }

   public boolean unregisterTradeListener(Consumer<PlayerTradeVillagerGUIEvent> var1) {
      return this.tradeListeners.remove(var1);
   }

   @Generated
   public List<Consumer<Player>> getCloseListeners() {
      return this.closeListeners;
   }
}
