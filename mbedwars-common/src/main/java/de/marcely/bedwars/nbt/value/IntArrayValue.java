package de.marcely.bedwars.nbt.value;

import de.marcely.bedwars.util.CryptoUtil;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.nbt.ValueType;

public final class IntArrayValue extends ValueBase.AbstractValue {
   private final int[] value;

   public IntArrayValue(int... var1) {
      this.value = var1;
   }

   public IntArrayValue(long... var1) {
      this(CryptoUtil.longsToInts(var1));
   }

   public ValueType getType() {
      return ValueType.ARRAY_INTEGER;
   }

   public int[] asIntArray() {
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
