package de.marcely.bedwars.network.packet.reader;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.compat.VersionInfo;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.nms.NMSClass;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.network.packet.NettyInjection;
import de.marcely.bedwars.network.packet.PacketReader;

public class OutGameEvent implements PacketReader {
   private final Field Wy = this.resolveEventField();
   private final Object Wz = this.findEventType(0);

   public Class<?> getPacketClass() {
      return NMSClass.gameEventPacketClass;
   }

   public boolean isAsync() {
      return false;
   }

   @Nullable
   public Object read(Object var1, NettyInjection var2) {
      if (!Service.arenasContainer.isPlaying(var2.getPlayer())) {
         return var1;
      }

      Object var3 = ReflectionUtil.getFieldValue(this.Wy, var1);
      return var3 != this.Wz ? var1 : null;
   }

   private Field resolveEventField() {
      VersionInfo var1 = Version.getInfo();
      Class var2 = this.getPacketClass();
      if (this.usesMojmapNames(var1)) {
         return ReflectionUtil.getDeclaredField(var2, "event");
      } else if (var1.isAtLeast(Version.R4_20)) {
         return ReflectionUtil.getDeclaredField(var2, "u");
      } else if (var1.isAtLeast(Version.R3_20)) {
         return ReflectionUtil.getDeclaredField(var2, "t");
      } else if (var1.isAtLeast(Version.R2_20)) {
         return ReflectionUtil.getDeclaredField(var2, "s");
      } else if (var1.isAtLeast(Version.R1_17)) {
         return ReflectionUtil.getDeclaredField(var2, "r");
      } else {
         return var1.isAtLeast(Version.R1_16) ? ReflectionUtil.getDeclaredField(var2, "m") : ReflectionUtil.getDeclaredField(var2, "b");
      }
   }

   private Object findEventType(int var1) {
      if (Version.getInfo().isAtMost(Version.R1_15)) {
         return var1;
      }

      String var2;
      if (this.usesMojmapNames(Version.getInfo())) {
         var2 = "id";
      } else {
         var2 = "b";
      }

      for (Field var6 : this.getPacketClass().getFields()) {
         int var7 = var6.getModifiers();
         if (Modifier.isStatic(var7) && Modifier.isPublic(var7) && var6.getType().getDeclaringClass() == this.getPacketClass()) {
            Object var8 = ReflectionUtil.getFieldValue(var6, null);
            int var9 = (Integer)ReflectionUtil.getDeclaredFieldValue(var6.getType(), var2, var8);
            if (var9 == var1) {
               return var8;
            }
         }
      }

      throw new IllegalStateException("There's no type object with the id " + var1);
   }
}
