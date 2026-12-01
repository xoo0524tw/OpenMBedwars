package de.marcely.bedwars.hook.worldedit;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.compat.Version;

public interface WorldEditInjection {
   void setPrimaryPosition(Player var1, @Nullable Location var2);

   void setSecondaryPosition(Player var1, @Nullable Location var2);

   @Nullable
   Location getSelectionMin(Player var1);

   @Nullable
   Location getSelectionMax(Player var1);

   static WorldEditInjection create(Plugin var0) {
      return (WorldEditInjection)(Version.getInfo().getMajorVersion() >= 13 ? new WorldEditInjectionV7(var0) : new WorldEditInjectionV6(var0));
   }
}
