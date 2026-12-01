package de.marcely.bedwars.network.web.packet;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;

public abstract class WebPacket {
   public abstract WebPacketType getType();

   protected abstract void writeData(ExpandedDataOutputStream var1);

   protected abstract void readData(ExpandedDataInputStream var1);

   public void write(ExpandedDataOutputStream var1) { try {
      var1.writeByte(this.getType().getId());
      this.writeData(var1);
    } catch (Throwable _st) { throw WebPacket._sneakyThrow(_st); } }

   @Nullable
   public static WebPacket read(ExpandedDataInputStream var0) { try {
      WebPacketType var1 = WebPacketType.fromId(var0.readByte());
      if (var1 != null) {
         WebPacket var2 = var1.createPacket();
         var2.readData(var0);
         return var2;
      } else {
         return null;
      }
    } catch (Throwable _st) { throw WebPacket._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
