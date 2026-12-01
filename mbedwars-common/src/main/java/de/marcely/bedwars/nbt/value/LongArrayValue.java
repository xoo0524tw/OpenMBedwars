package de.marcely.bedwars.nbt.value;

import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.nbt.ValueType;

public final class LongArrayValue extends ValueBase.AbstractValue {
   private final long[] value;

   public LongArrayValue(long... var1) {
      this.value = var1;
   }

   public ValueType getType() {
      return ValueType.ARRAY_LONG;
   }

   public long[] asLongArray() {
      return this.value;
   }

   @Override
   public String toString() {
      String var1 = "";

      for (int var2 = 0; var2 < this.value.length; var2++) {
         var1 = var1 + "" + this.value[var2];
         if (var2 + 1 < this.value.length) {
            var1 = var1 + ", ";
         }
      }

      return "[" + var1 + "]";
   }
}
