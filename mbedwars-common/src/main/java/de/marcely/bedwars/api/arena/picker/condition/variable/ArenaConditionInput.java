package de.marcely.bedwars.api.arena.picker.condition.variable;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.tools.Validate;
import lombok.Generated;

public final class ArenaConditionInput {
   private ArenaConditionVariable<?> variable;
   private ArenaConditionVariableValue<?> value;

   public ArenaConditionVariableValue<?> getValue(Arena var1) {
      return this.variable != null ? this.variable.getValue(var1) : this.value;
   }

   public ArenaConditionVariableValue<?> getValue(RemoteArena var1) {
      return this.variable != null ? this.variable.getValue(var1) : this.value;
   }

   public static ArenaConditionInput of(ArenaConditionVariable<?> var0) {
      Validate.notNull(var0, "variable");
      return new ArenaConditionInput(var0, null);
   }

   public static ArenaConditionInput of(ArenaConditionVariableValue<?> var0) {
      Validate.notNull(var0, "value");
      return new ArenaConditionInput(null, var0);
   }

   @Override
   public String toString() {
      return this.variable != null ? this.variable.getName() : this.value.toString();
   }

   @Generated
   private ArenaConditionInput(ArenaConditionVariable<?> var1, ArenaConditionVariableValue<?> var2) {
      this.variable = var1;
      this.value = var2;
   }

   @Generated
   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof ArenaConditionInput)) {
         return false;
      } else {
         ArenaConditionInput var2 = (ArenaConditionInput)var1;
         ArenaConditionVariable var3 = this.variable;
         ArenaConditionVariable var4 = var2.variable;
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            ArenaConditionVariableValue var5 = this.value;
            ArenaConditionVariableValue var6 = var2.value;
            return var5 == null ? var6 == null : var5.equals(var6);
         } else {
            return false;
         }
      }
   }

   @Generated
   @Override
   public int hashCode() {
      byte var1 = 59;
      int var2 = 1;
      ArenaConditionVariable var3 = this.variable;
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      ArenaConditionVariableValue var4 = this.value;
      return var2 * 59 + (var4 == null ? 43 : var4.hashCode());
   }
}
