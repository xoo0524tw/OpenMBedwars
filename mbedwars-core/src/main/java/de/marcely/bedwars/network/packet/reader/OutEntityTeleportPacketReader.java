package de.marcely.bedwars.network.packet.reader;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.lang.reflect.Field;
import de.marcely.bedwars.arena.spectator.Spectator;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.compat.VersionInfo;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.nms.NMSClass;
import de.marcely.bedwars.nms.handler.VersionHandler26;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.network.packet.NettyInjection;
import de.marcely.bedwars.network.packet.PacketReader;

public final class OutEntityTeleportPacketReader implements PacketReader {
   private final Field Wt = this.resolveEntityIdField();
   private final Field Wu = this.resolveYField();
   private final Field Wv = this.resolvePositionMoveRotationField();
   private final Field Ww = this.resolvePositionField();
   private final Field Wx = this.resolveVec3YField();

   public Class<?> getPacketClass() {
      return NMSClass.entityTeleportPacketClass;
   }

   public boolean isAsync() {
      return false;
   }

   @Nullable
   public Object read(Object var1, NettyInjection var2) { try {
      int var3 = this.Wt.getInt(var1);
      Spectator var4 = Service.spectatorsContainer.getByEntityId(var2.getPlayer().getWorld(), var3);
      if (var4 != null && var4.getArena().getStatus() != ArenaStatus.END_LOBBY) {
         if (this.Wx != null) {
            Object var5 = this.Wv.get(var1);
            Object var6 = this.Ww.get(var5);
            this.Wx.setDouble(var6, -20.0);
         } else {
            if (this.Wu == null) {
               return ((VersionHandler26)Version.getHandler()).withTeleportY(var1, -20.0);
            }

            if (Version.getInfo().getMajorVersion() >= 9) {
               this.Wu.setDouble(var1, -20.0);
            } else {
               this.Wu.setInt(var1, (int)Math.floor(-640.0));
            }
         }
      }

      return var1;
    } catch (Throwable _st) { throw OutEntityTeleportPacketReader._sneakyThrow(_st); } }

   private Field resolveEntityIdField() {
      VersionInfo var1 = Version.getInfo();
      Class var2 = this.getPacketClass();
      if (this.usesMojmapNames(var1)) {
         return ReflectionUtil.getDeclaredField(var2, "id");
      } else {
         return var1.isAtLeast(Version.R4_20) ? ReflectionUtil.getDeclaredField(var2, "b") : ReflectionUtil.getDeclaredField(var2, "a");
      }
   }

   private Field resolveYField() {
      VersionInfo var1 = Version.getInfo();
      Class var2 = this.getPacketClass();
      if (var1.isAtLeast(Version.R2_21)) {
         return null;
      } else {
         return var1.isAtLeast(Version.R4_20) ? ReflectionUtil.getDeclaredField(var2, "d") : ReflectionUtil.getDeclaredField(var2, "c");
      }
   }

   private Field resolvePositionMoveRotationField() {
      VersionInfo var1 = Version.getInfo();
      Class var2 = this.getPacketClass();
      return !var1.isOlderThan(Version.R2_21) && !this.usesMojmapNames(var1) ? ReflectionUtil.getDeclaredField(var2, "c") : null;
   }

   private Field resolvePositionField() {
      VersionInfo var1 = Version.getInfo();
      Class var2 = this.getPacketClass();
      return !var1.isOlderThan(Version.R2_21) && !this.usesMojmapNames(var1) ? ReflectionUtil.getDeclaredField(var2, "b") : null;
   }

   private Field resolveVec3YField() {
      VersionInfo var1 = Version.getInfo();
      Class var2 = this.getPacketClass();
      return !var1.isOlderThan(Version.R2_21) && !this.usesMojmapNames(var1) ? ReflectionUtil.getDeclaredField(var2, "e") : null;
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
