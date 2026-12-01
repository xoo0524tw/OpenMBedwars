package de.marcely.bedwars.util.eval;

public class Function {
   private String name;
   private int minArgumentCount;
   private int maxArgumentCount;

   public Function(String var1, int var2) {
      this(var1, var2, var2);
   }

   public Function(String var1, int var2, int var3) {
      if (var2 < 0 || var2 > var3) {
         throw new IllegalArgumentException("Invalid argument count");
      }

      if (var1 != null && var1.length() != 0) {
         this.name = var1;
         this.minArgumentCount = var2;
         this.maxArgumentCount = var3;
      } else {
         throw new IllegalArgumentException("Invalid function name");
      }
   }

   public String getName() {
      return this.name;
   }

   public int getMinimumArgumentCount() {
      return this.minArgumentCount;
   }

   public int getMaximumArgumentCount() {
      return this.maxArgumentCount;
   }
}
