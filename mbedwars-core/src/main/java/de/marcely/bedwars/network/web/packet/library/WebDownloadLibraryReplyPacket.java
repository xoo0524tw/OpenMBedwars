package de.marcely.bedwars.network.web.packet.library;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.core.module.ModuleInfo;
import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.network.web.packet.WebPacket;
import de.marcely.bedwars.network.web.packet.WebPacketType;

public final class WebDownloadLibraryReplyPacket extends WebPacket {
   public ModuleInfo moduleInfo;
   public byte requestId;
   @Nullable
   public byte[] data;

   @Override
   public WebPacketType getType() {
      return WebPacketType.DOWNLOAD_LIBRARY_REPLY;
   }

   @Override
   protected void writeData(ExpandedDataOutputStream var1) {
      throw new UnsupportedOperationException();
   }

   @Override
   protected void readData(ExpandedDataInputStream var1) { try {
      this.moduleInfo = new ModuleInfo();
      this.moduleInfo.readFrom(var1);
      this.requestId = var1.readByte();
      this.data = var1.readByteArray();
    } catch (Throwable _st) { throw WebDownloadLibraryReplyPacket._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
