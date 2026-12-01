package de.marcely.bedwars.nbt.value;

import lombok.Generated;
import de.marcely.bedwars.nbt.ValueType;

public final class DoubleValue extends NumberValue<Double> {
   private final double value;

   public ValueType getType() {
      return ValueType.DOUBLE;
   }

   @Override
   public Number getNumber() {
      return this.value;
   }

   @Override
   public double asDouble() {
      return this.value;
   }

   @Generated
   public DoubleValue(double var1) {
      this.value = var1;
   }

   @Generated
   @Override
   public String toString() {
      return "DoubleValue(value=" + this.value + ")";
   }
}
