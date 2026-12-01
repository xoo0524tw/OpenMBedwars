package de.marcely.bedwars.api.arena.picker.condition;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionInput;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionVariable;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionVariableValue;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.tools.Validate;
import lombok.Generated;

public final class ArenaConditionComparative extends ArenaCondition {
   private final ArenaConditionInput leftInput;
   private final ArenaConditionComparisonOperator comparisonOperator;
   private final ArenaConditionInput rightInput;

   public ArenaConditionComparative(ArenaConditionVariable<?> var1, ArenaConditionComparisonOperator var2, ArenaConditionVariableValue<?> var3) {
      Validate.notNull(var1, "variable");
      Validate.notNull(var2, "comparisonOperator");
      Validate.notNull(var3, "validatingValue");
      Validate.isTrue(var1.getValueClass() == var3.getClass(), "validatingValue is not equal to the expected class of variable");
      this.leftInput = ArenaConditionInput.of(var1);
      this.comparisonOperator = var2;
      this.rightInput = ArenaConditionInput.of(var3);
   }

   public ArenaConditionComparative(ArenaConditionInput var1, ArenaConditionComparisonOperator var2, ArenaConditionInput var3) {
      Validate.notNull(var1, "leftInput");
      Validate.notNull(var2, "comparisonOperator");
      Validate.notNull(var3, "rightInput");
      this.leftInput = var1;
      this.comparisonOperator = var2;
      this.rightInput = var3;
   }

   public ArenaConditionInput getLeftInput() {
      return this.leftInput;
   }

   public ArenaConditionInput getRightInput() {
      return this.rightInput;
   }

   public ArenaConditionComparisonOperator getComparisonOperator() {
      return this.comparisonOperator;
   }

   public boolean isSimilar(ArenaConditionComparative var1) {
      Validate.notNull(var1, "comparative");
      ArenaConditionComparisonOperator var2 = this.comparisonOperator.getInverseRelation();
      boolean var3 = this.comparisonOperator.hasInverseRelation() && var1.getComparisonOperator() == var2;
      boolean var4;
      boolean var5;
      if (var3) {
         var4 = false;
         var5 = true;
      } else {
         if (this.comparisonOperator != var1.getComparisonOperator()) {
            return false;
         }

         var4 = true;
         var5 = this.comparisonOperator.isCommutative();
      }

      return var4 && var1.leftInput.equals(this.leftInput) && var1.rightInput.equals(this.rightInput)
         ? true
         : var5 && var1.leftInput.equals(this.rightInput) && var1.rightInput.equals(this.leftInput);
   }

   @Override
   public boolean check(Arena var1) {
      Validate.notNull(var1, "arena");
      ArenaConditionVariableValue var2 = this.leftInput.getValue(var1);
      ArenaConditionVariableValue var3 = this.rightInput.getValue(var1);
      return var2.getType() != var3.getType() ? false : var2.check(this.comparisonOperator, var3);
   }

   @Override
   public boolean check(RemoteArena var1) {
      Validate.notNull(var1, "arena");
      ArenaConditionVariableValue var2 = this.leftInput.getValue(var1);
      ArenaConditionVariableValue var3 = this.rightInput.getValue(var1);
      return var2.getType() != var3.getType() ? false : var2.check(this.comparisonOperator, var3);
   }

   @Override
   public String toString() {
      StringBuilder var1 = new StringBuilder();
      var1.append("(left=");
      var1.append(this.leftInput);
      var1.append(", operator=");
      var1.append(this.comparisonOperator.name());
      var1.append(", right=");
      var1.append(this.rightInput);
      var1.append(")");
      return var1.toString();
   }

   @Generated
   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      }

      if (!(var1 instanceof ArenaConditionComparative)) {
         return false;
      }

      ArenaConditionComparative var2 = (ArenaConditionComparative)var1;
      if (!var2.canEqual(this)) {
         return false;
      }

      ArenaConditionInput var3 = this.getLeftInput();
      ArenaConditionInput var4 = var2.getLeftInput();
      if (var3 == null ? var4 == null : var3.equals(var4)) {
         ArenaConditionComparisonOperator var5 = this.getComparisonOperator();
         ArenaConditionComparisonOperator var6 = var2.getComparisonOperator();
         if (var5 == null ? var6 == null : var5.equals(var6)) {
            ArenaConditionInput var7 = this.getRightInput();
            ArenaConditionInput var8 = var2.getRightInput();
            return var7 == null ? var8 == null : var7.equals(var8);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Generated
   protected boolean canEqual(Object var1) {
      return var1 instanceof ArenaConditionComparative;
   }

   @Generated
   @Override
   public int hashCode() {
      byte var1 = 59;
      int var2 = 1;
      ArenaConditionInput var3 = this.getLeftInput();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      ArenaConditionComparisonOperator var4 = this.getComparisonOperator();
      var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
      ArenaConditionInput var5 = this.getRightInput();
      return var2 * 59 + (var5 == null ? 43 : var5.hashCode());
   }
}
