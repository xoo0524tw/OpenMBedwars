package de.marcely.bedwars.network.web.packet.library;

import de.marcely.bedwars.core.module.ModuleInfo;
import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.network.web.packet.WebPacket;
import de.marcely.bedwars.network.web.packet.WebPacketType;

public final class WebGetAvailableLibrariesReplyPacket extends WebPacket {
   public ModuleInfo[] modules;

   @Override
   public WebPacketType getType() {
      return WebPacketType.GET_AVAILABLE_LIBRARIES_REPLY;
   }

   @Override
   protected void writeData(ExpandedDataOutputStream var1) {
      throw new UnsupportedOperationException();
   }

   @Override
   protected void readData(ExpandedDataInputStream var1) { try {
      this.modules = new ModuleInfo[var1.readUnsignedByte()];

      for (int var2 = 0; var2 < this.modules.length; var2++) {
         ModuleInfo var3 = new ModuleInfo();
         var3.readFrom(var1);
         this.modules[var2] = var3;
      }
    } catch (Throwable _st) { throw WebGetAvailableLibrariesReplyPacket._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
