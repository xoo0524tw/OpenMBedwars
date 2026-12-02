package de.marcely.bedwars.tools.gui;

public enum CenterFormat {
   CENTRALIZED,
   CENTRALIZED_EVEN,
   ALIGNED;

   public int calculate(int var1, int var2, int var3, int var4) {
      switch (this) {
         case CENTRALIZED:
            return getSlotCenterCentralized(var1, var2, var3, var4);
         case CENTRALIZED_EVEN:
            return getSlotCenterCentralizedEven(var1, var2, var3, var4);
         case ALIGNED:
            return getSlotCenterAligned(var1, var2, var3, var4);
         default:
            return var1;
      }
   }

   private static int getSlotCenterCentralized(int var0, int var1, int var2, int var3) {
      return (int)((var3 - var2) / 2.0 - var1 / 2 + var0) + var2;
   }

   private static int getSlotCenterCentralizedEven(int var0, int var1, int var2, int var3) {
      int var4 = getSlotCenterCentralized(var0, var1, var2, var3);
      if (var1 == 9) {
         return var4;
      } else if (var1 % 2 == 1) {
         return var4;
      } else {
         return var0 < var1 / 2 ? var4 : var4 + 1;
      }
   }

   private static int getSlotCenterAligned(int var0, int var1, int var2, int var3) {
      if (var2 == 0 && var3 == 9) {
         return getSlotCenterAligned9(var0, var1);
      } else {
         return var3 - var2 == 3 ? getSlotCenterAligned3(var0, var1) + var2 : (int)((double)var0 / var1 * (var3 - var2) + 0.5) + var2;
      }
   }

   private static int getSlotCenterAligned3(int var0, int var1) {
      switch (var1) {
         case 1:
            return 1;
         case 2:
            switch (var0) {
               case 0:
                  return 0;
               case 1:
                  return 2;
            }
         default:
            return var0;
      }
   }

   private static int getSlotCenterAligned9(int var0, int var1) {
      switch (var1) {
         case 1:
            return 4;
         case 2:
            switch (var0) {
               case 0:
                  return 3;
               case 1:
                  return 5;
            }
         case 3:
            switch (var0) {
               case 0:
                  return 1;
               case 1:
                  return 4;
               case 2:
                  return 7;
            }
         case 4:
            switch (var0) {
               case 0:
                  return 0;
               case 1:
                  return 3;
               case 2:
                  return 5;
               case 3:
                  return 8;
            }
         case 5:
            switch (var0) {
               case 0:
                  return 0;
               case 1:
                  return 2;
               case 2:
                  return 4;
               case 3:
                  return 6;
               case 4:
                  return 8;
            }
         case 6:
            switch (var0) {
               case 0:
                  return 0;
               case 1:
                  return 1;
               case 2:
                  return 3;
               case 3:
                  return 5;
               case 4:
                  return 7;
               case 5:
                  return 8;
            }
         case 7:
            switch (var0) {
               case 0:
                  return 0;
               case 1:
                  return 2;
               case 2:
                  return 3;
               case 3:
                  return 4;
               case 4:
                  return 5;
               case 5:
                  return 6;
               case 6:
                  return 8;
            }
         case 8:
         case 9:
            return var0;
         default:
            return -1;
      }
   }
}
