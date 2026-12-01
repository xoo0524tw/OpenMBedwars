package de.marcely.bedwars.api;

import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.File;
import java.util.Collection;
import org.bukkit.plugin.Plugin;

public interface AddonAPI {
   Collection<BedwarsAddon> getAll();

   BedwarsAddon[] getByPlugin(Plugin var1);

   @Nullable
   BedwarsAddon getByName(String var1);

   File getFolder();

   static AddonAPI get() {
      return BedwarsAPILayer.INSTANCE.getAddonAPI();
   }
}
