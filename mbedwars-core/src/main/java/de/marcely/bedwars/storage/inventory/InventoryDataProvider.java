package de.marcely.bedwars.storage.inventory;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.UUID;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.spectator.HubOption;

public abstract class InventoryDataProvider {
   public abstract InventoryData create(UUID var1);

   @Nullable
   public abstract InventoryData get(UUID var1);

   @Nullable
   public InventoryData get(OfflinePlayer var1) {
      return this.get(var1.getUniqueId());
   }

   public InventoryData getOrCreate(Player var1) {
      InventoryData var2 = this.get(var1);
      if (var2 != null) {
         return var2;
      }

      var2 = this.create(var1.getUniqueId());

      try {
         var2.captureSafe(var1);
      } catch (Exception var4) {
         var4.printStackTrace();
      }

      return var2;
   }

   public abstract void save(InventoryData var1);

   public abstract void restoreInventory(Player var1, HubOption var2, boolean var3);

   public void restoreInventory(Player var1, HubOption var2) {
      this.restoreInventory(var1, var2, false);
   }

   public abstract void backupInventory(Player var1, boolean var2);

   public void backupInventory(Player var1) {
      this.backupInventory(var1, false);
   }

   public static InventoryDataProvider createDefault() {
      return new InventoryDataProviderConcurrent(new InventoryDataProviderFile());
   }
}
