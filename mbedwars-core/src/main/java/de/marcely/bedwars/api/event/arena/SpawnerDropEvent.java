package de.marcely.bedwars.api.event.arena;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.game.spawner.Spawner;
import de.marcely.bedwars.tools.Validate;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;

public class SpawnerDropEvent extends Event implements ArenaEvent, Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Spawner spawner;
   private ItemStack[] droppingMaterials;
   private boolean cancel;

   public SpawnerDropEvent(Spawner var1, ItemStack[] var2) {
      this.spawner = var1;
      this.droppingMaterials = var2;
   }

   public Spawner getSpawner() {
      return this.spawner;
   }

   public ItemStack[] getDroppingMaterials() {
      return this.droppingMaterials;
   }

   public void setDroppingMaterials(ItemStack[] var1) {
      Validate.notNullDeep(var1, "droppingMaterials");
      this.droppingMaterials = var1;
   }

   public Arena getArena() {
      return this.spawner.getArena();
   }

   public boolean isCancelled() {
      return this.cancel;
   }

   public void setCancelled(boolean var1) {
      this.cancel = var1;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
