package de.marcely.bedwars.network.packet.reader;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.lang.reflect.Field;
import de.marcely.bedwars.arena.spectator.Spectator;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.compat.VersionInfo;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.nms.NMSClass;
import de.marcely.bedwars.nms.handler.VersionHandler26;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.network.packet.NettyInjection;
import de.marcely.bedwars.network.packet.PacketReader;

public final class OutEntityPacketReader implements PacketReader {
   private final Field Wr = this.resolveEntityIdField();
   @Nullable
   private final Field Ws = this.resolveDeltaYField();

   public Class<?> getPacketClass() {
      return NMSClass.moveEntityPacketClass;
   }

   public boolean isAsync() {
      return false;
   }

   @Nullable
   public Object read(Object var1, NettyInjection var2) { try {
      int var3 = this.Wr.getInt(var1);
      Spectator var4 = Service.spectatorsContainer.getByEntityId(var2.getPlayer().getWorld(), var3);
      if (var4 != null && (!ConfigValue.endlobby_tptolobby || var4.getArena().getStatus() != ArenaStatus.END_LOBBY)) {
         if (this.Ws == null) {
            return ((VersionHandler26)Version.getHandler()).withPacketEntityId(var1, var3);
         }

         this.Ws.set(var1, (byte)0);
      }

      return var1;
    } catch (Throwable _st) { throw OutEntityPacketReader._sneakyThrow(_st); } }

   private Field resolveEntityIdField() {
      VersionInfo var1 = Version.getInfo();
      Class var2 = this.getPacketClass();
      return this.usesMojmapNames(var1) ? ReflectionUtil.getDeclaredField(var2, "entityId") : ReflectionUtil.getDeclaredField(var2, "a");
   }

   @Nullable
   private Field resolveDeltaYField() {
      VersionInfo var1 = Version.getInfo();
      if (!var1.isNewerThan(Version.R1_26) && (var1.getMajorVersion() != 26 || var1.getPatchVersion() < 3)) {
         Class var2 = this.getPacketClass();
         return this.usesMojmapNames(var1) ? ReflectionUtil.getDeclaredField(var2, "ya") : ReflectionUtil.getDeclaredField(var2, "c");
      } else {
         return null;
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
