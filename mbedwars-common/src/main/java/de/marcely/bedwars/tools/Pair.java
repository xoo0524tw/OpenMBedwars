package de.marcely.bedwars.tools;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import lombok.Generated;

public class Pair<K, V> {
   private final K key;
   private final V value;

   public Pair(@Nullable K var1, @Nullable V var2) {
      this.key = (K)var1;
      this.value = (V)var2;
   }

   @Nullable
   public K getKey() {
      return this.key;
   }

   @Nullable
   public V getValue() {
      return this.value;
   }

   @Generated
   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof Pair)) {
         return false;
      } else {
         Pair var2 = (Pair)var1;
         if (!var2.canEqual(this)) {
            return false;
         } else {
            Object var3 = this.getKey();
            Object var4 = var2.getKey();
            if (var3 == null ? var4 == null : var3.equals(var4)) {
               Object var5 = this.getValue();
               Object var6 = var2.getValue();
               return var5 == null ? var6 == null : var5.equals(var6);
            } else {
               return false;
            }
         }
      }
   }

   @Generated
   protected boolean canEqual(Object var1) {
      return var1 instanceof Pair;
   }

   @Generated
   @Override
   public int hashCode() {
      byte var1 = 59;
      int var2 = 1;
      Object var3 = this.getKey();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.getValue();
      return var2 * 59 + (var4 == null ? 43 : var4.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "Pair(key=" + this.getKey() + ", value=" + this.getValue() + ")";
   }
}
