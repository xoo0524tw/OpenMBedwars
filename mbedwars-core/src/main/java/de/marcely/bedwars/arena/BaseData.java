package de.marcely.bedwars.arena;

import de.marcely.bedwars.libraries.com.google.gson.annotations.SerializedName;
import de.marcely.bedwars.tools.location.XYZYP;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import de.marcely.bedwars.config.legacy.OldDataConfig;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.util.OptionalLocation;
import de.marcely.bedwars.util.Util;

public final class BaseData {
   public static final OptionalLocation HUB_LOCATION = new OptionalLocation();

   public static void load() {
      if (!Files.baseJsonFile.exists()) {
         OldDataConfig.migrate();
      } else {
         try {
            BufferedReader var0 = java.nio.file.Files.newBufferedReader(Files.baseJsonFile.toPath(), StandardCharsets.UTF_8);

            try {
               applyData((BaseData.BaseDataModel)Util.GSON.fromJson(var0, BaseData.BaseDataModel.class));
            } catch (Throwable var4) {
               if (var0 != null) {
                  try {
                     var0.close();
                  } catch (Throwable var3) {
                     var4.addSuppressed(var3);
                  }
               }

               throw var4;
            }

            if (var0 != null) {
               var0.close();
            }
         } catch (Exception var5) {
            var5.printStackTrace();
         }
      }
   }

   private static void applyData(BaseData.BaseDataModel var0) {
      if (var0.hubWorld != null && var0.hubPosition != null) {
         HUB_LOCATION.set(var0.hubPosition.toLocation(null));
         HUB_LOCATION.setWorldName(var0.hubWorld);
      }
   }

   public static void save() {
      try {
         BufferedWriter var0 = java.nio.file.Files.newBufferedWriter(Files.baseJsonFile.toPath(), StandardCharsets.UTF_8);

         try {
            var0.write(Util.GSON_PRETTY.toJson(serializeData()));
         } catch (Throwable var4) {
            if (var0 != null) {
               try {
                  var0.close();
               } catch (Throwable var3) {
                  var4.addSuppressed(var3);
               }
            }

            throw var4;
         }

         if (var0 != null) {
            var0.close();
         }
      } catch (IOException var5) {
         var5.printStackTrace();
      }
   }

   private static BaseData.BaseDataModel serializeData() {
      BaseData.BaseDataModel var0 = new BaseData.BaseDataModel();
      if (HUB_LOCATION.getRaw() != null) {
         var0.hubWorld = HUB_LOCATION.getWorldName();
         var0.hubPosition = new XYZYP(HUB_LOCATION.getRaw());
      }

      return var0;
   }

   @de.marcely.bedwars.annotation.DontObfuscate.a
   public static final class BaseDataModel {
      @SerializedName(value = "hubWorld", alternate = {"gu", "eZ"})
      public String hubWorld;
      @SerializedName(value = "hubPosition", alternate = {"gv", "fa"})
      public XYZYP hubPosition;

      private BaseDataModel() {
      }
   }
}
