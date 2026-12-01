package de.marcely.bedwars.nbt;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

public enum ValueType {
   BYTE,
   SHORT,
   INTEGER,
   LONG,
   FLOAT,
   DOUBLE,
   STRING,
   BOOLEAN,
   COLLECTION,
   ARRAY_BYTE,
   ARRAY_INTEGER,
   COMPOUND,
   ARRAY_LONG,
   ARRAY_SHORT;

   private static final ValueType[] VALUES = values();
   private static final ValueType[] NBT_ID_MAP = new ValueType[]{null, BYTE, SHORT, INTEGER, LONG, FLOAT, DOUBLE, ARRAY_BYTE, STRING, COLLECTION, COMPOUND, ARRAY_INTEGER, ARRAY_LONG};

   public int getId() {
      return this.ordinal();
   }

   @Nullable
   public static ValueType fromId(int var0) {
      return var0 >= 0 && var0 < VALUES.length ? VALUES[var0] : null;
   }

   @Nullable
   public static ValueType fromNbtId(int var0) {
      return var0 >= 0 && var0 < NBT_ID_MAP.length ? NBT_ID_MAP[var0] : null;
   }
}
