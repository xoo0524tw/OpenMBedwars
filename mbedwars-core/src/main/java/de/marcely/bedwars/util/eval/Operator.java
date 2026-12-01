package de.marcely.bedwars.util.eval;

public class Operator {
   private final String symbol;
   private final int precedence;
   private final int operandCount;
   private final Operator.Associativity associativity;

   public Operator(String var1, int var2, Operator.Associativity var3, int var4) {
      if (var1 != null && var3 != null) {
         if (!var1.trim().equals(var1)) {
            throw new IllegalArgumentException("Operator can't start or end by a blank char");
         }

         if (var1.isEmpty()) {
            throw new IllegalArgumentException("Operator symbol can't be empty");
         }

         if (var2 < 1 || var2 > 2) {
            throw new IllegalArgumentException("Only unary and binary operators are supported");
         }

         if (Operator.Associativity.NONE.equals(var3)) {
            throw new IllegalArgumentException("None associativity operators are not supported");
         }

         this.symbol = var1;
         this.operandCount = var2;
         this.associativity = var3;
         this.precedence = var4;
      } else {
         throw new IllegalArgumentException("Operator symbol and associativity can't be null");
      }
   }

   public String getSymbol() {
      return this.symbol;
   }

   public int getOperandCount() {
      return this.operandCount;
   }

   public Operator.Associativity getAssociativity() {
      return this.associativity;
   }

   public int getPrecedence() {
      return this.precedence;
   }

   @Override
   public int hashCode() {
      byte var1 = 31;
      int var2 = 1;
      var2 = 31 * var2 + this.operandCount;
      var2 = 31 * var2 + this.associativity.hashCode();
      var2 = 31 * var2 + this.symbol.hashCode();
      return 31 * var2 + this.precedence;
   }

   @Override
   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      }

      if (!(var1 instanceof Operator)) {
         return false;
      }

      Operator var2 = (Operator)var1;
      return this.associativity == var2.associativity && this.operandCount == var2.operandCount && this.symbol.equals(var2.symbol) && this.precedence == var2.precedence;
   }

   public enum Associativity {
      LEFT,
      RIGHT,
      NONE;
   }
}
