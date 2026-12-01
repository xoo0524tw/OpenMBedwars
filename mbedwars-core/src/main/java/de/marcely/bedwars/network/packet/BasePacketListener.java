package de.marcely.bedwars.network.packet;

import de.marcely.bedwars.api.event.player.PlayerInteractHologramEntityEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hologram.packet.PacketHologramSkin;

public final class BasePacketListener implements PacketListener {
   public static final BasePacketListener Wb = new BasePacketListener();

   private BasePacketListener() {
   }

   public void onEntityInteract(Player var1, int var2) {
      PacketHologramSkin var3 = Service.packetHologramsContainer.getByEntityId(var1.getWorld(), var2);
      if (var3 != null && !(var3.getLocation().distanceSquared(var1.getLocation()) > 16.0)) {
         this.dispatchInteractEvent(new PlayerInteractHologramEntityEvent(var1, var3.getHologramImpl(), false), () -> {
            if (var3.getHologramImpl().getListener() != null) {
               var3.getHologramImpl().getListener().onInteract(var1);
            }
         });
      }
   }

   public void onEntityAttack(Player var1, int var2) {
      PacketHologramSkin var3 = Service.packetHologramsContainer.getByEntityId(var1.getWorld(), var2);
      if (var3 != null && !(var3.getLocation().distanceSquared(var1.getLocation()) > 16.0)) {
         float var4 = Version.getHandler().getAttackDamage(var1);
         if (!(var4 <= 0.0F)) {
            this.dispatchInteractEvent(new PlayerInteractHologramEntityEvent(var1, var3.getHologramImpl(), true), () -> {
               if (var3.getHologramImpl().getListener() != null) {
                  var3.getHologramImpl().getListener().onAttack(var1, var4);
               }
            });
         }
      }
   }

   public void onPlayerMove(Player var1) {
      Service.packetHologramsContainer.onPlayerQuit(var1);
   }

   public void onChunkUnload(Player var1, int var2, int var3) {
      Service.packetHologramsContainer.onPlayerUnloadChunk(var1, var2, var3);
   }

   private void dispatchInteractEvent(PlayerInteractHologramEntityEvent var1, Runnable var2) {
      if (PlayerInteractHologramEntityEvent.getHandlerList().getRegisteredListeners().length == 0) {
         var2.run();
      } else {
         Service.synchronizer.runOnMainThread(() -> {
            Bukkit.getPluginManager().callEvent(var1);
            if (!var1.isCancelled()) {
               var2.run();
            }
         });
      }
   }
}
