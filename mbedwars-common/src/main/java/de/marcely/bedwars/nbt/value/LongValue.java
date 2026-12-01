package de.marcely.bedwars.nbt.value;

import lombok.Generated;
import de.marcely.bedwars.nbt.ValueType;

public final class LongValue extends NumberValue<Long> {
   private final long value;

   public ValueType getType() {
      return ValueType.LONG;
   }

   @Override
   public Number getNumber() {
      return this.value;
   }

   @Override
   public long asLong() {
      return this.value;
   }

   @Generated
   public LongValue(long var1) {
      this.value = var1;
   }

   @Generated
   @Override
   public String toString() {
      return "LongValue(value=" + this.value + ")";
   }
}
