package de.marcely.bedwars.hologram;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.game.IEntity;
import de.marcely.bedwars.game.location.XYZW;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Deprecated
public class LegacyHologramsLoader {
   @Nullable
   public static List<IEntity> loadLegacyHolographics() {
      File var0 = getLegacyHolographicsFile();
      if (!var0.exists()) {
         return null;
      }

      try {
         ObjectInputStream var1 = new ObjectInputStream(new FileInputStream(var0));
         Map<?, List<IEntity>> var2 = (Map<?, List<IEntity>>)var1.readObject();
         var1.close();
         var0.delete();
         ArrayList<IEntity> var3 = new ArrayList<>();
         var2.values().forEach(var3::addAll);
         return var3;
      } catch (Exception var4) {
         var4.printStackTrace();
         return null;
      }
   }

   @Nullable
   public static List<XYZW> loadLegacyHolograms() {
      File var0 = getLegacyHologramsFile();
      if (!var0.exists()) {
         return null;
      }

      try {
         ObjectInputStream var1 = new ObjectInputStream(new FileInputStream(var0));
         List var2 = (List)var1.readObject();
         var1.close();
         var0.delete();
         return var2;
      } catch (Exception var3) {
         var3.printStackTrace();
         return null;
      }
   }

   private static File getLegacyHolographicsFile() {
      return new File(BedwarsAPI.getPlugin().getDataFolder(), "data/holographics.cfg");
   }

   private static File getLegacyHologramsFile() {
      return new File(BedwarsAPI.getPlugin().getDataFolder(), "data/holograms.cfg");
   }
}
