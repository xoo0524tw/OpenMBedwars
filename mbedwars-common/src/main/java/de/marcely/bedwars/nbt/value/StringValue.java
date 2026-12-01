package de.marcely.bedwars.nbt.value;

import lombok.Generated;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.nbt.ValueType;

public final class StringValue extends ValueBase.AbstractValue {
   private final String value;

   public ValueType getType() {
      return ValueType.STRING;
   }

   public String asString() {
      return this.value;
   }

   @Override
   public String toString() {
      return "\"" + this.value + "\"";
   }

   @Override
   public int hashCode() {
      return this.value.hashCode();
   }

   @Generated
   public StringValue(String var1) {
      this.value = var1;
   }
}
