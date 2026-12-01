package de.marcely.bedwars.nbt;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import lombok.Generated;
import org.jspecify.annotations.NonNull;

public final class CompoundValue extends CompoundBase.AbstractCompound {
   private final Map<String, ValueBase> entries;

   public CompoundValue() {
      this(new LinkedHashMap<>());
   }

   @Override
   public String toString() {
      return "[" + this.entries.entrySet().stream().map(var0 -> var0.getKey() + ": " + var0.getValue()).collect(Collectors.joining(", ")) + "]";
   }

   public boolean isEmpty() {
      return this.entries.isEmpty();
   }

   public int size() {
      return this.entries.size();
   }

   public @NonNull Iterator<Entry<String, ValueBase>> iterator() {
      return this.entries.entrySet().iterator();
   }

   @Nullable
   public ValueBase get(String var1) {
      for (Entry var3 : this.entries.entrySet()) {
         if (((String)var3.getKey()).equals(var1)) {
            return (ValueBase)var3.getValue();
         }
      }

      return null;
   }

   @Nullable
   public <T extends ValueBase> T get(String var1, Class<T> var2) {
      ValueBase var3 = this.get(var1);
      return (T)(var3 != null && var3.getClass() == var2 ? var3 : null);
   }

   @Nullable
   @Override
   public ValueBase get(String var1, ValueType var2) {
      ValueBase var3 = this.get(var1);
      return var3 != null && var3.getType() == var2 ? var3 : null;
   }

   public void clear() {
      this.entries.clear();
   }

   public void put(String var1, ValueBase var2) {
      this.entries.put(var1, var2);
   }

   public ValueBase removeAndGet(String var1) {
      return this.entries.remove(var1);
   }

   @Generated
   public CompoundValue(Map<String, ValueBase> var1) {
      this.entries = var1;
   }
}
