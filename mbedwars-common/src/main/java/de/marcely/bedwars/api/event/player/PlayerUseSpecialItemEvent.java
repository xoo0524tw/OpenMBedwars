package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.api.game.specialitem.SpecialItem;
import de.marcely.bedwars.api.game.specialitem.SpecialItemUseSession;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.ItemStack;

public class PlayerUseSpecialItemEvent extends PlayerEvent implements ArenaEvent, Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final SpecialItem specialItem;
   private final Arena arena;
   private final ItemStack item;
   private final boolean isOffHand;
   private final Block clickedBlock;
   private final BlockFace clickedBlockFace;
   private boolean cancelled = false;
   private boolean takeItem;
   private boolean naturalInteractionCancelled = true;
   private final Collection<Consumer<SpecialItemUseSession>> sessionListeners = new ArrayList<>(0);

   public PlayerUseSpecialItemEvent(
      Player var1, SpecialItem var2, Arena var3, ItemStack var4, boolean var5, @Nullable Block var6, @Nullable BlockFace var7, boolean var8
   ) {
      super(var1);
      this.specialItem = var2;
      this.arena = var3;
      this.item = var4;
      this.isOffHand = var5;
      this.clickedBlock = var6;
      this.clickedBlockFace = var7;
      this.takeItem = var8;
   }

   public SpecialItem getSpecialItem() {
      return this.specialItem;
   }

   public Arena getArena() {
      return this.arena;
   }

   public ItemStack getItem() {
      return this.item;
   }

   public boolean isOffHand() {
      return this.isOffHand;
   }

   @Nullable
   public Block getClickedBlock() {
      return this.clickedBlock;
   }

   @Nullable
   public BlockFace getClickedBlockFace() {
      return this.clickedBlockFace;
   }

   public boolean isTakingItem() {
      return this.takeItem;
   }

   public void setTakingItem(boolean var1) {
      this.takeItem = var1;
   }

   public boolean isNaturalInteractionCancelled() {
      return this.naturalInteractionCancelled;
   }

   public void setNaturalInteractionCancelled(boolean var1) {
      this.naturalInteractionCancelled = var1;
   }

   public int getInventorySlot() {
      return this.isOffHand ? 40 : this.player.getInventory().getHeldItemSlot();
   }

   public void addSessionListener(Consumer<SpecialItemUseSession> var1) {
      Validate.notNull(var1, "callback");
      this.sessionListeners.add(var1);
   }

   public Collection<Consumer<SpecialItemUseSession>> getSessionListeners() {
      return this.sessionListeners;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }

   @Generated
   public boolean isCancelled() {
      return this.cancelled;
   }

   @Generated
   public void setCancelled(boolean var1) {
      this.cancelled = var1;
   }
}
