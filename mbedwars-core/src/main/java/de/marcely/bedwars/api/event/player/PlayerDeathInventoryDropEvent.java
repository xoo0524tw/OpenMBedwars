package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Helper;
import de.marcely.bedwars.tools.Validate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public class PlayerDeathInventoryDropEvent extends PlayerEvent implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final List<PlayerDeathInventoryDropEvent.Handler> handlerQueue = new ArrayList<>(4);

   public PlayerDeathInventoryDropEvent(Player var1, Arena var2) {
      super(var1);
      this.arena = var2;
   }

   public List<PlayerDeathInventoryDropEvent.Handler> getHandlerQueue() {
      return this.handlerQueue;
   }

   public boolean addHandlerToTop(PlayerDeathInventoryDropEvent.Handler var1) {
      Validate.notNull(var1, "handler");
      Validate.notNull(var1.getPlugin(), "getPlugin() of handler");
      if (this.handlerQueue.contains(var1)) {
         return false;
      }

      this.handlerQueue.add(0, var1);
      return true;
   }

   public boolean addHandlerToBottom(PlayerDeathInventoryDropEvent.Handler var1) {
      Validate.notNull(var1, "handler");
      Validate.notNull(var1.getPlugin(), "getPlugin() of handler");
      if (this.handlerQueue.contains(var1)) {
         return false;
      }

      this.handlerQueue.add(var1);
      return true;
   }

   public boolean addHandlerAfter(PlayerDeathInventoryDropEvent.Handler var1, PlayerDeathInventoryDropEvent.Handler var2) {
      Validate.notNull(var1, "handlerToAdd");
      Validate.notNull(var1.getPlugin(), "getPlugin() of handlerToAdd");
      Validate.notNull(var2, "handlerToFind");
      int var3 = this.handlerQueue.indexOf(var2);
      if (var3 == -1) {
         return false;
      }

      if (this.handlerQueue.contains(var1)) {
         return false;
      }

      this.handlerQueue.add(var3 + 1, var1);
      return true;
   }

   public boolean addHandlerBefore(PlayerDeathInventoryDropEvent.Handler var1, PlayerDeathInventoryDropEvent.Handler var2) {
      Validate.notNull(var1, "handlerToAdd");
      Validate.notNull(var1.getPlugin(), "getPlugin() of handlerToAdd");
      Validate.notNull(var2, "handlerToFind");
      int var3 = this.handlerQueue.indexOf(var2);
      if (var3 == -1) {
         return false;
      }

      if (this.handlerQueue.contains(var1)) {
         return false;
      }

      this.handlerQueue.add(var3, var1);
      return true;
   }

   public boolean removeHandler(PlayerDeathInventoryDropEvent.Handler var1) {
      return this.handlerQueue.remove(var1);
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

   abstract static class DefaultHandler implements PlayerDeathInventoryDropEvent.Handler {
      private DefaultHandler() {
      }

      @Override
      public Plugin getPlugin() {
         return BedwarsAPI.getPlugin();
      }
   }

   public interface Handler {
      PlayerDeathInventoryDropEvent.Handler DEFAULT_KEEP_SPAWNERS = new PlayerDeathInventoryDropEvent.DefaultHandler() {
         @Override
         public void execute(Player var1, Arena var2, Player var3, List<ItemStack> var4, AtomicInteger var5) {
            Iterator var6 = var4.iterator();

            while (var6.hasNext()) {
               if (GameAPI.get().getDropTypeByDrop((ItemStack)var6.next()) == null) {
                  var6.remove();
               }
            }
         }
      };
      PlayerDeathInventoryDropEvent.Handler DEFAULT_REMOVE_ALL = new PlayerDeathInventoryDropEvent.DefaultHandler() {
         @Override
         public void execute(Player var1, Arena var2, Player var3, List<ItemStack> var4, AtomicInteger var5) {
            var4.clear();
            var5.set(0);
         }
      };
      PlayerDeathInventoryDropEvent.Handler DEFAULT_AUTO_PICKUP = new PlayerDeathInventoryDropEvent.DefaultHandler() {
         @Override
         public void execute(Player var1, Arena var2, Player var3, List<ItemStack> var4, AtomicInteger var5) {
            try {
               if (var3 != null && (!var4.isEmpty() || var5.get() != 0) && var2.isPlaying(var3) && !GameAPI.get().isSpectator(var3)) {
                  Collection var6 = var3.getInventory().addItem(var4.toArray(new ItemStack[0])).values();
                  var3.setTotalExperience(var3.getTotalExperience() + var5.get());
                  if (var4.size() - var6.size() >= 1) {
                     Helper.get().playPickupItemSound(var3);
                  }

                  return;
               }
            } finally {
               var4.clear();
               var5.set(0);
            }
         }
      };

      Plugin getPlugin();

      void execute(Player var1, Arena var2, @Nullable Player var3, List<ItemStack> var4, AtomicInteger var5);
   }
}
