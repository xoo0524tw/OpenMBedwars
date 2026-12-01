package de.marcely.bedwars.arena.spectator;

import de.marcely.bedwars.api.game.spectator.KickSpectatorReason;
import de.marcely.bedwars.api.game.spectator.SpectateReason;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import java.time.Instant;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.gui.item.SpectatorItem;
import de.marcely.bedwars.arena.Arena;

public final class Spectator implements de.marcely.bedwars.api.game.spectator.Spectator {
   private final Player player;
   private final Arena arena;
   private final SpectateReason reason;
   private final Instant enterTime;
   private final Instant releaseTime;
   private boolean processingKick = false;

   public Spectator(Player var1, Arena var2, SpectateReason var3, @Nullable Instant var4) {
      this.player = var1;
      this.arena = var2;
      this.reason = var3;
      this.enterTime = Instant.now();
      this.releaseTime = var4;
   }

   public Arena getInternalArena() {
      return this.arena;
   }

   public de.marcely.bedwars.api.arena.Arena getArena() {
      return this.arena.getApiArena();
   }

   public boolean isPresent() {
      return Service.spectatorsContainer.getSpectator(this.player) == this;
   }

   public boolean kick(KickSpectatorReason var1) {
      return Service.spectatorsContainer.kickSpectator(this.player, var1);
   }

   public void setupInventory() {
      BukkitUtil.resetPlayer(this.player);

      for (SpectatorItem var2 : Registry.SPECTATOR_ITEM.getValues()) {
         if (var2.getHandler() == null || var2.getHandler().isVisible(this, var2)) {
            ItemStack var3 = ItemBuilder.of(var2.getItem()).cloned().name(var2.getName(this.player)).build();
            this.player.getInventory().setItem(var2.getSlot(), var3);
         }
      }
   }

   @Generated
   public Player getPlayer() {
      return this.player;
   }

   @Generated
   public SpectateReason getReason() {
      return this.reason;
   }

   @Generated
   public Instant getEnterTime() {
      return this.enterTime;
   }

   @Generated
   public Instant getReleaseTime() {
      return this.releaseTime;
   }

   @Generated
   public boolean isProcessingKick() {
      return this.processingKick;
   }

   @Generated
   public void setProcessingKick(boolean var1) {
      this.processingKick = var1;
   }

   @Generated
   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      }

      if (!(var1 instanceof Spectator)) {
         return false;
      }

      Spectator var2 = (Spectator)var1;
      if (this.isProcessingKick() != var2.isProcessingKick()) {
         return false;
      }

      Player var3 = this.getPlayer();
      Player var4 = var2.getPlayer();
      if (var3 == null ? var4 == null : var3.equals(var4)) {
         de.marcely.bedwars.api.arena.Arena var5 = this.getArena();
         de.marcely.bedwars.api.arena.Arena var6 = var2.getArena();
         if (var5 == null ? var6 == null : var5.equals(var6)) {
            SpectateReason var7 = this.getReason();
            SpectateReason var8 = var2.getReason();
            if (var7 == null ? var8 == null : var7.equals(var8)) {
               Instant var9 = this.getEnterTime();
               Instant var10 = var2.getEnterTime();
               if (var9 == null ? var10 == null : var9.equals(var10)) {
                  Instant var11 = this.getReleaseTime();
                  Instant var12 = var2.getReleaseTime();
                  return var11 == null ? var12 == null : var11.equals(var12);
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Generated
   @Override
   public int hashCode() {
      byte var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + (this.isProcessingKick() ? 79 : 97);
      Player var3 = this.getPlayer();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      de.marcely.bedwars.api.arena.Arena var4 = this.getArena();
      var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
      SpectateReason var5 = this.getReason();
      var2 = var2 * 59 + (var5 == null ? 43 : var5.hashCode());
      Instant var6 = this.getEnterTime();
      var2 = var2 * 59 + (var6 == null ? 43 : var6.hashCode());
      Instant var7 = this.getReleaseTime();
      return var2 * 59 + (var7 == null ? 43 : var7.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "Spectator(player="
         + this.getPlayer()
         + ", arena="
         + this.getArena()
         + ", reason="
         + this.getReason()
         + ", enterTime="
         + this.getEnterTime()
         + ", releaseTime="
         + this.getReleaseTime()
         + ", processingKick="
         + this.isProcessingKick()
         + ")";
   }
}
