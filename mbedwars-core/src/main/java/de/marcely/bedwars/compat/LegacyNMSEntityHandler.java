package de.marcely.bedwars.compat;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import de.marcely.bedwars.nms.NMSEntityHandler;
import de.marcely.bedwars.util.ReflectionUtil;

public final class LegacyNMSEntityHandler extends NMSEntityHandler {
   private static int majorVersion;
   private static Class<?> craftServerClass;
   private static Class<?> craftWorldClass;
   private static Class<?> craftPlayerClass;
   private static Class<?> nmsWorldClass;
   private static Class<?> minecraftServerClass;
   private static Class<?> playerInteractManagerClass;
   private static Class<?> nmsEntityClass;
   private static Class<?> entityPlayerClass;
   private static Class<?> entityHumanClass;
   private static Class<?> entityLivingClass;
   private static Class<?> dataWatcherClass;
   private static Class<?> enumPlayerInfoActionClass;
   private static Class<?> packetPlayerInfoClass;
   private static Class<?> packetNamedEntitySpawnClass;
   private static Class<?> packetEntityStatusClass;
   private static Class<?> packetEntityTeleportClass;
   private static Class<?> packetEntityHeadRotationClass;
   private static Class<?> worldServerClass;
   private static Class<?> packetRelEntityMoveLookClass;
   private static Class<?> packetEntityDestroyClass;
   private static Class<?> playerConnectionClass;
   private static Class<?> networkManagerClass;
   private static Class<?> packetEntityMetadataClass;
   private static Constructor<?> spawnEntityLivingConstructor;
   private static Constructor<?> animationPacketConstructor;
   private static Constructor<?> minecraftKeyConstructor;
   private static Field playerConnectionField;
   private static Method setLocationMethod;
   private static Method getDataWatcherMethod;
   private static Method createEntityMethod;
   private static Method registryGetMethod;
   private static Method dataWatcherSetMethod;
   private static Object addPlayerAction;
   private static Object removePlayerAction;
   private static Object age;
   private static Object skinLayersDataWatcherObject;

   public static void init(int var0, int var1, int var2) { try {
      if (var0 <= 16) {
         majorVersion = var0;
         String var3 = Bukkit.getServer().getClass().getPackage().getName();
         String var4 = var3.substring(var3.lastIndexOf(46) + 1);
         craftServerClass = Class.forName("org.bukkit.craftbukkit." + var4 + ".CraftServer");
         craftWorldClass = Class.forName("org.bukkit.craftbukkit." + var4 + ".CraftWorld");
         craftPlayerClass = Class.forName("org.bukkit.craftbukkit." + var4 + ".entity.CraftPlayer");
         nmsWorldClass = Class.forName("net.minecraft.server." + var4 + ".World");
         minecraftServerClass = Class.forName("net.minecraft.server." + var4 + ".MinecraftServer");
         playerInteractManagerClass = Class.forName("net.minecraft.server." + var4 + ".PlayerInteractManager");
         nmsEntityClass = Class.forName("net.minecraft.server." + var4 + ".Entity");
         entityPlayerClass = Class.forName("net.minecraft.server." + var4 + ".EntityPlayer");
         entityHumanClass = Class.forName("net.minecraft.server." + var4 + ".EntityHuman");
         entityLivingClass = Class.forName("net.minecraft.server." + var4 + ".EntityLiving");
         packetPlayerInfoClass = Class.forName("net.minecraft.server." + var4 + ".PacketPlayOutPlayerInfo");
         packetNamedEntitySpawnClass = Class.forName("net.minecraft.server." + var4 + ".PacketPlayOutNamedEntitySpawn");
         packetEntityStatusClass = Class.forName("net.minecraft.server." + var4 + ".PacketPlayOutEntityStatus");
         spawnEntityLivingConstructor = Class.forName("net.minecraft.server." + var4 + ".PacketPlayOutSpawnEntityLiving").getConstructor(entityLivingClass);
         packetEntityHeadRotationClass = Class.forName("net.minecraft.server." + var4 + ".PacketPlayOutEntityHeadRotation");
         packetEntityTeleportClass = Class.forName("net.minecraft.server." + var4 + ".PacketPlayOutEntityTeleport");
         dataWatcherClass = Class.forName("net.minecraft.server." + var4 + ".DataWatcher");
         worldServerClass = Class.forName("net.minecraft.server." + var4 + ".WorldServer");
         animationPacketConstructor = Class.forName("net.minecraft.server." + var4 + ".PacketPlayOutAnimation").getConstructor(nmsEntityClass, int.class);
         packetEntityDestroyClass = Class.forName("net.minecraft.server." + var4 + ".PacketPlayOutEntityDestroy");
         networkManagerClass = Class.forName("net.minecraft.server." + var4 + ".NetworkManager");
         playerConnectionClass = Class.forName("net.minecraft.server." + var4 + ".PlayerConnection");
         packetEntityMetadataClass = Class.forName("net.minecraft.server." + var4 + ".PacketPlayOutEntityMetadata");
         playerConnectionField = entityPlayerClass.getField("playerConnection");
         if (var2 < 2 && var0 < 9) {
            packetRelEntityMoveLookClass = Class.forName("net.minecraft.server." + var4 + ".PacketPlayOutRelEntityMoveLook");
         } else {
            enumPlayerInfoActionClass = Class.forName("net.minecraft.server." + var4 + ".PacketPlayOutPlayerInfo$EnumPlayerInfoAction");
            addPlayerAction = enumPlayerInfoActionClass.getMethod("valueOf", String.class).invoke(null, "ADD_PLAYER");
            removePlayerAction = enumPlayerInfoActionClass.getMethod("valueOf", String.class).invoke(null, "REMOVE_PLAYER");
            packetRelEntityMoveLookClass = Class.forName("net.minecraft.server." + var4 + ".PacketPlayOutEntity$PacketPlayOutRelEntityMoveLook");
         }

         if (var0 == 8) {
            dataWatcherSetMethod = dataWatcherClass.getMethod("watch", int.class, Object.class);
         } else {
            dataWatcherSetMethod = dataWatcherClass.getMethod("set", Class.forName("net.minecraft.server." + var4 + ".DataWatcherObject"), Object.class);
            String var5 = null;
            switch (var0) {
               case 9:
                  var5 = var2 == 1 ? "bp" : "bq";
                  break;
               case 10:
               case 12:
                  var5 = "br";
                  break;
               case 11:
               case 15:
                  var5 = "bq";
                  break;
               case 13:
                  var5 = "bx";
                  break;
               case 14:
                  var5 = "bt";
                  break;
               case 16:
                  var5 = var2 == 1 ? "bp" : "bi";
            }

            skinLayersDataWatcherObject = ReflectionUtil.getDeclaredField(entityHumanClass, var5).get(null);
         }

         Class var8 = Class.forName("net.minecraft.server." + var4 + ".EntityTypes");
         if (var0 >= 11) {
            Class var6 = Class.forName("net.minecraft.server." + var4 + ".MinecraftKey");
            minecraftKeyConstructor = var6.getConstructor(String.class);
            if (var0 >= 14) {
               Class var7 = Class.forName("net.minecraft.server." + var4 + ".IRegistry");
               age = var7.getField("ENTITY_TYPE").get(null);
               registryGetMethod = var7.getMethod("get", var6);
               createEntityMethod = var8.getMethod("a", nmsWorldClass);
            } else {
               createEntityMethod = var8.getMethod("a", var6, nmsWorldClass);
            }
         } else {
            createEntityMethod = var8.getMethod("createEntityByName", String.class, nmsWorldClass);
         }

         getDataWatcherMethod = nmsEntityClass.getMethod("getDataWatcher");
         setLocationMethod = nmsEntityClass.getMethod(var0 >= 15 ? "setPositionRotation" : "setLocation", double.class, double.class, double.class, float.class, float.class);
      }
    } catch (Throwable _st) { throw LegacyNMSEntityHandler._sneakyThrow(_st); } }

   @Override
   public Object createNpcPlayer(Object var1, World var2) { try {
      Object var3 = craftServerClass.cast(Bukkit.getServer());
      Object var4 = var3.getClass().getMethod("getServer").invoke(var3);
      Object var5 = craftWorldClass.cast(var2);
      Object var6 = var5.getClass().getMethod("getHandle").invoke(var5);
      Object var7;
      if (majorVersion >= 14) {
         var7 = playerInteractManagerClass.getDeclaredConstructor(worldServerClass).newInstance(var6);
      } else {
         var7 = playerInteractManagerClass.getDeclaredConstructor(nmsWorldClass).newInstance(var6);
      }

      return entityPlayerClass.getDeclaredConstructor(minecraftServerClass, worldServerClass, var1.getClass(), var7.getClass()).newInstance(var4, var6, var1, var7);
    } catch (Throwable _st) { throw LegacyNMSEntityHandler._sneakyThrow(_st); } }

   @Override
   public Entity getBukkitEntity(Object var1) { try {
      return (Entity)nmsEntityClass.getMethod("getBukkitEntity").invoke(var1);
    } catch (Throwable _st) { throw LegacyNMSEntityHandler._sneakyThrow(_st); } }

   @Override
   public Object getChannel(Player var1) { try {
      Object var2 = craftPlayerClass.cast(var1);
      Object var3 = craftPlayerClass.getMethod("getHandle").invoke(var2);
      Object var4 = playerConnectionField.get(var3);
      Object var5 = null;

      try {
         var5 = playerConnectionClass.getDeclaredField("networkManager").get(var4);
      } catch (NoSuchFieldException var11) {
         for (Field var10 : playerConnectionClass.getDeclaredFields()) {
            if (var10.getType() == networkManagerClass) {
               var10.setAccessible(true);
               var5 = var10.get(var4);
               break;
            }
         }
      }

      if (var5 == null) {
         throw new NoSuchFieldException("Did a deep search, but couldn't find an instance of NetworkManager.");
      }

      Field var6 = networkManagerClass.getDeclaredField("channel");
      var6.setAccessible(true);
      return var6.get(var5);
    } catch (Throwable _st) { throw LegacyNMSEntityHandler._sneakyThrow(_st); } }

   @Override
   public void setPosition(Object var1, Location var2) { try {
      setLocationMethod.invoke(var1, var2.getX(), var2.getY(), var2.getZ(), var2.getYaw(), var2.getPitch());
      this.setHeadRotation(var1, var2.getYaw());
    } catch (Throwable _st) { throw LegacyNMSEntityHandler._sneakyThrow(_st); } }

   @Override
   public Object[] createPlayerSpawnPackets(Object var1, Object var2) { try {
      Object var5 = Array.newInstance(entityPlayerClass, 1);
      Object[] var6 = (Object[])var5;
      var6[0] = var1;
      Class var3 = var5.getClass();
      Object[] var4 = var6;
      return new Object[]{
         packetPlayerInfoClass.getDeclaredConstructor(enumPlayerInfoActionClass, var3).newInstance(addPlayerAction, var4),
         packetNamedEntitySpawnClass.getDeclaredConstructor(entityHumanClass).newInstance(var1),
         packetPlayerInfoClass.getDeclaredConstructor(enumPlayerInfoActionClass, var3).newInstance(removePlayerAction, var4)
      };
    } catch (Throwable _st) { throw LegacyNMSEntityHandler._sneakyThrow(_st); } }

   @Override
   public Object createMoveLookPacket(int var1, Location var2) {
      try {
         if (majorVersion >= 14) {
            return packetRelEntityMoveLookClass.getDeclaredConstructor(int.class, short.class, short.class, short.class, byte.class, byte.class, boolean.class)
               .newInstance(var1, (short)0, (short)0, (short)0, (byte)(var2.getYaw() * 256.0F / 360.0F), (byte)(var2.getPitch() * 256.0F / 360.0F), false);
         } else {
            return majorVersion >= 9
               ? packetRelEntityMoveLookClass.getDeclaredConstructor(int.class, long.class, long.class, long.class, byte.class, byte.class, boolean.class)
                  .newInstance(var1, 0L, 0L, 0L, (byte)(var2.getYaw() * 256.0F / 360.0F), (byte)(var2.getPitch() * 256.0F / 360.0F), false)
               : packetRelEntityMoveLookClass.getDeclaredConstructor(int.class, byte.class, byte.class, byte.class, byte.class, byte.class, boolean.class)
                  .newInstance(var1, (byte)0, (byte)0, (byte)0, (byte)(var2.getYaw() * 256.0F / 360.0F), (byte)(var2.getPitch() * 256.0F / 360.0F), false);
         }
      } catch (Exception var4) {
         throw new RuntimeException("Failed to build RelEntityMoveLook Packet!");
      }
   }

   @Override
   public Object createSpawnPacket(Object var1) { try {
      return spawnEntityLivingConstructor.newInstance(var1);
    } catch (Throwable _st) { throw LegacyNMSEntityHandler._sneakyThrow(_st); } }

   @Override
   public Object createHeadRotationPacket(Object var1, float var2) {
      try {
         return packetEntityHeadRotationClass.getDeclaredConstructor(nmsEntityClass, byte.class).newInstance(var1, (byte)(var2 * 256.0F / 360.0F));
      } catch (Exception var4) {
         throw new RuntimeException("Failed to rotate an entities head!");
      }
   }

   @Override
   public Object createTeleportPacket(Object var1) {
      try {
         return packetEntityTeleportClass.getDeclaredConstructor(nmsEntityClass).newInstance(var1);
      } catch (Exception var3) {
         throw new RuntimeException("Failed to rotate an entities head!");
      }
   }

   @Override
   public Object createAnimationPacket(Object var1, int var2) {
      try {
         return animationPacketConstructor.newInstance(var1, var2);
      } catch (Exception var4) {
         throw new RuntimeException("Failed to build animation packet!");
      }
   }

   @Override
   public Object createEntityStatusPacket(Object var1, byte var2) {
      try {
         return packetEntityStatusClass.getDeclaredConstructor(nmsEntityClass, byte.class).newInstance(var1, (byte)3);
      } catch (Exception var4) {
         throw new RuntimeException("Failed to build entity status packet!");
      }
   }

   @Override
   public Object createMetadataPacket(Object var1, int var2) {
      try {
         Object var3 = getDataWatcherMethod.invoke(var1);
         return packetEntityMetadataClass.getDeclaredConstructor(int.class, dataWatcherClass, boolean.class).newInstance(var2, var3, true);
      } catch (Exception var4) {
         var4.printStackTrace();
         return null;
      }
   }

   @Override
   public Object createDestroyPacket(int var1) {
      try {
         return packetEntityDestroyClass.getDeclaredConstructor(int[].class).newInstance(new int[]{var1});
      } catch (Exception var3) {
         throw new RuntimeException("Failed to build EntityDestroyPacket");
      }
   }

   @Override
   public Object createEntity(EntityType var1, World var2) {
      try {
         Object var3 = craftWorldClass.cast(var2);
         Object var4 = var3.getClass().getMethod("getHandle").invoke(var3);
         if (majorVersion >= 11) {
            Object var5 = minecraftKeyConstructor.newInstance(var1.getName());
            if (majorVersion >= 14) {
               Object var6 = registryGetMethod.invoke(age, var5);
               return createEntityMethod.invoke(var6, var4);
            } else {
               return createEntityMethod.invoke(null, var5, var4);
            }
         } else {
            return createEntityMethod.invoke(null, var1.getName(), var4);
         }
      } catch (Exception var7) {
         throw new RuntimeException(var7);
      }
   }

   @Override
   public void enableSkinLayers(Object var1) {
      try {
         Object var2 = getDataWatcherMethod.invoke(var1);
         if (majorVersion == 8) {
            dataWatcherSetMethod.invoke(var2, 10, (byte)127);
         } else {
            dataWatcherSetMethod.invoke(var2, skinLayersDataWatcherObject, (byte)127);
         }
      } catch (Exception var3) {
         throw new RuntimeException(var3);
      }
   }

   private void setHeadRotation(Object var1, float var2) {
      String var3 = null;
      String var4 = null;
      switch (majorVersion) {
         case 8:
            var4 = "aK";
            break;
         case 9:
         case 10:
         case 11:
            var3 = "h";
            break;
         case 12:
         case 13:
         case 14:
         case 15:
         case 16:
            var3 = "setHeadRotation";
            break;
         default:
            throw new UnsupportedOperationException();
      }

      try {
         if (var4 != null) {
            entityLivingClass.getField(var4).set(var1, var2);
         } else {
            entityLivingClass.getMethod(var3, float.class).invoke(var1, var2);
         }
      } catch (Exception var6) {
         var6.printStackTrace();
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
