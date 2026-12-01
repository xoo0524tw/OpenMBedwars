package de.marcely.bedwars.nms.v1_21_R7;

import java.util.Optional;
import java.util.Map.Entry;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.c;
import net.minecraft.core.HolderLookup.a;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.DynamicOpsNBT;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagByteArray;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.nbt.NBTTagLongArray;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.PacketPlayOutGameStateChange;
import net.minecraft.network.protocol.game.PacketPlayOutNamedSoundEffect;
import net.minecraft.resources.MinecraftKey;
import net.minecraft.server.level.EntityPlayer;
import net.minecraft.server.network.PlayerConnection;
import net.minecraft.sounds.SoundCategory;
import net.minecraft.sounds.SoundEffect;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.IBlockData;
import net.minecraft.world.level.block.state.properties.IBlockState;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.v1_21_R7.CraftSound;
import org.bukkit.craftbukkit.v1_21_R7.entity.CraftPlayer;
import org.bukkit.entity.Player;
import de.marcely.bedwars.nbt.CompoundBase;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.nbt.ValueType;

public final class HelperR7_21 {
   public static <T extends Comparable<T>> String getBlockStatePropertyName(IBlockState<T> var0, Comparable<?> var1) {
      return var0.b(var1);
   }

   public static <T extends Comparable<T>, V extends T> IBlockData withBlockStateProperty(IBlockData var0, Object var1, Object var2) {
      return (IBlockData)var0.b((IBlockState)var1, (Comparable)var2);
   }

   public static void mergeCompound(NBTTagCompound var0, NBTTagCompound var1) {
      for (String var3 : var0.e()) {
         NBTBase var4 = var0.a(var3);
         if (var4.b() == 10) {
            NBTTagCompound var5 = (NBTTagCompound)var4;
            Optional var6 = var1.m(var3);
            if (var6.isPresent() && !((NBTTagCompound)var6.get()).j()) {
               mergeCompound(var5, (NBTTagCompound)var6.get());
            } else {
               var1.a(var3, var5);
            }
         } else {
            var1.a(var3, var4);
         }
      }
   }

   public static NBTBase encodeItemStack(a var0, ItemStack var1, NBTBase var2) {
      if (var1.f()) {
         throw new IllegalStateException("Cannot encode empty ItemStack");
      }

      Optional<NBTBase> var3 = getDataResult(ItemStack.b.encode(var1, var0.a(DynamicOpsNBT.a), var2));
      return var3.orElseThrow(() -> new IllegalStateException("Failed to encode ItemStack to NBT"));
   }

   public static NBTBase encodeItemStack(a var0, ItemStack var1) {
      if (var1.f()) {
         throw new IllegalStateException("Cannot encode empty ItemStack");
      }

      Optional<NBTBase> var2 = getDataResult(ItemStack.b.encodeStart(var0.a(DynamicOpsNBT.a), var1));
      return var2.orElseThrow(() -> new IllegalStateException("Failed to encode ItemStack to NBT"));
   }

   public static Optional<ItemStack> decodeItemStack(a var0, NBTBase var1) {
      return getDataResult(ItemStack.b.parse(var0.a(DynamicOpsNBT.a), var1));
   }

   private static <T> Optional<T> getDataResult(Object var0) {
      try {
         return (Optional<T>)var0.getClass().getMethod("result").invoke(var0);
      } catch (Exception var2) {
         throw new RuntimeException("Failed to get result from DataResult", var2);
      }
   }

   public static PlayerConnection getConnection(EntityPlayer var0) {
      return var0.g;
   }

   public static MinecraftKey getBlockKey(Block var0) {
      return BuiltInRegistries.e.b(var0);
   }

   public static EntityTypes<?> getEntityTypeByKey(String var0) {
      return (EntityTypes<?>)((c)BuiltInRegistries.g.c(MinecraftKey.a(var0)).get()).a();
   }

   public static Packet<?> createSoundPacket(Location var0, Sound var1, float var2, float var3, long var4) {
      return new PacketPlayOutNamedSoundEffect(
         CraftSound.bukkitToMinecraftHolder(var1), SoundCategory.a, var0.getX(), var0.getY(), var0.getZ(), var2, var3, var4
      );
   }

   public static Packet<?> createSoundPacket(Location var0, String var1, float var2, float var3, long var4) {
      return new PacketPlayOutNamedSoundEffect(
         Holder.a(SoundEffect.a(MinecraftKey.a(var1))), SoundCategory.a, var0.getX(), var0.getY(), var0.getZ(), var2, var3, var4
      );
   }

   public static CompoundBase wrapCompound(NBTTagCompound var0) {
      return NBTMirrorR7_21.wrapCompound(var0);
   }

   public static ValueBase wrapValue(NBTBase var0) {
      return NBTMirrorR7_21.wrapValue(var0);
   }

   public static NBTTagCompound toNmsCompound(CompoundBase var0) {
      NBTTagCompound var1 = NBTMirrorR7_21.unwrapCompound(var0);
      if (var1 != null) {
         return var1;
      }

      var1 = new NBTTagCompound();

      for (Entry var3 : var0.asEntries()) {
         NBTBase var4 = toNmsNbtTag((ValueBase)var3.getValue());
         if (var4 != null) {
            var1.a((String)var3.getKey(), var4);
         }
      }

      return var1;
   }

   public static NBTBase toNmsNbtTag(ValueBase var0) {
      if (var0.getType() == ValueType.COMPOUND) {
         return toNmsCompound((CompoundBase)var0);
      }

      NBTBase var1 = NBTMirrorR7_21.unwrapValue(var0);
      if (var1 != null) {
         return var1;
      }

      switch (var0.getType()) {
         case BYTE:
            return NBTTagByte.a(var0.asByte());
         case SHORT:
            return NBTTagShort.a(var0.asShort());
         case INTEGER:
            return NBTTagInt.a(var0.asInt());
         case LONG:
            return NBTTagLong.a(var0.asLong());
         case FLOAT:
            return NBTTagFloat.a(var0.asFloat());
         case DOUBLE:
            return NBTTagDouble.a(var0.asDouble());
         case ARRAY_BYTE:
            return new NBTTagByteArray(var0.asByteArray());
         case STRING:
            return NBTTagString.a(var0.asString());
         case BOOLEAN:
            return NBTTagByte.a((byte)(var0.asBoolean() ? 1 : 0));
         case COLLECTION:
            NBTTagList var5 = new NBTTagList();

            for (ValueBase var3 : var0.asList()) {
               NBTBase var4 = toNmsNbtTag(var3);
               if (var4 != null) {
                  var5.add(var4);
               }
            }

            return var5;
         case ARRAY_INTEGER:
            return new NBTTagIntArray(var0.asIntArray());
         case ARRAY_LONG:
            return new NBTTagLongArray(var0.asLongArray());
         default:
            return null;
      }
   }

   public static void sendGameStatePacket(Player var0, net.minecraft.network.protocol.game.PacketPlayOutGameStateChange.a var1, float var2) {
      getConnection(((CraftPlayer)var0).getHandle()).b(new PacketPlayOutGameStateChange(var1, var2));
   }
}
