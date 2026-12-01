package de.marcely.bedwars.event.entity;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.compat.VersionInfo;
import de.marcely.bedwars.network.packet.NettyInjection;
import de.marcely.bedwars.network.packet.PacketReader;
import de.marcely.bedwars.nms.NMSClass;
import de.marcely.bedwars.util.ReflectionUtil;

public final class InUseEntity implements PacketReader {
   private final Field Wo = this.resolveEntityIdField();
   private final Field Wp = this.resolveActionField();
   private final Method Wq = this.resolveActionTypeMethod();

   public Class<?> getPacketClass() {
      return NMSClass.interactPacketClass;
   }

   public boolean isAsync() {
      return true;
   }

   @Nullable
   public Object read(Object var1, NettyInjection var2) { try {
      int var3 = (Integer)ReflectionUtil.getFieldValue(this.Wo, var1);
      if (this.Wp == null) {
         var2.onEntityInteract(var3);
         return false;
      }

      String var4 = null;
      if (this.Wq != null) {
         Object var5 = ReflectionUtil.getFieldValue(this.Wp, var1);
         Object var6 = this.Wq.invoke(var5);
         int var7 = (Integer)var6.getClass().getMethod("ordinal").invoke(var6);
         switch (var7) {
            case 0:
               var4 = "INTERACT";
               break;
            case 1:
               var4 = "ATTACK";
               break;
            case 2:
               var4 = "INTERACT_AT";
         }
      } else {
         Object var8 = ReflectionUtil.getFieldValue(this.Wp, var1);
         var4 = (String)var8.getClass().getMethod("name").invoke(var8);
      }

      if (var4.equals("INTERACT_AT")) {
         var2.onEntityInteract(var3);
      } else if (var4.equals("ATTACK")) {
         var2.onEntityAttack(var3);
      }

      return var1;
    } catch (Throwable _st) { throw InUseEntity._sneakyThrow(_st); } }

   private Field resolveEntityIdField() {
      VersionInfo var1 = Version.getInfo();
      Class var2 = this.getPacketClass();
      if (this.usesMojmapNames(var1)) {
         return ReflectionUtil.getDeclaredField(var2, "entityId");
      } else {
         return var1.isAtLeast(Version.R4_20) ? ReflectionUtil.getDeclaredField(var2, "b") : ReflectionUtil.getDeclaredField(var2, "a");
      }
   }

   private Field resolveActionField() {
      VersionInfo var1 = Version.getInfo();
      Class var2 = this.getPacketClass();
      if (this.usesMojmapNames(var1)) {
         return null;
      } else if (var1.isAtLeast(Version.R4_20)) {
         return ReflectionUtil.getDeclaredField(var2, "c");
      } else {
         return var1.isAtLeast(Version.R1_17) ? ReflectionUtil.getDeclaredField(var2, "b") : ReflectionUtil.getDeclaredField(var2, "action");
      }
   }

   private Method resolveActionTypeMethod() {
      VersionInfo var1 = Version.getInfo();
      if (!var1.isOlderThan(Version.R1_17) && !this.usesMojmapNames(var1)) {
         Class var2 = this.resolveActionField().getType();
         return ReflectionUtil.getDeclaredMethodOrNull(var2, "a", new Class[0]);
      } else {
         return null;
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
