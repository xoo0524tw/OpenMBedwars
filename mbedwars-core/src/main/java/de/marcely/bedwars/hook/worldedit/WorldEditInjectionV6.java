package de.marcely.bedwars.hook.worldedit;

import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.LocalWorld;
import com.sk89q.worldedit.Vector;
import com.sk89q.worldedit.bukkit.BukkitUtil;
import com.sk89q.worldedit.bukkit.WorldEditPlugin;
import com.sk89q.worldedit.bukkit.selections.Selection;
import com.sk89q.worldedit.regions.RegionSelector;
import com.sk89q.worldedit.regions.selector.limit.SelectorLimits;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public final class WorldEditInjectionV6 implements WorldEditInjection {
   protected final WorldEditPlugin Ds;

   public WorldEditInjectionV6(Plugin var1) {
      this.Ds = (WorldEditPlugin)var1;
   }

   public void setPrimaryPosition(Player var1, Location var2) {
      LocalSession var3 = this.Ds.getSession(var1);
      if (var3 != null) {
         LocalWorld var4 = BukkitUtil.getLocalWorld(var2.getWorld());
         RegionSelector var5 = var3.getRegionSelector(var4);
         selectPrimary(var2, var5);
      }
   }

   public void setSecondaryPosition(Player var1, Location var2) {
      LocalSession var3 = this.Ds.getSession(var1);
      if (var3 != null) {
         LocalWorld var4 = BukkitUtil.getLocalWorld(var2.getWorld());
         RegionSelector var5 = var3.getRegionSelector(var4);
         selectSecondary(var2, var5);
      }
   }

   public Location getSelectionMin(Player var1) {
      Selection var2 = this.getSelection(var1);
      return var2 != null ? var2.getMinimumPoint() : null;
   }

   public Location getSelectionMax(Player var1) {
      Selection var2 = this.getSelection(var1);
      return var2 != null ? var2.getMaximumPoint() : null;
   }

   @Nullable
   private Selection getSelection(Player var1) {
      try {
         return (Selection)WorldEditPlugin.class.getMethod("getSelection", Player.class).invoke(this.Ds, var1);
      } catch (Exception var3) {
         throw new RuntimeException(var3);
      }
   }

   private static void selectPrimary(Location var0, RegionSelector var1) {
      selectPosition(var0, var1, "Primary");
   }

   private static void selectSecondary(Location var0, RegionSelector var1) {
      selectPosition(var0, var1, "Secondary");
   }

   private static void selectPosition(Location var0, RegionSelector var1, String var2) {
      Vector var3 = BukkitUtil.toVector(var0);

      try {
         RegionSelector.class.getMethod("select" + var2, Vector.class, SelectorLimits.class).invoke(var1, var3, null);
      } catch (Exception var5) {
         throw new RuntimeException(var5);
      }
   }
}
