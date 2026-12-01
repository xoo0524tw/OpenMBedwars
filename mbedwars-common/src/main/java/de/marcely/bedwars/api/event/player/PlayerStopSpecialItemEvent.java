package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.api.game.specialitem.SpecialItem;
import de.marcely.bedwars.api.game.specialitem.SpecialItemUseSession;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerStopSpecialItemEvent extends PlayerEvent implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final SpecialItem specialItem;
   private final Arena arena;
   private final SpecialItemUseSession session;

   public PlayerStopSpecialItemEvent(PlayerUseSpecialItemEvent var1, SpecialItemUseSession var2) {
      this(var1.getPlayer(), var1.getSpecialItem(), var1.getArena(), var2);
   }

   public PlayerStopSpecialItemEvent(Player var1, SpecialItem var2, Arena var3, SpecialItemUseSession var4) {
      super(var1);
      this.specialItem = var2;
      this.arena = var3;
      this.session = var4;
   }

   public SpecialItem getSpecialItem() {
      return this.specialItem;
   }

   public Arena getArena() {
      return this.arena;
   }

   public SpecialItemUseSession getSession() {
      return this.session;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
