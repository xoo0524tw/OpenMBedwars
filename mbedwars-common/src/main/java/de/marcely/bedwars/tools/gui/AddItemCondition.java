package de.marcely.bedwars.tools.gui;

import lombok.Generated;

public final class AddItemCondition {
   private static final byte TYPE_WITHIN_X = 0;
   private static final byte TYPE_WITHIN_Y = 1;
   private static final byte TYPE_WITHIN = 2;
   private final byte type;
   private final int[] parameters;

   private AddItemCondition(byte var1, int[] var2) {
      this.type = var1;
      this.parameters = var2;
   }

   public static AddItemCondition withinX(int var0, int var1) {
      int[] var2 = new int[]{var0, var1, 0, 5};
      return new AddItemCondition((byte)0, var2);
   }

   public static AddItemCondition withinY(int var0, int var1) {
      int[] var2 = new int[]{0, 8, var0, var1};
      return new AddItemCondition((byte)1, var2);
   }

   public static AddItemCondition within(int var0, int var1, int var2, int var3) {
      int[] var4 = new int[]{var0, var1, var2, var3};
      return new AddItemCondition((byte)2, var4);
   }

   @Generated
   public byte getType() {
      return this.type;
   }

   @Generated
   public int[] getParameters() {
      return this.parameters;
   }
}
