package de.marcely.bedwars.api.exception;

import java.io.IOException;

public class ArenaConditionParseException extends IOException {
   private final int position;

   public ArenaConditionParseException(String var1) {
      this(var1, -1);
   }

   public ArenaConditionParseException(String var1, int var2) {
      super(var1);
      this.position = var2;
   }

   public int getPosition() {
      return this.position;
   }
}
