package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.api.game.shop.product.ShopProduct;
import de.marcely.bedwars.api.game.spawner.CustomDropTypeHandler;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.ItemStack;

public class PlayerShopProductGivingDetermineEvent extends PlayerEvent implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Team team;
   private final Arena arena;
   private final int multiplier;
   private final ShopProduct product;
   private ItemStack[] givingItems;
   private PlayerShopProductGivingDetermineEvent.ExecutableCommand[] executingCommands;
   private CustomDropTypeHandler callingDropTypeHandler;

   public PlayerShopProductGivingDetermineEvent(
      Player var1,
      @Nullable Team var2,
      @Nullable Arena var3,
      int var4,
      ShopProduct var5,
      ItemStack[] var6,
      PlayerShopProductGivingDetermineEvent.ExecutableCommand[] var7,
      @Nullable CustomDropTypeHandler var8
   ) {
      super(var1);
      this.team = var2;
      this.arena = var3;
      this.multiplier = var4;
      this.product = var5;
      this.givingItems = var6;
      this.executingCommands = var7;
      this.callingDropTypeHandler = var8;
   }

   @Nullable
   public Team getTeam() {
      return this.team;
   }

   @Nullable
   public Arena getArena() {
      return this.arena;
   }

   public int getMultiplier() {
      return this.multiplier;
   }

   public ShopProduct getShopProduct() {
      return this.product;
   }

   public ItemStack[] getGivingItems() {
      return this.givingItems;
   }

   public void setGivingItems(ItemStack[] var1) {
      Validate.notNullDeep(var1, "givingItems");
      this.givingItems = var1;
   }

   public PlayerShopProductGivingDetermineEvent.ExecutableCommand[] getExecutingCommands() {
      return this.executingCommands;
   }

   public void setExecutingCommands(PlayerShopProductGivingDetermineEvent.ExecutableCommand[] var1) {
      Validate.notNullDeep(var1, "executingCommands");
      this.executingCommands = var1;
   }

   @Nullable
   public CustomDropTypeHandler getCallingDropTypeHandler() {
      return this.callingDropTypeHandler;
   }

   public void setCallingDropTypeHandler(@Nullable CustomDropTypeHandler var1) {
      this.callingDropTypeHandler = var1;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }

   public static final class ExecutableCommand {
      private final String command;
      private final boolean asConsole;

      public ExecutableCommand(String var1, boolean var2) {
         this.command = var1;
         this.asConsole = var2;
      }

      public String getCommand() {
         return this.command;
      }

      public boolean isAsConsole() {
         return this.asConsole;
      }
   }
}
