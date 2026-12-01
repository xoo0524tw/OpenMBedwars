package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerCustomKnockbackEvent extends PlayerEvent implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Event bukkitEvent;
   private final Arena arena;
   private final Entity damager;
   private final boolean hitSelf;
   private float damageMultiplier;
   private float addKnockbackY;
   private float multiplierKnockbackY;
   private float multiplierKnockbackXZ;
   private float maxVelocityY;
   private float maxVelocityXZ;

   public PlayerCustomKnockbackEvent(
      Player var1, Event var2, Arena var3, Entity var4, boolean var5, float var6, float var7, float var8, float var9, float var10, float var11
   ) {
      super(var1);
      this.bukkitEvent = var2;
      this.arena = var3;
      this.damager = var4;
      this.hitSelf = var5;
      this.damageMultiplier = var6;
      this.addKnockbackY = var7;
      this.multiplierKnockbackY = var8;
      this.multiplierKnockbackXZ = var9;
      this.maxVelocityY = var10;
      this.maxVelocityXZ = var11;
   }

   public Event getBukkitEvent() {
      return this.bukkitEvent;
   }

   public Arena getArena() {
      return this.arena;
   }

   public Entity getDamager() {
      return this.damager;
   }

   public boolean isHitSelf() {
      return this.hitSelf;
   }

   public float getDamageMultiplier() {
      return this.damageMultiplier;
   }

   public void setDamageMultiplier(float var1) {
      this.damageMultiplier = var1;
   }

   public float getAddKnockbackY() {
      return this.addKnockbackY;
   }

   public float getMultiplierKnockbackY() {
      return this.multiplierKnockbackY;
   }

   public float getMultiplierKnockbackXZ() {
      return this.multiplierKnockbackXZ;
   }

   public float getMaxVelocityY() {
      return this.maxVelocityY;
   }

   public float getMaxVelocityXZ() {
      return this.maxVelocityXZ;
   }

   public void setKnockback(float var1, float var2, float var3) {
      this.addKnockbackY = var1;
      this.multiplierKnockbackY = var2;
      this.multiplierKnockbackXZ = var3;
   }

   public void setVanillaKnockback() {
      this.addKnockbackY = 0.0F;
      this.multiplierKnockbackY = 1.0F;
      this.multiplierKnockbackXZ = 1.0F;
   }

   public void setMaxVelocity(float var1, float var2) {
      this.maxVelocityY = var1;
      this.maxVelocityXZ = var2;
   }

   public void setNoMaxVelocity() {
      this.maxVelocityY = 10.0F;
      this.maxVelocityXZ = 10.0F;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
