package de.marcely.bedwars.api.arena.picker.condition.variable;

import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionComparisonOperator;
import lombok.Generated;

public abstract class ArenaConditionVariableValue<T> {
   public static final byte TYPE_NUMBER = 0;
   public static final byte TYPE_STRING = 1;
   protected final T entry;

   public ArenaConditionVariableValue(T var1) {
      this.entry = (T)var1;
   }

   public T getEntry() {
      return this.entry;
   }

   public abstract byte getType();

   public abstract boolean equal(T var1);

   public abstract boolean similar(T var1);

   public abstract boolean notEqual(T var1);

   public abstract boolean greaterThan(T var1);

   public abstract boolean lessThan(T var1);

   public abstract boolean greaterThanOrEqual(T var1);

   public abstract boolean lessThanOrEqual(T var1);

   public boolean check(ArenaConditionComparisonOperator var1, ArenaConditionVariableValue<?> var2) {
      switch (var1) {
         case EQUAL:
            return this.equal((T)var2.entry);
         case SIMILAR:
            return this.similar((T)var2.entry);
         case NOT_EQUAL:
            return this.notEqual((T)var2.entry);
         case GREATER_THAN:
            return this.greaterThan((T)var2.entry);
         case LESS_THAN:
            return this.lessThan((T)var2.entry);
         case GREATER_THAN_OR_EQUAL:
            return this.greaterThanOrEqual((T)var2.entry);
         case LESS_THAN_OR_EQUAL:
            return this.lessThanOrEqual((T)var2.entry);
         default:
            throw new IllegalStateException("Operator " + var1 + " not supported");
      }
   }

   @Generated
   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      }

      if (!(var1 instanceof ArenaConditionVariableValue)) {
         return false;
      }

      ArenaConditionVariableValue var2 = (ArenaConditionVariableValue)var1;
      if (!var2.canEqual(this)) {
         return false;
      }

      Object var3 = this.getEntry();
      Object var4 = var2.getEntry();
      return var3 == null ? var4 == null : var3.equals(var4);
   }

   @Generated
   protected boolean canEqual(Object var1) {
      return var1 instanceof ArenaConditionVariableValue;
   }

   @Generated
   @Override
   public int hashCode() {
      byte var1 = 59;
      byte var2 = 1;
      Object var3 = this.getEntry();
      return var2 * 59 + (var3 == null ? 43 : var3.hashCode());
   }
}
