package de.marcely.bedwars.nbt;

import lombok.Generated;

public final class BooleanValue extends ValueBase.AbstractValue {
   private final boolean value;

   public ValueType getType() {
      return ValueType.BOOLEAN;
   }

   public boolean asBoolean() {
      return this.value;
   }

   @Generated
   public BooleanValue(boolean var1) {
      this.value = var1;
   }

   @Generated
   @Override
   public String toString() {
      return "BooleanValue(value=" + this.value + ")";
   }
}
