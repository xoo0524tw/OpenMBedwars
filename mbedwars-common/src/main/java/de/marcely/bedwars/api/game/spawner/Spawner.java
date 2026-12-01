package de.marcely.bedwars.api.game.spawner;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.game.spawner.SpawnerDurationModifier.Operation;
import de.marcely.bedwars.api.world.hologram.HologramEntity;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.location.XYZ;
import java.util.Collection;
import java.util.List;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public interface Spawner {
   Arena getArena();

   XYZ getLocation();

   DropType getDropType();

   double getCurrentDropDuration();

   List<SpawnerDurationModifier> getDropDurationModifiers();

   SpawnerDurationModifier addDropDurationModifier(String var1, Plugin var2, Operation var3, double var4);

   boolean removeDropDurationModifier(SpawnerDurationModifier var1);

   @Nullable
   SpawnerDurationModifier getDropDurationModifier(String var1);

   int getInternalClock();

   int getRemainingNextDropTime();

   @Nullable
   String[] getOverridingHologramLines();

   void setOverridingHologramLines(@Nullable String[] var1);

   default void drop() {
      this.drop(false, null);
   }

   default void drop(boolean var1) {
      this.drop(var1, null);
   }

   void drop(boolean var1, @Nullable ItemStack[] var2);

   int getNearbyItemsCount();

   Collection<Item> getDroppedItems();

   void setMaxNearbyItems(int var1);

   int getMaxNearbyItems();

   void setDropAmount(int var1);

   int getDropAmount();

   @Nullable
   HologramEntity getHologram();

   boolean exists();

   boolean remove();
}
