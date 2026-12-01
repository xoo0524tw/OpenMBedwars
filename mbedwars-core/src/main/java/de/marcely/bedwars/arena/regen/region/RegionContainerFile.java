package de.marcely.bedwars.arena.regen.region;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.Arrays;
import java.util.function.Consumer;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;
import lombok.Generated;
import org.bukkit.Location;
import de.marcely.bedwars.arena.AbstractRegionContainer;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.util.io.IOUtil;

public final class RegionContainerFile extends AbstractRegionContainer {
   public static final byte COMPRESSION_VERSION = 1;
   private static final byte DEFLATE_LEVEL = 5;
   private static final byte[] MAGIC_HEADER = new byte[]{77, 97, 114, 99, 101, 108, 121, 115, 82, 103, 110, 83, 121, 115, 116, 101, 109};
   private final File file;

   public RegionContainerFile(File var1, byte var2, Version var3, Instant var4, int var5, int var6, int var7) {
      super(var2, var3, var4, var5, var6, var7);
      this.file = var1;
   }

   public void writeFromLocation(Location var1, final Runnable var2, Consumer<Long> var3) { try {
      if (this.file == null) {
         throw new IllegalStateException("Container not constructed to write (misses file param)");
      }

      if (this.file.exists()) {
         this.file.delete();
      }

      this.file.createNewFile();
      FileOutputStream var4 = new FileOutputStream(this.file);
      var4.write(MAGIC_HEADER);
      var4.write(1);
      final ExpandedDataOutputStream var5 = new ExpandedDataOutputStream(new DeflaterOutputStream(var4, new Deflater(5)));
      super.writeRegion(var5, var1, new Runnable() {
         @Override
         public void run() {
            try {
               var5.close();
            } catch (IOException var2x) {
               var2x.printStackTrace();
            }

            var2.run();
         }
      }, var3);
    } catch (Throwable _st) { throw RegionContainerFile._sneakyThrow(_st); } }

   public static RegionContainerReadData readFromFile(File var0, int var1, int var2) { try {
      if (!var0.exists()) {
         return RegionContainerReadData.ofError(RegionContainerReadResult.ERROR_FILE_NOT_FOUND);
      }

      FileInputStream var3 = null;

      try {
         var3 = new FileInputStream(var0);
         ExpandedDataInputStream var4 = new ExpandedDataInputStream(var3);
         if (!Arrays.equals(MAGIC_HEADER, var4.readBytes(MAGIC_HEADER.length))) {
            var4.close();
            return RegionContainerReadData.ofError(RegionContainerReadResult.ERROR_INVALID_MAGIC);
         }

         byte var5 = var4.readByte();
         if (var5 >= 0 && var5 <= 1) {
            ExpandedDataInputStream var6;
            if (var5 == 0) {
               var6 = new ExpandedDataInputStream(var3);
            } else {
               byte[] var7 = IOUtil.readNBytes(new InflaterInputStream(var3), -1, true);
               var6 = new ExpandedDataInputStream(new ByteArrayInputStream(var7));
               var3.close();
            }

            return AbstractRegionContainer.readContainer(var6, var1, var2);
         } else {
            var4.close();
            return RegionContainerReadData.ofError(RegionContainerReadResult.ERROR_FILE_VERSION_UNSUPPORTED);
         }
      } catch (Exception var8) {
         if (var3 != null) {
            var3.close();
         }

         throw var8;
      }
    } catch (Throwable _st) { throw RegionContainerFile._sneakyThrow(_st); } }

   public static RegionContainerFile createForCurrentVersion(File var0, int var1, int var2, int var3) {
      return new RegionContainerFile(var0, (byte)4, Version.getInfo().getVersion(), Instant.now(), var1, var2, var3);
   }

   @Generated
   public File getFile() {
      return this.file;
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
