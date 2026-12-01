package de.marcely.bedwars.nms.v1_26_R1;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentPatch.SplitResult;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket.Type;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.CraftSound;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import de.marcely.bedwars.nbt.CompoundBase;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.nbt.ValueType;
import de.marcely.bedwars.util.ReflectionUtil;

public final class HelperR1_26 {
   @Nullable
   private static Method asBukkitMirrorMethod;

   public static <T extends Comparable<T>> String getBlockStatePropertyName(Property<T> var0, Comparable<?> var1) {
      return var0.getName(var1);
   }

   public static <T extends Comparable<T>, V extends T> BlockState withBlockStateProperty(BlockState var0, Object var1, Object var2) {
      return (BlockState)var0.setValue((Property)var1, (Comparable)var2);
   }

   public static void mergeCompound(CompoundTag var0, CompoundTag var1) {
      for (String var3 : var0.keySet()) {
         Tag var4 = var0.get(var3);
         if (var4.getId() == 10) {
            CompoundTag var5 = (CompoundTag)var4;
            Optional var6 = var1.getCompound(var3);
            if (var6.isPresent() && !((CompoundTag)var6.get()).isEmpty()) {
               mergeCompound(var5, (CompoundTag)var6.get());
            } else {
               var1.put(var3, var5);
            }
         } else {
            var1.put(var3, var4);
         }
      }
   }

   public static Tag encodeItemStack(Provider var0, ItemStack var1, Tag var2) {
      if (var1.isEmpty()) {
         throw new IllegalStateException("Cannot encode empty ItemStack");
      }

      Optional<Tag> var3 = getDataResult(ItemStack.CODEC.encode(var1, var0.createSerializationContext(NbtOps.INSTANCE), var2));
      return var3.orElseThrow(() -> new IllegalStateException("Failed to encode ItemStack to NBT"));
   }

   public static Tag encodeItemStack(Provider var0, ItemStack var1) {
      if (var1.isEmpty()) {
         throw new IllegalStateException("Cannot encode empty ItemStack");
      }

      Optional<Tag> var2 = getDataResult(ItemStack.CODEC.encodeStart(var0.createSerializationContext(NbtOps.INSTANCE), var1));
      return var2.orElseThrow(() -> new IllegalStateException("Failed to encode ItemStack to NBT"));
   }

   public static Optional<ItemStack> decodeItemStack(Provider var0, Tag var1) {
      return getDataResult(ItemStack.CODEC.parse(var0.createSerializationContext(NbtOps.INSTANCE), var1));
   }

   public static org.bukkit.inventory.ItemStack asBukkitMirror(ItemStack var0) {
      try {
         return CraftItemStack.asCraftMirror(var0);
      } catch (NoSuchMethodError var4) {
         try {
            if (asBukkitMirrorMethod == null) {
               asBukkitMirrorMethod = ReflectionUtil.getDeclaredMethod(CraftItemStack.class, "asBukkitMirror", new Class[]{ItemStack.class});
            }

            return (org.bukkit.inventory.ItemStack)asBukkitMirrorMethod.invoke(null, var0);
         } catch (ReflectiveOperationException var3) {
            throw new RuntimeException(var3);
         }
      }
   }

   public static ServerGamePacketListenerImpl getConnection(ServerPlayer var0) {
      return var0.connection;
   }

   public static Identifier getBlockKey(Block var0) {
      return BuiltInRegistries.BLOCK.getKey(var0);
   }

   public static EntityType<?> getEntityTypeByKey(String var0) {
      return (EntityType<?>)((Reference)BuiltInRegistries.ENTITY_TYPE.get(Identifier.parse(var0)).get()).value();
   }

   public static Packet<?> createSoundPacket(Location var0, Sound var1, float var2, float var3, long var4) {
      return new ClientboundSoundPacket(CraftSound.bukkitToMinecraftHolder(var1), SoundSource.MASTER, var0.getX(), var0.getY(), var0.getZ(), var2, var3, var4);
   }

   public static Packet<?> createSoundPacket(Location var0, String var1, float var2, float var3, long var4) {
      return new ClientboundSoundPacket(
         Holder.direct(SoundEvent.createVariableRangeEvent(Identifier.parse(var1))),
         SoundSource.MASTER,
         var0.getX(),
         var0.getY(),
         var0.getZ(),
         var2,
         var3,
         var4
      );
   }

   public static CompoundBase wrapCompound(CompoundTag var0) {
      return NBTMirrorR1_26.wrapCompound(var0);
   }

   public static ValueBase wrapValue(Tag var0) {
      return NBTMirrorR1_26.wrapValue(var0);
   }

   public static CompoundTag toNmsCompound(CompoundBase var0) {
      CompoundTag var1 = NBTMirrorR1_26.unwrapCompound(var0);
      if (var1 != null) {
         return var1;
      }

      var1 = new CompoundTag();

      for (Entry var3 : var0.asEntries()) {
         Tag var4 = toNmsNbtTag((ValueBase)var3.getValue());
         if (var4 != null) {
            var1.put((String)var3.getKey(), var4);
         }
      }

      return var1;
   }

   public static Tag toNmsNbtTag(ValueBase var0) {
      if (var0.getType() == ValueType.COMPOUND) {
         return toNmsCompound((CompoundBase)var0);
      }

      Tag var1 = NBTMirrorR1_26.unwrapValue(var0);
      if (var1 != null) {
         return var1;
      }

      switch (var0.getType()) {
         case BYTE:
            return ByteTag.valueOf(var0.asByte());
         case SHORT:
            return ShortTag.valueOf(var0.asShort());
         case INTEGER:
            return IntTag.valueOf(var0.asInt());
         case LONG:
            return LongTag.valueOf(var0.asLong());
         case FLOAT:
            return FloatTag.valueOf(var0.asFloat());
         case DOUBLE:
            return DoubleTag.valueOf(var0.asDouble());
         case ARRAY_BYTE:
            return new ByteArrayTag(var0.asByteArray());
         case STRING:
            return StringTag.valueOf(var0.asString());
         case BOOLEAN:
            return ByteTag.valueOf((byte)(var0.asBoolean() ? 1 : 0));
         case COLLECTION:
            ListTag var5 = new ListTag();

            for (ValueBase var3 : var0.asList()) {
               Tag var4 = toNmsNbtTag(var3);
               if (var4 != null) {
                  var5.add(var4);
               }
            }

            return var5;
         case ARRAY_INTEGER:
            return new IntArrayTag(var0.asIntArray());
         case ARRAY_LONG:
            return new LongArrayTag(var0.asLongArray());
         default:
            return null;
      }
   }

   @Nullable
   public static String serializeComponents(DataComponentPatch var0, Provider var1) {
      RegistryOps var2 = var1.createSerializationContext(NbtOps.INSTANCE);
      SplitResult var3 = var0.split();
      Stream<String> var4 = ((Stream<net.minecraft.core.component.TypedDataComponent>)var3.added().stream()).<String>flatMap(var1x -> {
         Identifier var2x = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(var1x.type());
         if (var2x == null) {
            return Stream.<String>empty();
         }

         Optional<Object> var3x = getDataResult(var1x.encodeValue(var2));
         return var3x.<Stream<String>>map(var1xx -> Stream.of(var2x.toString() + "=" + var1xx)).orElseGet(Stream::empty);
      });
      Stream<String> var5 = var3.removed().stream().<String>flatMap(var0x -> {
         Identifier var1x = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(var0x);
         return var1x != null ? Stream.of("!" + var1x.toString()) : Stream.<String>empty();
      });
      String var6 = Stream.<CharSequence>concat(var4, var5).collect(Collectors.joining(String.valueOf(',')));
      return var6.isEmpty() ? null : '[' + var6 + ']';
   }

   private static <T> Optional<T> getDataResult(Object var0) {
      try {
         return (Optional<T>)var0.getClass().getMethod("result").invoke(var0);
      } catch (Exception var2) {
         throw new RuntimeException("Failed to get result from DataResult", var2);
      }
   }

   public static void sendGameStatePacket(Player var0, Type var1, float var2) {
      getConnection(((CraftPlayer)var0).getHandle()).send(new ClientboundGameEventPacket(var1, var2));
   }
}
