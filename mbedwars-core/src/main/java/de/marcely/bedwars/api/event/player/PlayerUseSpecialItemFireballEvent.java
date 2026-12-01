package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import org.bukkit.Location;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

public class PlayerUseSpecialItemFireballEvent extends PlayerEvent implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final PlayerUseSpecialItemEvent origin;
   private ProjectileSource shooter;
   private Location spawnLocation;
   private Vector direction;
   private float yield;
   private double flightSpeed;
   private boolean flyStraight;
   private Integer autoIgnitionTicks;

   public PlayerUseSpecialItemFireballEvent(
      PlayerUseSpecialItemEvent var1, ProjectileSource var2, Location var3, Vector var4, float var5, double var6, boolean var8, @Nullable Integer var9
   ) {
      super(var1.getPlayer());
      this.origin = var1;
      this.shooter = var2;
      this.spawnLocation = var3;
      this.direction = var4;
      this.yield = var5;
      this.flightSpeed = var6;
      this.flyStraight = var8;
      this.autoIgnitionTicks = var9;
   }

   public Arena getArena() {
      return this.origin.getArena();
   }

   public PlayerUseSpecialItemEvent getOriginEvent() {
      return this.origin;
   }

   public ProjectileSource getShooter() {
      return this.shooter;
   }

   public void setShooter(ProjectileSource var1) {
      Validate.notNull(var1, "shooter");
      this.shooter = var1;
   }

   public Location getSpawnLocation() {
      return this.spawnLocation;
   }

   public void setSpawnLocation(Location var1) {
      Validate.notNull(var1, "spawnLocation");
      Validate.isTrue(var1.getWorld().equals(this.player.getWorld()), "spawnLocation's world doesn't match the player's world");
      this.spawnLocation = var1.clone();
   }

   public Vector getDirection() {
      return this.direction;
   }

   public void setDirection(Vector var1) {
      Validate.notNull(var1, "direction");
      this.direction = var1.clone();
   }

   public float getYield() {
      return this.yield;
   }

   public void setYield(float var1) {
      this.yield = var1;
   }

   public double getFlightSpeed() {
      return this.flightSpeed;
   }

   public void setFlightSpeed(double var1) {
      this.flightSpeed = var1;
   }

   public boolean isFlyingStraight() {
      return this.flyStraight;
   }

   @Nullable
   public Integer getAutoIgnitionTicks() {
      return this.autoIgnitionTicks;
   }

   public void setAutoIgnitionTicks(@Nullable Integer var1) {
      this.autoIgnitionTicks = var1;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
