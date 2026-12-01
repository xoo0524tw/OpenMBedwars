package de.marcely.bedwars.api.arena;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.time.Duration;
import java.time.Instant;
import lombok.Generated;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class PlayerDamageInfo {
   public static final Duration MAX_AGE = Duration.ofSeconds(15L);
   private final Player damager;
   private final EntityDamageByEntityEvent event;
   private final Instant time;

   public Player getDamager() {
      return this.damager;
   }

   public EntityDamageByEntityEvent getEvent() {
      return this.event;
   }

   public Instant getInstant() {
      return this.time;
   }

   @Nullable
   public Projectile getProjectileDamager() {
      Entity var1 = this.event.getDamager();
      return var1 instanceof Projectile ? (Projectile)var1 : null;
   }

   public boolean isOutdated() {
      return System.currentTimeMillis() - this.time.toEpochMilli() >= MAX_AGE.toMillis();
   }

   @Generated
   public PlayerDamageInfo(Player var1, EntityDamageByEntityEvent var2, Instant var3) {
      this.damager = var1;
      this.event = var2;
      this.time = var3;
   }
}
