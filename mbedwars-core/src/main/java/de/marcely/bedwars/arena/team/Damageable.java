package de.marcely.bedwars.arena.team;

import de.marcely.bedwars.api.world.hologram.HologramSkin;
import de.marcely.bedwars.api.world.hologram.skin.DamageableSkin;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.VarSound;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.hologram.packet.PacketHologramListener;

public interface Damageable extends HologramSkin, DamageableSkin {
   Object getNMSEntity();

   Entity getBukkitEntity();

   Location getLocation();

   PacketHologramListener getListener();

   @Nullable
   VarSound getDamageSound();

   @Nullable
   VarSound getDeathSound();

   default boolean setHealth(float var1) {
      try {
         float var2 = this.getHealth();
         if (var2 <= 0.0F) {
            return false;
         }

         if (var1 < 0.01) {
            var1 = 0.01F;
         }

         org.bukkit.entity.Damageable var3 = (org.bukkit.entity.Damageable)this.getBukkitEntity();
         float var4 = (float)var3.getMaxHealth();
         if (var1 > var4) {
            var1 = var4;
         }

         var3.setHealth(var1);
         if (var1 <= 0.01F) {
            Location var5 = this.getLocation();
            this.sendEntityStatusPacket((byte)3);
            if (this.getDeathSound() != null) {
               this.getDeathSound().play(var5);
            }

            Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> this.getListener().onWorldUnload(), 40L);
            return true;
         }
      } catch (Exception var6) {
         var6.printStackTrace();
      }

      return false;
   }

   default float getHealth() {
      try {
         float var1 = (float)((org.bukkit.entity.Damageable)this.getBukkitEntity()).getHealth();
         return var1 <= 0.01F ? 0.0F : var1;
      } catch (Exception var2) {
         var2.printStackTrace();
         return -1.0F;
      }
   }

   default void attack(float var1) {
      try {
         if (!this.setHealth(Math.min(this.getHealth(), 20.0F) - var1)) {
            Object var2 = Version.getEntityHandler().createHurtAnimationPacket(this.getEntityId());
            if (var2 != null) {
               for (Player var4 : this.getListener().getSeeingPlayers()) {
                  Version.getHandler().sendPacket(var4, var2);
               }
            } else {
               this.sendAnimationPacket(1);
            }

            if (this.getDamageSound() != null) {
               this.getDamageSound().play(this.getLocation());
            }
         }
      } catch (Exception var5) {
         var5.printStackTrace();
      }
   }

   default void sendEntityStatusPacket(byte var1) {
      try {
         Object var2 = Version.getEntityHandler().createEntityStatusPacket(this.getNMSEntity(), var1);

         for (Player var4 : this.getListener().getSeeingPlayers()) {
            Version.getHandler().sendPacket(var4, var2);
         }
      } catch (Exception var5) {
         var5.printStackTrace();
      }
   }

   default void sendAnimationPacket(int var1) {
      try {
         Object var2 = Version.getEntityHandler().createAnimationPacket(this.getNMSEntity(), var1);

         for (Player var4 : this.getListener().getSeeingPlayers()) {
            Version.getHandler().sendPacket(var4, var2);
         }
      } catch (Exception var5) {
         var5.printStackTrace();
      }
   }
}
