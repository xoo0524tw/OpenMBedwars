package de.marcely.bedwars.util;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import de.marcely.bedwars.compat.BukkitUtil;

public final class OptionalLocation {
   private Location location;
   private String world;

   public OptionalLocation() {
      this(null);
   }

   public OptionalLocation(@Nullable Location var1) {
      this.location = var1;
      this.world = var1 != null && BukkitUtil.isWorldLoaded(this.location) ? var1.getWorld().getName() : null;
   }

   public boolean isPresent() {
      return this.getIfLoaded() != null;
   }

   @Nullable
   public Location getIfLoaded() {
      if (this.location != null && this.world != null) {
         if (!BukkitUtil.isWorldLoaded(this.location)) {
            World var1 = Bukkit.getWorld(this.world);
            if (var1 == null) {
               return null;
            }

            this.location.setWorld(var1);
         }

         return this.location;
      } else {
         return null;
      }
   }

   @Nullable
   public Location getRaw() {
      return this.location;
   }

   @Nullable
   public String getWorldName() {
      return this.world;
   }

   public void set(@Nullable Location var1) {
      if (var1 == null) {
         this.location = null;
      } else {
         this.location = var1;
         this.world = var1.getWorld() != null ? var1.getWorld().getName() : null;
      }
   }

   public void setWorldName(@Nullable String var1) {
      this.world = var1;
      if (this.location != null) {
         if (var1 != null) {
            this.location.setWorld(Bukkit.getWorld(var1));
         } else {
            this.location.setWorld(null);
         }
      }
   }
}
