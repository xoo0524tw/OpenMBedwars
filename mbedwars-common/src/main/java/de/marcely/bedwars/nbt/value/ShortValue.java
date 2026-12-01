package de.marcely.bedwars.nbt.value;

import lombok.Generated;
import de.marcely.bedwars.nbt.ValueType;

public final class ShortValue extends NumberValue<Short> {
   private final short value;

   public ValueType getType() {
      return ValueType.SHORT;
   }

   @Override
   public Number getNumber() {
      return this.value;
   }

   @Override
   public short asShort() {
      return this.value;
   }

   @Override
   public int hashCode() {
      return this.value;
   }

   @Generated
   public ShortValue(short var1) {
      this.value = var1;
   }

   @Generated
   @Override
   public String toString() {
      return "ShortValue(value=" + this.value + ")";
   }
}
