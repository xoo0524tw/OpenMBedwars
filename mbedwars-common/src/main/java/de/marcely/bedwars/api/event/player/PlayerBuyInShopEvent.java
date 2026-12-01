package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.ShopOpenCause;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.Collections;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.plugin.Plugin;

public class PlayerBuyInShopEvent extends PlayerEvent implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final ShopItem item;
   private final ShopItem clonedItem;
   private final ShopOpenCause openCause;
   private final boolean shiftClick;
   private final Integer targetInvSlot;
   private int multiplier;
   private final List<PlayerBuyInShopEvent.Problem> problems;
   private boolean giveProducts;
   private boolean takePayments;

   public PlayerBuyInShopEvent(
      Player var1,
      Arena var2,
      ShopItem var3,
      @Nullable ShopItem var4,
      ShopOpenCause var5,
      boolean var6,
      @Nullable Integer var7,
      int var8,
      List<PlayerBuyInShopEvent.Problem> var9,
      boolean var10,
      boolean var11
   ) {
      super(var1);
      this.arena = var2;
      this.item = var3;
      this.clonedItem = var4;
      this.openCause = var5;
      this.shiftClick = var6;
      this.targetInvSlot = var7;
      this.multiplier = var8;
      this.problems = var9;
      this.giveProducts = var10;
      this.takePayments = var11;
   }

   @Nullable
   public Arena getArena() {
      return this.arena;
   }

   public ShopItem getItem() {
      return this.item;
   }

   @Nullable
   public ShopItem getClonedItem() {
      return this.clonedItem;
   }

   public ShopOpenCause getOpenCause() {
      return this.openCause;
   }

   public boolean isShiftClick() {
      return this.shiftClick;
   }

   @Nullable
   public Integer getTargetInvSlot() {
      return this.targetInvSlot;
   }

   public int getMultiplier() {
      return this.multiplier;
   }

   public void setMultiplier(int var1) {
      Validate.isTrue(var1 >= 1, "multiplier is less than 1");
      this.multiplier = var1;
   }

   public List<PlayerBuyInShopEvent.Problem> getProblems() {
      return Collections.unmodifiableList(this.problems);
   }

   public boolean addProblem(PlayerBuyInShopEvent.Problem var1) {
      Validate.notNull(var1, "problem");
      return this.problems.add(var1);
   }

   public boolean addProblem(PlayerBuyInShopEvent.DefaultProblem var1) {
      Validate.notNull(var1, "problem");
      return this.problems.add(var1.get());
   }

   public boolean removeProblem(PlayerBuyInShopEvent.Problem var1) {
      Validate.notNull(var1, "problem");
      return this.problems.remove(var1);
   }

   public boolean removeProblem(PlayerBuyInShopEvent.DefaultProblem var1) {
      Validate.notNull(var1, "problem");
      return this.problems.remove(var1.get());
   }

   public int removeAllProblems() {
      int var1 = this.problems.size();
      this.problems.clear();
      return var1;
   }

   public boolean isGivingProducts() {
      return this.giveProducts;
   }

   public void setGivingProducts(boolean var1) {
      this.giveProducts = var1;
   }

   public boolean isTakingPayments() {
      return this.takePayments;
   }

   public void setTakingPayments(boolean var1) {
      this.takePayments = var1;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }

   public enum DefaultProblem {
      NOT_ENOUGH_ITEMS,
      NO_INVENTORY_SPACE,
      INSUFFICIENT_PERMISSIONS,
      ONETIMEPURCHASE,
      BUYGROUP,
      NOT_IN_RUNNING_ARENA,
      SILENT;

      public PlayerBuyInShopEvent.Problem instance;

      public PlayerBuyInShopEvent.Problem get() {
         return this.instance;
      }
   }

   public abstract static class Problem {
      public abstract Plugin getPlugin();

      public abstract void handleNotification(PlayerBuyInShopEvent var1);
   }
}
