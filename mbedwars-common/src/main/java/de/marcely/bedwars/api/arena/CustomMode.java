package de.marcely.bedwars.api.arena;

import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.tools.Validate;
import java.util.Collection;
import java.util.stream.Collectors;
import org.bukkit.plugin.Plugin;

public abstract class CustomMode {
   public abstract String getName();

   public abstract Plugin getPlugin();

   public abstract void onRegister();

   public abstract void onUnregister();

   public CustomModeType getType() {
      return CustomModeType.UNCATEGORIZED;
   }

   protected final boolean attemptSet(Arena var1) {
      Validate.notNull(var1, "arena");
      return BedwarsAPILayer.INSTANCE.setMode(var1, this);
   }

   protected final boolean unset(Arena var1) {
      Validate.notNull(var1, "arena");
      return var1.getCustomMode() != this ? false : BedwarsAPILayer.INSTANCE.unsetMode(var1);
   }

   public final boolean is(Arena var1) {
      Validate.notNull(var1, "arena");
      return var1.getCustomMode() == this;
   }

   public final Collection<Arena> getArenas() {
      return GameAPI.get().getArenas().stream().filter(var1 -> var1.getCustomMode() == this).collect(Collectors.toList());
   }

   public final boolean isRegistered() {
      return BedwarsAPILayer.INSTANCE.isRegistered(this);
   }
}
