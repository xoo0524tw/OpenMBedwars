package de.marcely.bedwars.nbt;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.util.Named;
import de.marcely.bedwars.nbt.value.ByteArrayValue;
import de.marcely.bedwars.nbt.value.ByteValue;
import de.marcely.bedwars.nbt.value.CollectionValue;
import de.marcely.bedwars.nbt.value.DoubleValue;
import de.marcely.bedwars.nbt.value.FloatValue;
import de.marcely.bedwars.nbt.value.IntArrayValue;
import de.marcely.bedwars.nbt.value.IntValue;
import de.marcely.bedwars.nbt.value.LongArrayValue;
import de.marcely.bedwars.nbt.value.LongValue;
import de.marcely.bedwars.nbt.value.ShortValue;
import de.marcely.bedwars.nbt.value.StringValue;

public final class ValueIO {
   public static void write(ValueBase var0, ExpandedDataOutputStream var1) { try {
      var1.writeByte(var0.getType().getId());
      writePayload(var0, var1);
    } catch (Throwable _st) { throw ValueIO._sneakyThrow(_st); } }

   private static void writePayload(ValueBase var0, ExpandedDataOutputStream var1) { try {
      switch (var0.getType()) {
         case BYTE:
            var1.writeByte(var0.asByte());
            break;
         case SHORT:
            var1.writeShort(var0.asShort());
            break;
         case INTEGER:
            var1.writeInt(var0.asInt());
            break;
         case LONG:
            var1.writeLong(var0.asLong());
            break;
         case FLOAT:
            var1.writeFloat(var0.asFloat());
            break;
         case DOUBLE:
            var1.writeDouble(var0.asDouble());
            break;
         case STRING:
            var1.writeString(var0.asString());
            break;
         case BOOLEAN:
            var1.writeBoolean(var0.asBoolean());
            break;
         case COLLECTION:
            List<ValueBase> var11 = var0.asList();
            var1.writeShort(var11.size());

            for (ValueBase var18 : var11) {
               write(var18, var1);
            }
            break;
         case ARRAY_BYTE:
            var1.writeByteArray(var0.asByteArray());
            break;
         case ARRAY_INTEGER:
            int[] var10 = var0.asIntArray();
            var1.writeShort(var10.length);

            for (int var22 : var10) {
               var1.writeInt(var22);
            }
            break;
         case COMPOUND:
            var1.writeShort(((CompoundBase)var0).size());

            for (Entry var13 : var0.asEntries()) {
               Named.write(var1, (String)var13.getKey(), (ValueBase)var13.getValue());
            }
            break;
         case ARRAY_LONG:
            long[] var8 = var0.asLongArray();
            var1.writeShort(var8.length);

            for (long var21 : var8) {
               var1.writeLong(var21);
            }
            break;
         case ARRAY_SHORT:
            short[] var2 = var0.asShortArray();
            var1.writeShort(var2.length);

            for (short var6 : var2) {
               var1.writeShort(var6);
            }
      }
    } catch (Throwable _st) { throw ValueIO._sneakyThrow(_st); } }

   @Nullable
   public static ValueBase read(ExpandedDataInputStream var0) { try {
      ValueType var1 = ValueType.fromId(var0.readByte());
      if (var1 == null) {
         return null;
      }

      switch (var1) {
         case BYTE:
            return new ByteValue(var0.readByte());
         case SHORT:
            return new ShortValue(var0.readShort());
         case INTEGER:
            return new IntValue(var0.readInt());
         case LONG:
            return new LongValue(var0.readLong());
         case FLOAT:
            return new FloatValue(var0.readFloat());
         case DOUBLE:
            return new DoubleValue(var0.readDouble());
         case STRING:
            return new StringValue(var0.readString());
         case BOOLEAN:
            return new BooleanValue(var0.readBoolean());
         case COLLECTION:
            int var9 = var0.readUnsignedShort();
            ArrayList var13 = new ArrayList(var9);

            for (int var14 = 0; var14 < var9; var14++) {
               var13.add(read(var0));
            }

            return new CollectionValue(var13);
         case ARRAY_BYTE:
            return new ByteArrayValue(var0.readByteArray());
         case ARRAY_INTEGER:
            int[] var8 = new int[var0.readUnsignedShort()];

            for (int var12 = 0; var12 < var8.length; var12++) {
               var8[var12] = var0.readInt();
            }

            return new IntArrayValue(var8);
         case COMPOUND:
            int var7 = var0.readUnsignedShort();
            CompoundValue var11 = new CompoundValue();

            for (int var4 = 0; var4 < var7; var4++) {
               Named var5 = Named.read(var0);
               var11.put((String)var5.getKey(), (ValueBase)var5.getValue());
            }

            return var11;
         case ARRAY_LONG:
            long[] var6 = new long[var0.readUnsignedShort()];

            for (int var10 = 0; var10 < var6.length; var10++) {
               var6[var10] = var0.readLong();
            }

            return new LongArrayValue(var6);
         case ARRAY_SHORT:
            short[] var2 = new short[var0.readUnsignedShort()];

            for (int var3 = 0; var3 < var2.length; var3++) {
               var2[var3] = var0.readShort();
            }

            return new ShortArrayValue(var2);
         default:
            throw new IllegalStateException("Missing implementation");
      }
    } catch (Throwable _st) { throw ValueIO._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
