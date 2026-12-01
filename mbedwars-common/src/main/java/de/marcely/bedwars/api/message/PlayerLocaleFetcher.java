package de.marcely.bedwars.api.message;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Locale;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public abstract class PlayerLocaleFetcher {
   public abstract Plugin getPlugin();

   public final boolean isDefault() {
      return BedwarsAPI.getMessageAPI().getDefaultLocaleFetcher() == this;
   }

   @Nullable
   public abstract Locale fetch(Player var1);

   @Nullable
   public String fetchAsString(Player var1) {
      Locale var2 = this.fetch(var1);
      return var2 != null ? var2.toString() : null;
   }
}
