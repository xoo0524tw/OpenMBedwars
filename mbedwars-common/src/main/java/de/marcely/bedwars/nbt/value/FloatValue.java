package de.marcely.bedwars.nbt.value;

import lombok.Generated;
import de.marcely.bedwars.nbt.ValueType;

public final class FloatValue extends NumberValue<Float> {
   private final float value;

   public ValueType getType() {
      return ValueType.FLOAT;
   }

   @Override
   public Number getNumber() {
      return this.value;
   }

   @Override
   public float asFloat() {
      return this.value;
   }

   @Generated
   public FloatValue(float var1) {
      this.value = var1;
   }

   @Generated
   @Override
   public String toString() {
      return "FloatValue(value=" + this.value + ")";
   }
}
