package de.marcely.bedwars.nbt;

import com.google.common.collect.Iterators;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import de.marcely.bedwars.util.CryptoUtil;

public interface ValueBase {
   ValueType getType();

   boolean equalsValue(ValueBase var1);

   default byte asByte() {
      return 0;
   }

   default short asShort() {
      return 0;
   }

   default int asInt() {
      return 0;
   }

   default long asLong() {
      return 0L;
   }

   default float asFloat() {
      return 0.0F;
   }

   default double asDouble() {
      return 0.0;
   }

   default String asString() {
      return "";
   }

   default boolean asBoolean() {
      return false;
   }

   default <T2 extends ValueBase> List<T2> asList() {
      return Collections.emptyList();
   }

   default List<String> asStringList() {
      return Collections.emptyList();
   }

   default Iterable<Entry<String, ValueBase>> asEntries() {
      return ValueBase.EmptyEntriesIterable.INSTANCE;
   }

   default byte[] asByteArray() {
      return new byte[0];
   }

   default short[] asShortArray() {
      return new short[0];
   }

   default int[] asIntArray() {
      return new int[0];
   }

   default long[] asLongArray() {
      return CryptoUtil.intsToLongs(this.asIntArray());
   }

   abstract class AbstractValue implements ValueBase {
      @Override
      public boolean equalsValue(ValueBase var1) {
         if (var1 == this) {
            return true;
         }

         ValueType var2 = this.getType();
         if (var2 != var1.getType()) {
            return false;
         }

         switch (var2) {
            case BYTE:
               return this.asByte() == var1.asByte();
            case SHORT:
               return this.asShort() == var1.asShort();
            case INTEGER:
               return this.asInt() == var1.asInt();
            case LONG:
               return this.asLong() == var1.asLong();
            case FLOAT:
               return this.asFloat() == var1.asFloat();
            case DOUBLE:
               return this.asDouble() == var1.asDouble();
            case STRING:
               return this.asString().equals(var1.asString());
            case BOOLEAN:
               return this.asBoolean() == var1.asBoolean();
            case COLLECTION:
               return this.asList().equals(var1.asList());
            case ARRAY_BYTE:
               return Arrays.equals(this.asByteArray(), var1.asByteArray());
            case ARRAY_INTEGER:
               return Arrays.equals(this.asIntArray(), var1.asIntArray());
            case ARRAY_LONG:
               return Arrays.equals(this.asLongArray(), var1.asLongArray());
            default:
               throw new IllegalArgumentException("Missing implementation for " + var2);
         }
      }

      @Override
      public boolean equals(Object var1) {
         return !(var1 instanceof ValueBase) ? false : this.equalsValue((ValueBase)var1);
      }

      @Override
      public int hashCode() {
         switch (this.getType()) {
            case BYTE:
            case SHORT:
            case INTEGER:
               return this.asInt();
            case LONG:
               return Long.hashCode(this.asLong());
            case FLOAT:
               return Float.hashCode(this.asFloat());
            case DOUBLE:
               return Double.hashCode(this.asDouble());
            case STRING:
               return this.asString().hashCode();
            case BOOLEAN:
               return Boolean.hashCode(this.asBoolean());
            case COLLECTION:
               return this.asList().hashCode();
            case ARRAY_BYTE:
               return Arrays.hashCode(this.asByteArray());
            case ARRAY_INTEGER:
               return Arrays.hashCode(this.asIntArray());
            case ARRAY_LONG:
               return Arrays.hashCode(this.asLongArray());
            default:
               throw new IllegalArgumentException("Missing implementation for " + this.getType());
         }
      }
   }

   final class EmptyEntriesIterable implements Iterable<Entry<String, ValueBase>> {
      private static final ValueBase.EmptyEntriesIterable INSTANCE = new ValueBase.EmptyEntriesIterable();

      @Override
      public Iterator<Entry<String, ValueBase>> iterator() {
         return Iterators.forArray(new Entry[0]);
      }
   }
}
