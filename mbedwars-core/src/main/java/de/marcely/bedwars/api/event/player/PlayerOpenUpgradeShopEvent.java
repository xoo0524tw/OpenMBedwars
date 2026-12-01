package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.api.game.upgrade.UpgradeShopOpenCause;
import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayout;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerOpenUpgradeShopEvent extends PlayerEvent implements ArenaEvent, Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final UpgradeShopOpenCause cause;
   private final Arena arena;
   private final Team team;
   private UpgradeShopLayout layout;
   private Object layoutData;
   private boolean cancelled = false;

   public PlayerOpenUpgradeShopEvent(Player var1, @Nullable Arena var2, Team var3, UpgradeShopLayout var4, UpgradeShopOpenCause var5, @Nullable Object var6) {
      super(var1);
      this.arena = var2;
      this.team = var3;
      this.layout = var4;
      this.cause = var5;
      this.layoutData = var6;
   }

   @Nullable
   public Arena getArena() {
      return this.arena;
   }

   public Team getTeam() {
      return this.team;
   }

   public UpgradeShopLayout getLayout() {
      return this.layout;
   }

   public void setLayout(UpgradeShopLayout var1) {
      Validate.notNull(var1, "layout");
      this.layout = var1;
   }

   @Nullable
   public Object getLayoutData() {
      return this.layoutData;
   }

   public void setLayoutData(@Nullable Object var1) {
      this.layoutData = var1;
   }

   public UpgradeShopOpenCause getCause() {
      return this.cause;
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
