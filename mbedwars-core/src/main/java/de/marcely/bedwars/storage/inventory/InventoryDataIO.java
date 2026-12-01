package de.marcely.bedwars.storage.inventory;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.UUID;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;
import lombok.Generated;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.nbt.CompoundValue;
import de.marcely.bedwars.nbt.ValueIO;
import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.util.io.IOUtil;

public final class InventoryDataIO {
   private static final byte CONTAINER_VERSION = 0;
   private static final byte DATA_VERSION = 0;
   private static final byte COMPRESSION_LEVEL = 5;
   private static final byte[] MAGIC_HEADER = new byte[]{77, 97, 114, 99, 101, 108, 121, 115, 73, 110, 118, 83, 121, 115, 116, 101, 109};

   public static void write(InventoryData var0, OutputStream var1) { try {
      var1.write(MAGIC_HEADER);
      var1.write(0);
      ExpandedDataOutputStream var2 = new ExpandedDataOutputStream(new DeflaterOutputStream(var1, new Deflater(5)));
      writeData(var0, var2);
      var2.close();
    } catch (Throwable _st) { throw InventoryDataIO._sneakyThrow(_st); } }

   private static void writeData(InventoryData var0, ExpandedDataOutputStream var1) { try {
      var1.writeByte(0);
      var1.writeString(Version.getInfo().getVersion().name());
      var1.writeString(var0.getId().toString());
      var1.writeBoolean(var0.isStoredIngame());
      ValueIO.write(var0.getData(), var1);
    } catch (Throwable _st) { throw InventoryDataIO._sneakyThrow(_st); } }

   public static InventoryData read(InventoryDataProvider var0, InputStream var1) {
      return readStream(var0, new ExpandedDataInputStream(var1));
   }

   private static InventoryData readStream(InventoryDataProvider var0, ExpandedDataInputStream var1) { try {
      if (!Arrays.equals(MAGIC_HEADER, var1.readBytes(MAGIC_HEADER.length))) {
         throw new IOException("Invalid magic");
      } else {
         byte var2 = var1.readByte();
         if (var2 >= 0 && var2 <= 0) {
            byte[] var3 = IOUtil.readNBytes(new InflaterInputStream(var1), -1, true);
            return readData(var0, new ExpandedDataInputStream(new ByteArrayInputStream(var3)));
         } else {
            throw new IOException("Unsupported file version (" + var2 + ")");
         }
      }
    } catch (Throwable _st) { throw InventoryDataIO._sneakyThrow(_st); } }

   private static InventoryData readData(InventoryDataProvider var0, ExpandedDataInputStream var1) { try {
      byte var2 = var1.readByte();
      if (var2 >= 0 && var2 <= 0) {
         var1.readString();
         UUID var3 = UUID.fromString(var1.readString());
         boolean var4 = var1.readBoolean();
         CompoundValue var5 = (CompoundValue)ValueIO.read(var1);
         InventoryData var6 = var0.create(var3);
         var6.setStoredIngame(var4);
         var6.setData(var5);
         return var6;
      } else {
         throw new IOException("Unsupported version (" + var2 + ")");
      }
    } catch (Throwable _st) { throw InventoryDataIO._sneakyThrow(_st); } }

   @Generated
   private InventoryDataIO() {
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
