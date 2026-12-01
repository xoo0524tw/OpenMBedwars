package de.marcely.bedwars.hook.slime.classic;

import com.grinderwolf.swm.api.world.properties.SlimePropertyMap;
import com.grinderwolf.swm.internal.nbt.ByteArrayTag;
import com.grinderwolf.swm.internal.nbt.ByteTag;
import com.grinderwolf.swm.internal.nbt.CompoundMap;
import com.grinderwolf.swm.internal.nbt.CompoundTag;
import com.grinderwolf.swm.internal.nbt.DoubleTag;
import com.grinderwolf.swm.internal.nbt.FloatTag;
import com.grinderwolf.swm.internal.nbt.IntArrayTag;
import com.grinderwolf.swm.internal.nbt.IntTag;
import com.grinderwolf.swm.internal.nbt.LongArrayTag;
import com.grinderwolf.swm.internal.nbt.LongTag;
import com.grinderwolf.swm.internal.nbt.ShortArrayTag;
import com.grinderwolf.swm.internal.nbt.ShortTag;
import com.grinderwolf.swm.internal.nbt.StringTag;
import com.grinderwolf.swm.internal.nbt.Tag;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.stream.Collectors;
import de.marcely.bedwars.nbt.value.ByteArrayValue;
import de.marcely.bedwars.nbt.value.ByteValue;
import de.marcely.bedwars.nbt.CompoundBase;
import de.marcely.bedwars.nbt.CompoundValue;
import de.marcely.bedwars.nbt.value.DoubleValue;
import de.marcely.bedwars.nbt.value.FloatValue;
import de.marcely.bedwars.nbt.value.IntArrayValue;
import de.marcely.bedwars.nbt.value.IntValue;
import de.marcely.bedwars.nbt.value.LongArrayValue;
import de.marcely.bedwars.nbt.value.LongValue;
import de.marcely.bedwars.nbt.ShortArrayValue;
import de.marcely.bedwars.nbt.value.ShortValue;
import de.marcely.bedwars.nbt.value.StringValue;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.util.Named;
import de.marcely.bedwars.hook.slime.PropertiesSerializer;

public final class ClassicV2D8PropertiesSerializer extends PropertiesSerializer {
   public ClassicV2D8PropertiesSerializer(Object var1) {
      super(var1);
   }

   @Override
   public boolean isSupported(Object var1) {
      return var1 instanceof SlimePropertyMap;
   }

   @Override
   public byte[] serialize() { try {
      if (!this.isPresent()) {
         return new byte[0];
      }

      try {
         Method var1 = SlimePropertyMap.class.getMethod("toCompound");
         Named var2 = toNamedValue((CompoundTag)var1.invoke(this.get()));
         ByteArrayOutputStream var3 = new ByteArrayOutputStream();
         var2.write(new ExpandedDataOutputStream(var3));
         return var3.toByteArray();
      } catch (ReflectiveOperationException var4) {
         throw new IOException(var4);
      }
    } catch (Throwable _st) { throw ClassicV2D8PropertiesSerializer._sneakyThrow(_st); } }

   @Override
   public void deserialize(byte[] var1) { try {
      if (var1.length == 0) {
         this.set(null);
      } else {
         ExpandedDataInputStream var2 = new ExpandedDataInputStream(new ByteArrayInputStream(var1));
         Named var3 = Named.read(var2);
         CompoundTag var4 = (CompoundTag)toSwmTag((String)var3.getKey(), (ValueBase)var3.getValue());

         try {
            Method var5 = SlimePropertyMap.class.getMethod("fromCompound", CompoundTag.class);
            this.set(var5.invoke(null, var4));
         } catch (ReflectiveOperationException var6) {
            throw new IOException(var6);
         }
      }
    } catch (Throwable _st) { throw ClassicV2D8PropertiesSerializer._sneakyThrow(_st); } }

   private static Named toNamedValue(Tag<?> var0) {
      return new Named(var0.getName(), toNbtValue(var0));
   }

   private static ValueBase toNbtValue(Tag<?> var0) {
      switch (var0.getClass().getSimpleName()) {
         case "ByteTag":
            return new ByteValue(((ByteTag)var0).getValue());
         case "ShortTag":
            return new ShortValue(((ShortTag)var0).getValue());
         case "IntTag":
            return new IntValue(((IntTag)var0).getValue());
         case "LongTag":
            return new LongValue(((LongTag)var0).getValue());
         case "FloatTag":
            return new FloatValue(((FloatTag)var0).getValue());
         case "DoubleTag":
            return new DoubleValue(((DoubleTag)var0).getValue());
         case "ByteArrayTag":
            return new ByteArrayValue(((ByteArrayTag)var0).getValue());
         case "StringTag":
            return new StringValue(((StringTag)var0).getValue());
         case "CompoundTag":
            CompoundTag var3 = (CompoundTag)var0;
            CompoundValue var4 = new CompoundValue();

            for (Tag var6 : var3.getValue().values()) {
               var4.put(var6.getName(), toNbtValue(var6));
            }

            return var4;
         case "IntArrayTag":
            return new IntArrayValue(((IntArrayTag)var0).getValue());
         case "LongArrayTag":
            return new LongArrayValue(((LongArrayTag)var0).getValue());
         case "ShortArrayTag":
            return new ShortArrayValue(((ShortArrayTag)var0).getValue());
         case "ListTag":
         default:
            throw new IllegalArgumentException("Unsupported tag " + var0.getClass().getName());
      }
   }

   private static Tag<?> toSwmTag(String var0, ValueBase var1) {
      switch (var1.getType()) {
         case BYTE:
            return new ByteTag(var0, var1.asByte());
         case SHORT:
            return new ShortTag(var0, var1.asShort());
         case INTEGER:
            return new IntTag(var0, var1.asInt());
         case LONG:
            return new LongTag(var0, var1.asLong());
         case FLOAT:
            return new FloatTag(var0, var1.asFloat());
         case DOUBLE:
            return new DoubleTag(var0, var1.asDouble());
         case ARRAY_BYTE:
            return new ByteArrayTag(var0, var1.asByteArray());
         case STRING:
            return new StringTag(var0, var1.asString());
         case COMPOUND:
            return new CompoundTag(
               var0,
               new CompoundMap(((CompoundBase)var1).stream().map(var0x -> toSwmTag((String)var0x.getKey(), (ValueBase)var0x.getValue())).collect(Collectors.toList()))
            );
         case ARRAY_INTEGER:
            return new IntArrayTag(var0, var1.asIntArray());
         case ARRAY_LONG:
            return new LongArrayTag(var0, var1.asLongArray());
         case ARRAY_SHORT:
            return new ShortArrayTag(var0, var1.asShortArray());
         default:
            throw new IllegalArgumentException("Unsupported tag " + var1.getType());
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
