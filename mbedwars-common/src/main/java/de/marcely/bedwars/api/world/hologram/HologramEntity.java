package de.marcely.bedwars.api.world.hologram;

import de.marcely.bedwars.api.world.WorldStorage;
import de.marcely.bedwars.api.world.hologram.skin.HolographicHologramSkin;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.PersistentStorage.Holder;
import java.util.function.Predicate;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.metadata.Metadatable;

public interface HologramEntity extends Holder, Metadatable {
   HologramSkinType getSkinType();

   HologramSkin getSkin();

   int getMinVisibilityRadius();

   void setMinVisibilityRadius(int var1);

   Location getLocation();

   Location getSpawnLocation();

   Location getSavingLocation();

   WorldStorage getWorld();

   default void teleport(Location var1) {
      this.teleport(var1, true);
   }

   void teleport(Location var1, boolean var2);

   @Nullable
   String getDisplayName();

   boolean hasDisplayName();

   void setDisplayName(String var1);

   @Nullable
   HolographicHologramSkin getDisplayNameHolo();

   Player[] getSeeingPlayers();

   int getSeeingPlayersAmount();

   boolean isPersistent();

   void setPersistent(boolean var1);

   void setControllerType(HologramControllerType var1);

   HologramControllerType getControllerType();

   HologramController getController();

   boolean exists();

   void setPerPlayerVisibility(@Nullable Predicate<Player> var1);

   @Nullable
   Predicate<Player> getPerPlayerVisibility();

   void updatePerPlayerVisibility();

   void remove();
}
