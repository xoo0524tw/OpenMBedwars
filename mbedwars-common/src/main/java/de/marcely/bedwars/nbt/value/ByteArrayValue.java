package de.marcely.bedwars.nbt.value;

import lombok.Generated;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.nbt.ValueType;

public final class ByteArrayValue extends ValueBase.AbstractValue {
   private final byte[] value;

   public ValueType getType() {
      return ValueType.ARRAY_BYTE;
   }

   public byte[] asByteArray() {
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

   @Generated
   public ByteArrayValue(byte[] var1) {
      this.value = var1;
   }
}
