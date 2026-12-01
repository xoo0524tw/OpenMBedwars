package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.api.message.Message;
import de.marcely.bedwars.tools.Validate;
import java.util.Collection;
import java.util.Set;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerEvent;

public class PlayerIngameDeathEvent extends PlayerEvent implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final PlayerDeathEvent bukkitEvent;
   private final Arena arena;
   private boolean fatalDeath;
   private Message deathMessage;
   private Set<Player> deathMessageTargets;
   private int deathSpectateDuration;
   private boolean countingDeathStats = true;

   public PlayerIngameDeathEvent(PlayerDeathEvent var1, Arena var2, boolean var3, Message var4, Set<Player> var5, int var6) {
      super(var1.getEntity());
      this.bukkitEvent = var1;
      this.arena = var2;
      this.fatalDeath = var3;
      this.deathMessage = var4 != null ? var4.cloneNonUpcyable() : null;
      this.deathMessageTargets = var5;
      this.deathSpectateDuration = var6;
   }

   public PlayerDeathEvent getBukkitEvent() {
      return this.bukkitEvent;
   }

   public Arena getArena() {
      return this.arena;
   }

   public boolean isFatalDeath() {
      return this.fatalDeath;
   }

   public void setFatalDeath(boolean var1) {
      this.fatalDeath = var1;
   }

   public Message getDeathMessage() {
      return this.deathMessage;
   }

   public void setDeathMessage(Message var1) {
      Validate.notNull(var1, "deathMessage. Use an empty String to not display any death message");
      this.deathMessage = var1.cloneNonUpcyable();
   }

   public Set<Player> getDeathMessageTargets() {
      return this.deathMessageTargets;
   }

   public boolean addDeathMessageTarget(Player var1) {
      return this.deathMessageTargets.add(var1);
   }

   public boolean addDeathMessageTargets(Collection<? extends Player> var1) {
      return this.deathMessageTargets.addAll(var1);
   }

   public boolean removeDeathMessageTarget(Player var1) {
      return this.deathMessageTargets.remove(var1);
   }

   public boolean removeDeathMessageTargets(Collection<? extends Player> var1) {
      return this.deathMessageTargets.removeAll(var1);
   }

   public int getDeathSpectateDuration() {
      return this.deathSpectateDuration;
   }

   public void setDeathSpectateDuration(int var1) {
      this.deathSpectateDuration = var1;
   }

   public boolean isDeathSpectating() {
      return this.deathSpectateDuration >= 1;
   }

   public boolean isCountingDeathStats() {
      return this.countingDeathStats;
   }

   public void setCountingDeathStats(boolean var1) {
      this.countingDeathStats = var1;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
