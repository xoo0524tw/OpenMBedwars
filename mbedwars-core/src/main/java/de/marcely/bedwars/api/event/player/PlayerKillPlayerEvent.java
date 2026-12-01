package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.PlayerDamageInfo;
import de.marcely.bedwars.api.message.Message;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Set;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;

public class PlayerKillPlayerEvent extends PlayerIngameDeathEvent {
   private final Arena arena;
   private final Player killer;
   private final PlayerDamageInfo damageInfo;
   private boolean countingKillStats;

   public PlayerKillPlayerEvent(
      PlayerDeathEvent var1, Arena var2, boolean var3, Message var4, Set<Player> var5, int var6, Player var7, PlayerDamageInfo var8, boolean var9
   ) {
      super(var1, var2, var3, var4, var5, var6);
      this.arena = var2;
      this.killer = var7;
      this.damageInfo = var8;
      this.countingKillStats = var9;
   }

   public Player getDamaged() {
      return this.getPlayer();
   }

   public Player getKiller() {
      return this.killer;
   }

   public DamageCause getCause() {
      return this.damageInfo.getEvent().getCause();
   }

   @Nullable
   public Projectile getProjectile() {
      return this.damageInfo.getProjectileDamager();
   }

   public PlayerDamageInfo getDamageInfo() {
      return this.damageInfo;
   }

   public boolean isCountingKillStats() {
      return this.countingKillStats;
   }

   public void setCountingKillStats(boolean var1) {
      this.countingKillStats = var1;
   }

   @Override
   public HandlerList getHandlers() {
      return PlayerIngameDeathEvent.getHandlerList();
   }

   public static HandlerList getHandlerList() {
      return PlayerIngameDeathEvent.getHandlerList();
   }

   @Generated
   @Override
   public Arena getArena() {
      return this.arena;
   }
}
