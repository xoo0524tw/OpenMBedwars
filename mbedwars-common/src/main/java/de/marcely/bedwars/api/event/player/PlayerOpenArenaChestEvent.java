package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import java.util.function.Supplier;
import lombok.Generated;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.Inventory;

public class PlayerOpenArenaChestEvent extends PlayerEvent implements ArenaEvent, Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final Team team;
   private final Block chestBlock;
   private final PlayerOpenArenaChestEvent.ChestType chestType;
   private final Supplier<Inventory> inventory;
   private final PlayerOpenArenaChestEvent.OpenPurpose purpose;
   private boolean cancelled = false;

   public PlayerOpenArenaChestEvent(
      Player var1, Arena var2, Team var3, Inventory var4, Block var5, PlayerOpenArenaChestEvent.ChestType var6, PlayerOpenArenaChestEvent.OpenPurpose var7
   ) {
      this(var1, var2, var3, () -> var4, var5, var6, var7);
   }

   public PlayerOpenArenaChestEvent(
      Player var1,
      Arena var2,
      Team var3,
      Supplier<Inventory> var4,
      Block var5,
      PlayerOpenArenaChestEvent.ChestType var6,
      PlayerOpenArenaChestEvent.OpenPurpose var7
   ) {
      super(var1);
      this.player = var1;
      this.arena = var2;
      this.team = var3;
      this.inventory = var4;
      this.chestBlock = var5;
      this.chestType = var6;
      this.purpose = var7;
   }

   public Arena getArena() {
      return this.arena;
   }

   public Team getTeam() {
      return this.team;
   }

   public Block getChestBlock() {
      return this.chestBlock;
   }

   public PlayerOpenArenaChestEvent.ChestType getChestType() {
      return this.chestType;
   }

   public PlayerOpenArenaChestEvent.OpenPurpose getPurpose() {
      return this.purpose;
   }

   public Inventory getInventory() {
      return this.inventory.get();
   }

   @Deprecated
   public boolean isTeamChest() {
      return this.chestType == PlayerOpenArenaChestEvent.ChestType.TEAM;
   }

   @Deprecated
   public boolean isPrivateChest() {
      return this.chestType == PlayerOpenArenaChestEvent.ChestType.PRIVATE;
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

   public enum ChestType {
      VANILLA,
      PRIVATE,
      TEAM;
   }

   public enum OpenPurpose {
      REGULAR,
      PUNCH_TO_DEPOSIT;
   }
}
