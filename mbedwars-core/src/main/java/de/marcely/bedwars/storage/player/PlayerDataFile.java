package de.marcely.bedwars.storage.player;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.game.inventory.PlayerData;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.util.UUID;
import org.bukkit.entity.Player;

@Deprecated
public class PlayerDataFile {
   @Nullable
   public static PlayerData loadLegacyPlayerData(Player var0, boolean var1, boolean var2) { try {
      if (var1) {
         FileInputStream var3 = new FileInputStream(getLegacyFile(var0.getUniqueId()));
         ObjectInputStream var4 = new ObjectInputStream(var3);
         PlayerData var5 = (PlayerData)var4.readObject();
         var4.close();
         return var5;
      }

      if (var2) {
         var0.getInventory().clear();
      }

      return null;
    } catch (Throwable _st) { throw PlayerDataFile._sneakyThrow(_st); } }

   public static File getLegacyFile(UUID var0) {
      return new File(BedwarsAPI.getPlugin().getDataFolder(), "data/playerinvs/" + var0 + ".yml");
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
