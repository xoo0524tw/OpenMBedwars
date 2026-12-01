package de.marcely.bedwars.network.packet.reader;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.nms.NMSClass;
import de.marcely.bedwars.network.packet.NettyInjection;
import de.marcely.bedwars.network.packet.PacketReader;

public final class OutPositionPacketReader implements PacketReader {
   public Class<?> getPacketClass() {
      return NMSClass.playerPositionPacketClass;
   }

   public boolean isAsync() {
      return true;
   }

   @Nullable
   public Object read(Object var1, NettyInjection var2) {
      if (var2.isInjected()) {
         var2.setInjected(false);
         var2.onPlayerMove();
      }

      return var1;
   }
}
