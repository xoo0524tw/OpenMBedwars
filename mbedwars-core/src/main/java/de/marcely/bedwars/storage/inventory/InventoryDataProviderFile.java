package de.marcely.bedwars.storage.inventory;

import de.marcely.bedwars.game.inventory.PlayerData;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.UUID;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.spectator.HubOption;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.util.Util;
import de.marcely.bedwars.storage.player.PlayerDataFile;

public final class InventoryDataProviderFile extends InventoryDataProvider {
   @Override
   public InventoryData create(UUID var1) {
      return new InventoryData(this, var1);
   }

   @Nullable
   @Override
   public InventoryData get(UUID var1) {
      try {
         return this.readFromFile(var1);
      } catch (Exception var3) {
         var3.printStackTrace();
         return null;
      }
   }

   @Override
   public void save(InventoryData var1) {
      try {
         this.writeToFile(var1);
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   @Override
   public void restoreInventory(Player var1, HubOption var2, boolean var3) {
      if (var1.isOnline()) {
         if (!ConfigValue.inventory_backup && !var3) {
            if (ConfigValue.inventory_clear) {
               BukkitUtil.resetPlayer(var1);
            }
         } else {
            InventoryData var4 = this.get(var1);
            if (var4 == null) {
               File var5 = PlayerDataFile.getLegacyFile(var1.getUniqueId());
               if (var5.exists()) {
                  Console.infoInventoryData("Found old player inventory file by " + var1.getName() + "! Trying to load, convert and delete it...");

                  try {
                     PlayerData var6 = PlayerDataFile.loadLegacyPlayerData(var1, ConfigValue.inventory_backup, ConfigValue.inventory_clear);
                     if (var6.isIngame()) {
                        var6.applyToPlayer(var1);
                     }

                     var5.delete();
                  } catch (Throwable var7) {
                     Console.warnInventoryData("An error occurred during inventory-conversion task. Deleting the deprecated file as there's no use for it.");
                     var5.delete();
                  }
               }
            } else if (var4.isStoredIngame()) {
               if (var2 != HubOption.NONE) {
                  Service.teleportationProcessor.teleportToHub(var1, var2 == HubOption.TELEPORT_OR_KICK);
               }

               var4.applySafe(var1);
               var4.setStoredIngame(false);
               var4.save();
               Service.scoreboardHandler.hide(var1);
            }
         }
      }
   }

   @Override
   public void backupInventory(Player var1, boolean var2) {
      if (ConfigValue.inventory_backup || var2) {
         InventoryData var3 = this.getOrCreate(var1);
         if (!var3.isStoredIngame()) {
            var3.captureSafe(var1);
            var3.setStoredIngame(true);
            var3.save();
         }
      }
   }

   private void writeToFile(InventoryData var1) { try {
      File var2 = new File(Util.getPlayerDataDir(var1.getId(), true), "inventory.bin");
      FileOutputStream var3 = new FileOutputStream(var2);

      try {
         InventoryDataIO.write(var1, var3);
      } catch (Throwable var7) {
         try {
            var3.close();
         } catch (Throwable var6) {
            var7.addSuppressed(var6);
         }

         throw var7;
      }

      var3.close();
    } catch (Throwable _st) { throw InventoryDataProviderFile._sneakyThrow(_st); } }

   @Nullable
   public InventoryData readFromFile(UUID var1) {
      File var2 = new File(Util.getPlayerDataDir(var1, false), "inventory.bin");
      if (!var2.exists()) {
         var2 = new File(Util.getPlayerDataDir(var1, false), "inventory.mlyinv");
      }

      if (!var2.exists()) {
         File var3 = new File(Files.legacyUnusedFile, var1 + ".mlyinv");
         if (var3.exists()) {
            try {
               InventoryData var4 = this.readFile(var3);
               this.writeToFile(var4);
               var3.delete();
               Console.info("Moved inventory data of " + var1 + " to the new directory");
               return var4;
            } catch (Exception var5) {
               throw var5;
            }
         } else {
            return null;
         }
      } else {
         return this.readFile(var2);
      }
   }

   @Nullable
   private InventoryData readFile(File var1) { try {
      if (!var1.exists()) {
         return null;
      }

      FileInputStream var2 = new FileInputStream(var1);

      InventoryData var3;
      try {
         var3 = InventoryDataIO.read(this, var2);
      } catch (Throwable var6) {
         try {
            var2.close();
         } catch (Throwable var5) {
            var6.addSuppressed(var5);
         }

         throw var6;
      }

      var2.close();
      return var3;
    } catch (Throwable _st) { throw InventoryDataProviderFile._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
