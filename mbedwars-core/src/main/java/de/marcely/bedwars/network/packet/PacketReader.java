package de.marcely.bedwars.network.packet;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.IdentityHashMap;
import java.util.Map;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.compat.VersionInfo;
import de.marcely.bedwars.event.entity.InAttackEntity;
import de.marcely.bedwars.event.entity.InUseEntity;
import de.marcely.bedwars.network.packet.reader.OutEntityPacketReader;
import de.marcely.bedwars.network.packet.reader.OutEntityTeleportPacketReader;
import de.marcely.bedwars.network.packet.reader.OutGameEvent;
import de.marcely.bedwars.network.packet.reader.OutMapChunkBulkPacketReader;
import de.marcely.bedwars.network.packet.reader.OutMapChunkPacketReader;
import de.marcely.bedwars.network.packet.reader.OutPositionPacketReader;
import de.marcely.bedwars.network.packet.reader.OutRespawnPacketReader;

public interface PacketReader {
   Class<?> getPacketClass();

   boolean isAsync();

   @Nullable
   Object read(Object var1, NettyInjection var2) throws Exception;

   default boolean usesMojmapNames(VersionInfo var1) {
      return var1.isAtLeast(Version.R1_26);
   }

   class Registry {
      private static final Map<Class<?>, PacketReader> Wl = new IdentityHashMap<>();
      private static final Map<Class<?>, PacketReader> Wm = new IdentityHashMap<>();

      private Registry() {
      }

      @Nullable
      public static PacketReader getInboundReader(Class<?> var0) {
         return Wl.get(var0);
      }

      @Nullable
      public static PacketReader getOutboundReader(Class<?> var0) {
         return Wm.get(var0);
      }

      public static void init() {
         Wl.clear();
         Wm.clear();
         registerReader(InUseEntity.class, Wl);
         registerReader(OutEntityPacketReader.class, Wm);
         registerReader(OutEntityTeleportPacketReader.class, Wm);
         registerReader(OutPositionPacketReader.class, Wm);
         registerReader(OutRespawnPacketReader.class, Wm);
         registerReader(OutGameEvent.class, Wm);
         if (Version.getInfo().getMajorVersion() <= 8) {
            registerReader(OutMapChunkBulkPacketReader.class, Wm);
         }

         if (Version.getInfo().getMajorVersion() <= 17) {
            registerReader(OutMapChunkPacketReader.class, Wm);
         }

         if (Version.getInfo().getMajorVersion() >= 26) {
            registerReader(InAttackEntity.class, Wl);
         }
      }

      private static void registerReader(Class<? extends PacketReader> var0, Map<Class<?>, PacketReader> var1) {
         try {
            PacketReader var2 = (PacketReader)var0.newInstance();
            if (var2.getPacketClass() == null) {
               throw new IllegalStateException("Unsupported packet for current version: " + var0.getName());
            }

            var1.put(var2.getPacketClass(), var2);
         } catch (Exception var3) {
            var3.printStackTrace();
            throw new SecurityException("Failed to initiate " + var0.getName());
         }
      }
   }
}
