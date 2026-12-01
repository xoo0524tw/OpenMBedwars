package de.marcely.bedwars.network.packet.reader;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.nms.NMSClass;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.network.packet.NettyInjection;
import de.marcely.bedwars.network.packet.PacketReader;

public final class OutMapChunkBulkPacketReader implements PacketReader {
   public Class<?> getPacketClass() {
      return NMSClass.mapChunkBulkPacketClass;
   }

   public boolean isAsync() {
      return true;
   }

   @Nullable
   public Object read(Object var1, NettyInjection var2) {
      int[] var3 = (int[])ReflectionUtil.getDeclaredFieldValue(this.getPacketClass(), "a", var1);
      int[] var4 = (int[])ReflectionUtil.getDeclaredFieldValue(this.getPacketClass(), "b", var1);
      int var5 = Math.min(var3.length, var4.length);

      for (int var6 = 0; var6 < var5; var6++) {
         var2.onChunkUnload(var3[var6], var4[var6]);
      }

      return var1;
   }
}
