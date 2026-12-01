package de.marcely.bedwars.network.packet;

import lombok.Generated;
import org.bukkit.entity.Player;
import de.marcely.bedwars.compat.BukkitInjector;

public final class NettyInjection {
   private final Player We;
   private final NettyInjector Wf;
   private final PacketListener Wg;
   private boolean Wh = false;
   private long Wi;
   private long Wj;

   public NettyInjection(Player var1, PacketListener var2) {
      this.We = var1;
      this.Wf = new BukkitInjector(this);
      this.Wg = var2;
   }

   public boolean inject() {
      return !this.We.isOnline() ? false : this.Wf.inject();
   }

   public boolean uninject() {
      if (!this.We.isOnline()) {
         return false;
      }

      this.Wf.uninject();
      return true;
   }

   public void onEntityInteract(int var1) {
      long var2 = System.currentTimeMillis();
      if (var2 - this.Wi >= 50L) {
         this.Wi = var2;
         this.Wg.onEntityInteract(this.We, var1);
      }
   }

   public void onEntityAttack(int var1) {
      long var2 = System.currentTimeMillis();
      if (var2 - this.Wj >= 100L) {
         this.Wj = var2;
         this.Wg.onEntityAttack(this.We, var1);
      }
   }

   public void onPlayerMove() {
      this.Wg.onPlayerMove(this.We);
   }

   public void onChunkUnload(int var1, int var2) {
      this.Wg.onChunkUnload(this.We, var1, var2);
   }

   @Generated
   public Player getPlayer() {
      return this.We;
   }

   @Generated
   public boolean isInjected() {
      return this.Wh;
   }

   @Generated
   public void setInjected(boolean var1) {
      this.Wh = var1;
   }
}
