package de.marcely.bedwars.hook.worldedit;

import com.sk89q.worldedit.IncompleteRegionException;
import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.bukkit.WorldEditPlugin;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.selector.limit.PermissiveSelectorLimits;
import com.sk89q.worldedit.world.World;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public final class WorldEditInjectionV7 implements WorldEditInjection {
   protected final WorldEditPlugin Dt;

   public WorldEditInjectionV7(Plugin var1) {
      this.Dt = (WorldEditPlugin)var1;
   }

   public void setPrimaryPosition(Player var1, Location var2) {
      if (var2 != null) {
         LocalSession var3 = this.Dt.getSession(var1);
         World var4 = BukkitAdapter.adapt(var1.getWorld());
         BlockVector3 var5 = BlockVector3.at(var2.getX(), var2.getY(), var2.getZ());
         var3.getRegionSelector(var4).selectPrimary(var5, PermissiveSelectorLimits.getInstance());
      }
   }

   public void setSecondaryPosition(Player var1, Location var2) {
      if (var2 != null) {
         LocalSession var3 = this.Dt.getSession(var1);
         World var4 = BukkitAdapter.adapt(var1.getWorld());
         BlockVector3 var5 = BlockVector3.at(var2.getX(), var2.getY(), var2.getZ());
         var3.getRegionSelector(var4).selectSecondary(var5, PermissiveSelectorLimits.getInstance());
      }
   }

   public Location getSelectionMin(Player var1) {
      LocalSession var2 = this.Dt.getSession(var1);
      if (var2 != null && var2.getSelectionWorld() != null && var2.isSelectionDefined(var2.getSelectionWorld())) {
         try {
            return this.toLocation(var1.getWorld(), var2.getSelection(var2.getSelectionWorld()).getMinimumPoint());
         } catch (IncompleteRegionException var4) {
            return null;
         }
      } else {
         return null;
      }
   }

   public Location getSelectionMax(Player var1) {
      LocalSession var2 = this.Dt.getSession(var1);
      if (var2 != null && var2.getSelectionWorld() != null && var2.isSelectionDefined(var2.getSelectionWorld())) {
         try {
            return this.toLocation(var1.getWorld(), var2.getSelection(var2.getSelectionWorld()).getMaximumPoint());
         } catch (IncompleteRegionException var4) {
            return null;
         }
      } else {
         return null;
      }
   }

   @Nullable
   private Location toLocation(org.bukkit.World var1, @Nullable BlockVector3 var2) {
      return var2 == null ? null : new Location(var1, var2.getX(), var2.getY(), var2.getZ());
   }
}
