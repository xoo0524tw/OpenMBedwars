package de.marcely.bedwars.core;

public final class UnexpectedException extends Exception {
   private static final long serialVersionUID = 1L;

   public UnexpectedException() {
      this("Something unexpected happend.");
   }

   public UnexpectedException(String var1) {
      super(var1);
   }
}
