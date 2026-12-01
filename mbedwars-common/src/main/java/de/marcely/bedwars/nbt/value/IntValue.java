package de.marcely.bedwars.nbt.value;

import lombok.Generated;
import de.marcely.bedwars.nbt.ValueType;

public final class IntValue extends NumberValue<Integer> {
   private final int value;

   public ValueType getType() {
      return ValueType.INTEGER;
   }

   @Override
   public Number getNumber() {
      return this.value;
   }

   @Override
   public int asInt() {
      return this.value;
   }

   @Override
   public int hashCode() {
      return this.value;
   }

   @Generated
   public IntValue(int var1) {
      this.value = var1;
   }

   @Generated
   @Override
   public String toString() {
      return "IntValue(value=" + this.value + ")";
   }
}
