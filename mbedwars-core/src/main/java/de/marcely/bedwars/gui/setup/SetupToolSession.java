package de.marcely.bedwars.gui.setup;

import de.marcely.bedwars.api.event.player.PlayerInteractHologramEntityEvent;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spectator.HubOption;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;

public final class SetupToolSession {
   private final SetupToolManager Yy;
   private final Player Yz;
   private final Arena arena;
   private boolean active;
   private SetupToolSession.HotbarItem[] slots;

   public boolean isActive() {
      return this.active;
   }

   public void start() {
      if (this.isActive()) {
         throw new IllegalStateException("Session is already active");
      }

      if (!this.Yz.isOnline()) {
         throw new IllegalStateException("Player is not online");
      }

      this.active = true;
      Service.inventoryDataProvider.backupInventory(this.Yz, true);

      for (int var1 = 0; var1 < 9; var1++) {
         this.Yz.getInventory().setItem(var1, null);
      }

      this.registerComponents();
      this.arena.setSpawnersVisible(true);
      this.Yz.setGameMode(GameMode.CREATIVE);
      this.Yz.setAllowFlight(true);
      this.Yz.setHealth(this.Yz.getMaxHealth());
      this.Yz.setFoodLevel(20);
   }

   private void registerComponents() {
      this.slots = new SetupToolSession.HotbarItem[9];
      new SetupToolComponentFreeBuild(this).onRegister();
      new SetupToolComponentLeave(this).onRegister();
      new SetupToolComponentTeamSelection(this).onRegister();
      new SetupToolComponentSpawner(this).onRegister();
   }

   public void stop() {
      if (this.isActive()) {
         Service.inventoryDataProvider.restoreInventory(this.Yz, HubOption.NONE, true);

         for (SetupToolSession.HotbarItem var4 : this.slots) {
            if (var4 != null) {
               var4.component.onUnregister();
            }
         }

         this.Yz.closeInventory();
         this.active = false;
         this.slots = null;
         this.arena.setSpawnersVisible(false);
      }
   }

   public void setSlot(int var1, SetupToolSession.HotbarItem.a_ var2) {
      if (!this.isActive()) {
         throw new IllegalStateException("Session is not active");
      }

      SetupToolSession.HotbarItem var3 = var2.build();
      this.slots[var1] = var2.build();
      this.Yz.getInventory().setItem(var1, ItemBuilder.of(var3.item).name(ChatColor.WHITE + var3.name.done(this.Yz)).build());
   }

   public void onPlayerInteract(PlayerInteractEvent var1) {
      PlayerInventory var2 = var1.getPlayer().getInventory();
      SetupToolSession.HotbarItem var3 = this.slots[var2.getHeldItemSlot()];
      if (var3 != null && var3.useListener != null && var1.getAction() != Action.PHYSICAL) {
         if (Version.getHandler().isMainHandInteract(var1)) {
            var3.useListener.accept(var1);
         }
      }
   }

   public void onInteractHologram(PlayerInteractHologramEntityEvent var1) {
      PlayerInventory var2 = var1.getPlayer().getInventory();
      SetupToolSession.HotbarItem var3 = this.slots[var2.getHeldItemSlot()];
      if (var3 != null && var3.holoListener != null) {
         var3.holoListener.accept(var1);
      }
   }

   public void onInventoryClick(InventoryClickEvent var1) {
      for (SetupToolSession.HotbarItem var5 : this.slots) {
         if (var5 != null && var5.invListener != null) {
            var5.invListener.accept(var1);
         }
      }
   }

   @Generated
   public SetupToolSession(SetupToolManager var1, Player var2, Arena var3) {
      this.Yy = var1;
      this.Yz = var2;
      this.arena = var3;
   }

   @Generated
   public SetupToolManager getManager() {
      return this.Yy;
   }

   @Generated
   public Player getPlayer() {
      return this.Yz;
   }

   @Generated
   public Arena getArena() {
      return this.arena;
   }

   @Generated
   public SetupToolSession.HotbarItem[] getSlots() {
      return this.slots;
   }

   public static final class HotbarItem {
      public final SetupToolComponent component;
      public final ItemStack item;
      public final Message name;
      @Nullable
      public final Consumer<PlayerInteractEvent> useListener;
      @Nullable
      public final Consumer<PlayerInteractHologramEntityEvent> holoListener;
      @Nullable
      public final Consumer<InventoryClickEvent> invListener;

      @Generated
      public HotbarItem(
         SetupToolComponent var1,
         ItemStack var2,
         Message var3,
         @Nullable Consumer<PlayerInteractEvent> var4,
         @Nullable Consumer<PlayerInteractHologramEntityEvent> var5,
         @Nullable Consumer<InventoryClickEvent> var6
      ) {
         this.component = var1;
         this.item = var2;
         this.name = var3;
         this.useListener = var4;
         this.holoListener = var5;
         this.invListener = var6;
      }

      @Generated
      public static SetupToolSession.HotbarItem.a_ builder() {
         return new SetupToolSession.HotbarItem.a_();
      }

      @Generated
      public static class a_ {
         @Generated
         private SetupToolComponent component;
         @Generated
         private ItemStack item;
         @Generated
         private Message Fm;
         @Generated
         private Consumer<PlayerInteractEvent> useListener;
         @Generated
         private Consumer<PlayerInteractHologramEntityEvent> holoListener;
         @Generated
         private Consumer<InventoryClickEvent> invListener;

         @Generated
         public a_() {
         }

         @Generated
         public SetupToolSession.HotbarItem.a_ component(SetupToolComponent var1) {
            this.component = var1;
            return this;
         }

         @Generated
         public SetupToolSession.HotbarItem.a_ item(ItemStack var1) {
            this.item = var1;
            return this;
         }

         @Generated
         public SetupToolSession.HotbarItem.a_ name(Message var1) {
            this.Fm = var1;
            return this;
         }

         @Generated
         public SetupToolSession.HotbarItem.a_ useListener(@Nullable Consumer<PlayerInteractEvent> var1) {
            this.useListener = var1;
            return this;
         }

         @Generated
         public SetupToolSession.HotbarItem.a_ holoListener(@Nullable Consumer<PlayerInteractHologramEntityEvent> var1) {
            this.holoListener = var1;
            return this;
         }

         @Generated
         public SetupToolSession.HotbarItem.a_ invListener(@Nullable Consumer<InventoryClickEvent> var1) {
            this.invListener = var1;
            return this;
         }

         @Generated
         public SetupToolSession.HotbarItem build() {
            return new SetupToolSession.HotbarItem(this.component, this.item, this.Fm, this.useListener, this.holoListener, this.invListener);
         }

         @Generated
         @Override
         public String toString() {
            return "SetupToolSession.HotbarItem.Builder(component="
               + this.component
               + ", item="
               + this.item
               + ", name="
               + this.Fm
               + ", useListener="
               + this.useListener
               + ", holoListener="
               + this.holoListener
               + ", invListener="
               + this.invListener
               + ")";
         }
      }
   }
}
