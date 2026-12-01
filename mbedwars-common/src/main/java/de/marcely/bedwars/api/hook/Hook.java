package de.marcely.bedwars.api.hook;

import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.plugin.Plugin;

public interface Hook {
   HookCategory getCategory();

   Plugin getManagingPlugin();

   @Nullable
   Plugin getHookedPlugin();

   default boolean isActive() {
      return BedwarsAPILayer.INSTANCE.isActive(this);
   }
}
