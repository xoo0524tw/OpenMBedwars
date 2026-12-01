package de.marcely.bedwars.storage.world;

import de.marcely.bedwars.api.world.block.BlockType;
import de.marcely.bedwars.api.world.block.SpecialBlock;
import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.api.world.hologram.HologramEntity;
import de.marcely.bedwars.libraries.com.google.gson.JsonArray;
import de.marcely.bedwars.libraries.com.google.gson.JsonElement;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import java.io.File;
import org.bukkit.Location;
import de.marcely.bedwars.api.impl.world.ImplSpecialBlock;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hologram.packet.PacketHologram;
import de.marcely.bedwars.hologram.packet.PacketHologramController;
import de.marcely.bedwars.hologram.packet.PacketHologramFactory;
import de.marcely.bedwars.util.Util;

public final class WorldStoragePersistanceFileHandler implements WorldStoragePersistanceHandler {
   private final ImplWorldStorage worldStorage;
   private final File directory;

   public WorldStoragePersistanceFileHandler(ImplWorldStorage var1, File var2) {
      this.worldStorage = var1;
      this.directory = var2;
   }

   public boolean isAsync() {
      return false;
   }

   public void load() {
      try {
         this.loadBlocks();
         this.loadHolograms();
      } catch (Exception var2) {
         var2.printStackTrace();
      }
   }

   public void saveAsync() {
      boolean var1 = this.directory.exists();
      Service.parallelFileIO.executeSafe(() -> this.saveBlocks(var1));
      Service.parallelFileIO.executeSafe(() -> this.saveHolograms(var1));
   }

   private synchronized void loadBlocks() {
      File var1 = new File(this.directory, "blocks.json");
      Service.parallelFileIO.read(var1, var1x -> {
         for (JsonElement var4 : (JsonArray)Util.GSON.fromJson(var1x, JsonArray.class)) {
            JsonObject var5 = var4.getAsJsonObject();
            BlockType var6 = BlockType.fromId(var5.get("type").getAsString());
            if (var6 != null) {
               ImplSpecialBlock var7 = ImplSpecialBlock.createBlock(var6, this.worldStorage, var5.get("x").getAsInt(), var5.get("y").getAsShort(), var5.get("z").getAsInt());

               try {
                  var7.deserializeData(var5.getAsJsonObject("data"));
               } catch (Throwable var9) {
                  var9.printStackTrace();
                  continue;
               }

               var7.getPersistentStorageImpl().readFromJson(var5, "persistent-api");
               this.worldStorage.addBlockInternal(var7, false);
            }
         }
      });
   }

   private synchronized void loadHolograms() {
      File var1 = new File(this.directory, "holograms.json");
      Service.parallelFileIO
         .read(
            var1,
            var1x -> {
               for (JsonElement var4 : (JsonArray)Util.GSON.fromJson(var1x, JsonArray.class)) {
                  JsonObject var5 = var4.getAsJsonObject();
                  HologramControllerType var6 = HologramControllerType.fromInternalId(var5.get("type").getAsString());
                  if (var6 != null) {
                     PacketHologramController var7 = PacketHologramFactory.createController(var6);

                     try {
                        var7.deserialize(var5.getAsJsonObject("data"));
                     } catch (Throwable var9) {
                        var9.printStackTrace();
                        continue;
                     }

                     PacketHologram var8 = PacketHologramFactory.spawn(
                        var7,
                        new Location(
                           this.worldStorage.asBukkit(),
                           var5.get("x").getAsDouble(),
                           var5.get("y").getAsDouble(),
                           var5.get("z").getAsDouble(),
                           var5.get("yaw").getAsFloat(),
                           var5.get("pitch").getAsFloat()
                        ),
                        this.worldStorage,
                        false
                     );
                     var8.setPersistent(true);
                     var8.getPersistentStorageImpl().readFromJson(var5, "persistent-api");
                  }
               }
            }
         );
   }

   private synchronized void saveBlocks(boolean var1) {
      File var2 = new File(this.directory, "blocks.json");
      JsonArray var3 = new JsonArray();

      for (SpecialBlock var5 : this.worldStorage.getBlocks()) {
         ImplSpecialBlock var6 = (ImplSpecialBlock)var5;
         JsonObject var7 = new JsonObject();
         var7.addProperty("type", var6.getType().getId());
         var7.addProperty("x", var6.getX());
         var7.addProperty("y", var6.getY());
         var7.addProperty("z", var6.getZ());

         try {
            JsonObject var8 = new JsonObject();
            var6.serializeData(var8);
            var7.add("data", var8);
         } catch (Throwable var9) {
            var9.printStackTrace();
            continue;
         }

         var6.getPersistentStorageImpl().writeToJson(var7, "persistent-api");
         var3.add(var7);
      }

      if (var3.isEmpty() && var1) {
         var2.delete();
      } else if (!var3.isEmpty()) {
         Service.parallelFileIO.writeAtomic(var2, var1x -> Util.GSON.toJson(var3, var1x));
      }
   }

   private synchronized void saveHolograms(boolean var1) {
      File var2 = new File(this.directory, "holograms.json");
      JsonArray var3 = new JsonArray();

      for (HologramEntity var5 : this.worldStorage.getHolograms()) {
         PacketHologram var6 = (PacketHologram)var5;
         if (var6.isPersistent()) {
            JsonObject var7 = new JsonObject();
            Location var8 = var6.getSavingLocation();
            var7.addProperty("type", var6.getControllerType().getInternalId());
            var7.addProperty("x", var8.getX());
            var7.addProperty("y", var8.getY());
            var7.addProperty("z", var8.getZ());
            var7.addProperty("yaw", var8.getYaw());
            var7.addProperty("pitch", var8.getPitch());

            try {
               JsonObject var9 = new JsonObject();
               var6.getControllerImpl().serialize(var9);
               var7.add("data", var9);
            } catch (Throwable var10) {
               var10.printStackTrace();
               continue;
            }

            var6.getPersistentStorageImpl().writeToJson(var7, "persistent-api");
            var3.add(var7);
         }
      }

      if (var3.isEmpty() && var1) {
         var2.delete();
      } else if (!var3.isEmpty()) {
         Service.parallelFileIO.writeAtomic(var2, var1x -> Util.GSON.toJson(var3, var1x));
      }
   }
}
