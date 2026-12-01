package de.marcely.bedwars.libraries.org.slf4j.event;

public enum Level {
   ERROR(40, "ERROR"),
   WARN(30, "WARN"),
   INFO(20, "INFO"),
   DEBUG(10, "DEBUG"),
   TRACE(0, "TRACE");

   private int levelInt;
   private String levelStr;

   Level(int var3, String var4) {
      this.levelInt = var3;
      this.levelStr = var4;
   }

   public int toInt() {
      return this.levelInt;
   }

   public static Level intToLevel(int var0) {
      switch (var0) {
         case 0:
            return TRACE;
         case 10:
            return DEBUG;
         case 20:
            return INFO;
         case 30:
            return WARN;
         case 40:
            return ERROR;
         default:
            throw new IllegalArgumentException("Level integer [" + var0 + "] not recognized.");
      }
   }

   @Override
   public String toString() {
      return this.levelStr;
   }
}
