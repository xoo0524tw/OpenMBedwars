package de.marcely.bedwars.nbt.value;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Generated;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.nbt.ValueType;

public final class CollectionValue extends ValueBase.AbstractValue {
   private final List<ValueBase> values;

   public CollectionValue() {
      this(new ArrayList<>());
   }

   public ValueType getType() {
      return ValueType.COLLECTION;
   }

   public <T2 extends ValueBase> List<T2> asList() {
      return (List<T2>)this.values;
   }

   public List<String> asStringList() {
      return this.values.stream().map(var0 -> var0.asString()).collect(Collectors.toList());
   }

   @Override
   public String toString() {
      return "[" + this.values.stream().<CharSequence>map(ValueBase::toString).collect(Collectors.joining(", ")) + "]";
   }

   public void add(ValueBase var1) {
      this.values.add(var1);
   }

   public static CollectionValue fromStrings(Collection<String> var0) {
      return new CollectionValue(var0.stream().map(var0x -> new StringValue(var0x)).collect(Collectors.toList()));
   }

   @Generated
   public CollectionValue(List<ValueBase> var1) {
      this.values = var1;
   }
}
