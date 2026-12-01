package de.marcely.bedwars.network.packet.reader;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.nms.NMSClass;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.network.packet.NettyInjection;
import de.marcely.bedwars.network.packet.PacketReader;

public final class OutMapChunkPacketReader implements PacketReader {
   public Class<?> getPacketClass() {
      return NMSClass.mapChunkPacketClass;
   }

   public boolean isAsync() {
      return true;
   }

   @Nullable
   public Object read(Object var1, NettyInjection var2) {
      int var3;
      int var4;
      if (Version.getInfo().getMajorVersion() >= 17) {
         var3 = (Integer)ReflectionUtil.getDeclaredFieldValue(this.getPacketClass(), "b", var1);
         var4 = (Integer)ReflectionUtil.getDeclaredFieldValue(this.getPacketClass(), "c", var1);
      } else {
         if (Version.getInfo().getMajorVersion() <= 8) {
            boolean var5 = (Boolean)ReflectionUtil.getDeclaredFieldValue(this.getPacketClass(), "d", var1);
            if (var5) {
               Object var6 = ReflectionUtil.getDeclaredFieldValue(this.getPacketClass(), "c", var1);
               if (var6 == null) {
                  return var1;
               }

               int var7 = (Integer)ReflectionUtil.getDeclaredFieldValue(var6.getClass(), "b", var6);
               if (var7 == 0) {
                  return var1;
               }
            }
         }

         var3 = (Integer)ReflectionUtil.getDeclaredFieldValue(this.getPacketClass(), "a", var1);
         var4 = (Integer)ReflectionUtil.getDeclaredFieldValue(this.getPacketClass(), "b", var1);
      }

      var2.onChunkUnload(var3, var4);
      return var1;
   }
}
