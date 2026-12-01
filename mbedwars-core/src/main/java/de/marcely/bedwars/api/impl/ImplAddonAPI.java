package de.marcely.bedwars.api.impl;

import de.marcely.bedwars.api.AddonAPI;
import de.marcely.bedwars.api.BedwarsAddon;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.File;
import java.util.Collection;
import java.util.Collections;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Registry;

public final class ImplAddonAPI implements AddonAPI {
   public Collection<BedwarsAddon> getAll() {
      return Collections.unmodifiableCollection(Registry.BEDWARS_ADDON.getValues());
   }

   public BedwarsAddon[] getByPlugin(Plugin var1) {
      return Registry.BEDWARS_ADDON.getValues().stream().filter(var1x -> var1x.getPlugin().equals(var1)).toArray(BedwarsAddon[]::new);
   }

   @Nullable
   public BedwarsAddon getByName(String var1) {
      return (BedwarsAddon)Registry.BEDWARS_ADDON.get(var1).orElse(null);
   }

   public File getFolder() {
      return Files.addonsDir;
   }
}
