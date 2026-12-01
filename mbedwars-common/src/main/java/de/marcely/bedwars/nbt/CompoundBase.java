package de.marcely.bedwars.nbt;

import com.google.common.collect.Iterators;
import de.marcely.bedwars.tools.Helper;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import de.marcely.bedwars.nbt.value.CollectionValue;

public interface CompoundBase extends ValueBase, Iterable<Entry<String, ValueBase>> {
   boolean isEmpty();

   int size();

   @Nullable
   ValueBase get(String var1);

   @Nullable
   ValueBase get(String var1, ValueType var2);

   void put(String var1, ValueBase var2);

   void remove(String var1);

   @Nullable
   ValueBase removeAndGet(String var1);

   void removePath(String var1);

   void removePath(String[] var1, int var2);

   void removeAll(CompoundBase var1);

   Stream<Entry<String, ValueBase>> stream();

   abstract class AbstractCompound extends ValueBase.AbstractValue implements CompoundBase {
      public ValueType getType() {
         return ValueType.COMPOUND;
      }

      @Nullable
      @Override
      public ValueBase get(String var1, ValueType var2) {
         ValueBase var3 = this.get(var1);
         return var3 != null && var3.getType() == var2 ? var3 : null;
      }

      @Override
      public void remove(String var1) {
         this.removeAndGet(var1);
      }

      @Override
      public void removePath(String var1) {
         this.removePath(Helper.get().split(var1, '.'), 0);
      }

      @Override
      public void removePath(String[] var1, int var2) {
         if (var1.length - var2 == 1) {
            this.remove(var1[var2]);
         } else {
            String var3 = var1[var2];
            CompoundBase var4 = (CompoundBase)this.get(var1[var2], ValueType.COMPOUND);
            if (var4 != null) {
               var4.removePath(var1, var2 + 1);
               if (var4.isEmpty()) {
                  this.remove(var3);
               }
            }
         }
      }

      public Iterable<Entry<String, ValueBase>> asEntries() {
         return this;
      }

      @Override
      public void removeAll(CompoundBase var1) {
         for (Entry var3 : var1.asEntries()) {
            String var4 = (String)var3.getKey();
            ValueBase var5 = (ValueBase)var3.getValue();
            switch (var5.getType()) {
               case COMPOUND:
                  CompoundBase var8 = (CompoundBase)this.get(var4, ValueType.COMPOUND);
                  if (var8 != null) {
                     var8.removeAll((CompoundBase)var5);
                     if (var8.isEmpty()) {
                        this.remove(var4);
                     }
                  }
                  break;
               case COLLECTION:
                  ValueBase var6 = this.get(var4, ValueType.COLLECTION);
                  if (var6 != null) {
                     List var7 = var6.asList();
                     var7.removeAll(var5.asList());
                     if (var7.isEmpty()) {
                        this.remove(var4);
                     } else {
                        this.put(var4, new CollectionValue(var7));
                     }
                  }
                  break;
               default:
                  this.remove(var4);
            }
         }
      }

      @Override
      public Stream<Entry<String, ValueBase>> stream() {
         return StreamSupport.stream(this.spliterator(), false);
      }

      @Override
      public boolean equalsValue(ValueBase var1) {
         if (var1.getType() != ValueType.COMPOUND) {
            return false;
         }

         if (var1 == this) {
            return true;
         }

         CompoundBase var2 = (CompoundBase)var1;
         return var2.size() != this.size() ? false : Iterators.elementsEqual(var1.asEntries().iterator(), this.asEntries().iterator());
      }

      @Override
      public int hashCode() {
         Iterator var1 = this.iterator();
         if (!var1.hasNext()) {
            return 0;
         }

         Entry var2 = (Entry)var1.next();
         return Objects.hash(this.size(), var2.getKey(), var2.getValue());
      }
   }
}
