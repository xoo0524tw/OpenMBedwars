package de.marcely.bedwars.nbt;

public final class ShortArrayValue extends ValueBase.AbstractValue {
   private final short[] value;

   public ShortArrayValue(short... var1) {
      this.value = var1;
   }

   public ValueType getType() {
      return ValueType.ARRAY_SHORT;
   }

   public short[] asShortArray() {
      return this.value;
   }
}
