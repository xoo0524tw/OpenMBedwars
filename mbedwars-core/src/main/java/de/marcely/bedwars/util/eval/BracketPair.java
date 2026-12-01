package de.marcely.bedwars.util.eval;

public class BracketPair {
   public static final BracketPair h = new BracketPair('(', ')');
   public static final BracketPair BRACKETS = new BracketPair('[', ']');
   public static final BracketPair BRACES = new BracketPair('{', '}');
   public static final BracketPair ANGLES = new BracketPair('<', '>');
   private String open;
   private String close;

   public BracketPair(char var1, char var2) {
      this.open = new String(new char[]{var1});
      this.close = new String(new char[]{var2});
   }

   public String getOpen() {
      return this.open;
   }

   public String getClose() {
      return this.close;
   }

   @Override
   public String toString() {
      return this.open + this.close;
   }
}
