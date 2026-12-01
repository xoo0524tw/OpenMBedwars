package de.marcely.bedwars.nms;

import java.lang.reflect.Field;
import org.bukkit.Bukkit;

public final class NMSClass {
   public static Class<?> interactPacketClass;
   public static Class<?> moveEntityPacketClass;
   public static Class<?> mapChunkPacketClass;
   public static Class<?> mapChunkBulkPacketClass;
   public static Class<?> entityTeleportPacketClass;
   public static Class<?> respawnPacketClass;
   public static Class<?> playerPositionPacketClass;
   public static Class<?> attackPacketClass;
   public static Class<?> gameEventPacketClass;
   public static Field unhandledTagsField;

   public static void init(int var0, int var1, int var2) {
      try {
         String var3 = Bukkit.getServer().getClass().getPackage().getName();
         unhandledTagsField = Class.forName(var3 + ".inventory.CraftMetaItem").getDeclaredField("unhandledTags");
         unhandledTagsField.setAccessible(true);
         if (var0 >= 26) {
            entityTeleportPacketClass = Class.forName("net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket");
            moveEntityPacketClass = Class.forName("net.minecraft.network.protocol.game.ClientboundMoveEntityPacket");
            respawnPacketClass = Class.forName("net.minecraft.network.protocol.game.ClientboundRespawnPacket");
            playerPositionPacketClass = Class.forName("net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket");
            interactPacketClass = Class.forName("net.minecraft.network.protocol.game.ServerboundInteractPacket");
            attackPacketClass = Class.forName("net.minecraft.network.protocol.game.ServerboundAttackPacket");
            gameEventPacketClass = Class.forName("net.minecraft.network.protocol.game.ClientboundGameEventPacket");
         } else if (var0 >= 17) {
            entityTeleportPacketClass = Class.forName("net.minecraft.network.protocol.game.PacketPlayOutEntityTeleport");
            moveEntityPacketClass = Class.forName("net.minecraft.network.protocol.game.PacketPlayOutEntity");
            respawnPacketClass = Class.forName("net.minecraft.network.protocol.game.PacketPlayOutRespawn");
            playerPositionPacketClass = Class.forName("net.minecraft.network.protocol.game.PacketPlayOutPosition");
            interactPacketClass = Class.forName("net.minecraft.network.protocol.game.PacketPlayInUseEntity");
            gameEventPacketClass = Class.forName("net.minecraft.network.protocol.game.PacketPlayOutGameStateChange");
            if (var0 == 17) {
               mapChunkPacketClass = Class.forName("net.minecraft.network.protocol.game.PacketPlayOutMapChunk");
            }
         } else {
            String var4 = var3.substring(var3.lastIndexOf(46) + 1);
            entityTeleportPacketClass = Class.forName("net.minecraft.server." + var4 + ".PacketPlayOutEntityTeleport");
            mapChunkPacketClass = Class.forName("net.minecraft.server." + var4 + ".PacketPlayOutMapChunk");
            moveEntityPacketClass = Class.forName("net.minecraft.server." + var4 + ".PacketPlayOutEntity");
            respawnPacketClass = Class.forName("net.minecraft.server." + var4 + ".PacketPlayOutRespawn");
            playerPositionPacketClass = Class.forName("net.minecraft.server." + var4 + ".PacketPlayOutPosition");
            interactPacketClass = Class.forName("net.minecraft.server." + var4 + ".PacketPlayInUseEntity");
            gameEventPacketClass = Class.forName("net.minecraft.server." + var4 + ".PacketPlayOutGameStateChange");
            if (var0 <= 8) {
               mapChunkBulkPacketClass = Class.forName("net.minecraft.server." + var4 + ".PacketPlayOutMapChunkBulk");
            }
         }
      } catch (Throwable var5) {
         throw sneakyThrow(var5);
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException sneakyThrow(Throwable e) throws E {
      throw (E)e;
   }
}
