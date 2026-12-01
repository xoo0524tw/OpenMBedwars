package de.marcely.bedwars.nbt.value;

import lombok.Generated;
import de.marcely.bedwars.nbt.ValueType;

public final class ByteValue extends NumberValue<Byte> {
   private final byte value;

   public ValueType getType() {
      return ValueType.BYTE;
   }

   @Override
   public Number getNumber() {
      return this.value;
   }

   @Override
   public byte asByte() {
      return this.value;
   }

   @Override
   public int hashCode() {
      return this.value;
   }

   @Generated
   public ByteValue(byte var1) {
      this.value = var1;
   }

   @Generated
   @Override
   public String toString() {
      return "ByteValue(value=" + this.value + ")";
   }
}
