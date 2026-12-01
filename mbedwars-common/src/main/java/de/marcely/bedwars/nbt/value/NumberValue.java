package de.marcely.bedwars.nbt.value;

import de.marcely.bedwars.nbt.ValueBase;

public abstract class NumberValue<T extends Number> extends ValueBase.AbstractValue {
   public abstract Number getNumber();

   public byte asByte() {
      return this.getNumber().byteValue();
   }

   public short asShort() {
      return this.getNumber().shortValue();
   }

   public int asInt() {
      return this.getNumber().intValue();
   }

   public long asLong() {
      return this.getNumber().longValue();
   }

   public float asFloat() {
      return this.getNumber().floatValue();
   }

   public double asDouble() {
      return this.getNumber().doubleValue();
   }
}
