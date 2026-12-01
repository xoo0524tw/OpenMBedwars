package de.marcely.bedwars.api.arena.picker.condition;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

public enum ArenaConditionComparisonOperator {
   EQUAL("="),
   SIMILAR("~"),
   NOT_EQUAL("!="),
   GREATER_THAN(">"),
   LESS_THAN("<"),
   GREATER_THAN_OR_EQUAL(">="),
   LESS_THAN_OR_EQUAL("<=");

   public static final ArenaConditionComparisonOperator[] VALUES = values();
   private final String usage;

   ArenaConditionComparisonOperator(String var3) {
      this.usage = var3;
   }

   public String getUsage() {
      return this.usage;
   }

   public boolean hasInverseRelation() {
      return this != this.getInverseRelation();
   }

   public ArenaConditionComparisonOperator getInverseRelation() {
      switch (this) {
         case GREATER_THAN:
            return LESS_THAN;
         case LESS_THAN:
            return GREATER_THAN;
         case GREATER_THAN_OR_EQUAL:
            return LESS_THAN_OR_EQUAL;
         case LESS_THAN_OR_EQUAL:
            return GREATER_THAN_OR_EQUAL;
         default:
            return this;
      }
   }

   public boolean isCommutative() {
      switch (this) {
         case EQUAL:
         case SIMILAR:
         case NOT_EQUAL:
            return true;
         default:
            return false;
      }
   }

   @Nullable
   public static ArenaConditionComparisonOperator getByUsage(String var0) {
      for (ArenaConditionComparisonOperator var4 : VALUES) {
         if (var4.usage.equals(var0)) {
            return var4;
         }
      }

      return null;
   }
}
