package de.marcely.bedwars.event.entity;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.lang.reflect.Field;
import de.marcely.bedwars.network.packet.NettyInjection;
import de.marcely.bedwars.network.packet.PacketReader;
import de.marcely.bedwars.nms.NMSClass;
import de.marcely.bedwars.util.ReflectionUtil;

public final class InAttackEntity implements PacketReader {
   private final Field Wn = this.resolveEntityIdField();

   public Class<?> getPacketClass() {
      return NMSClass.attackPacketClass;
   }

   public boolean isAsync() {
      return true;
   }

   @Nullable
   public Object read(Object var1, NettyInjection var2) {
      int var3 = (Integer)ReflectionUtil.getFieldValue(this.Wn, var1);
      var2.onEntityAttack(var3);
      return var1;
   }

   private Field resolveEntityIdField() {
      return ReflectionUtil.getDeclaredField(this.getPacketClass(), "entityId");
   }
}
