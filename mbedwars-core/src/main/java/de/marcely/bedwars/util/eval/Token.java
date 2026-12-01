package de.marcely.bedwars.util.eval;

public class Token {
   public static final Token FUNCTION_ARG_SEPARATOR_TOKEN = new Token(Token.Kind.FUNCTION_SEPARATOR, null);
   private Token.Kind kind;
   private Object content;

   public static Token fromLiteral(String var0) {
      return new Token(Token.Kind.LITERAL, var0);
   }

   public static Token fromOperator(Operator var0) {
      return new Token(Token.Kind.OPERATOR, var0);
   }

   public static Token fromFunction(Function var0) {
      return new Token(Token.Kind.FUNCTION, var0);
   }

   public static Token fromOpenBracket(BracketPair var0) {
      return new Token(Token.Kind.OPEN_BRACKET, var0);
   }

   public static Token fromCloseBracket(BracketPair var0) {
      return new Token(Token.Kind.CLOSE_BRACKET, var0);
   }

   private Token(Token.Kind var1, Object var2) {
      if ((!var1.equals(Token.Kind.OPERATOR) || var2 instanceof Operator)
         && (!var1.equals(Token.Kind.FUNCTION) || var2 instanceof Function)
         && (!var1.equals(Token.Kind.LITERAL) || var2 instanceof String)) {
         this.kind = var1;
         this.content = var2;
      } else {
         throw new IllegalArgumentException();
      }
   }

   public BracketPair getBrackets() {
      return (BracketPair)this.content;
   }

   public Operator getOperator() {
      return (Operator)this.content;
   }

   public Function getFunction() {
      return (Function)this.content;
   }

   public Token.Kind getKind() {
      return this.kind;
   }

   public boolean isOperator() {
      return this.kind.equals(Token.Kind.OPERATOR);
   }

   public boolean isFunction() {
      return this.kind.equals(Token.Kind.FUNCTION);
   }

   public boolean isOpenBracket() {
      return this.kind.equals(Token.Kind.OPEN_BRACKET);
   }

   public boolean isCloseBracket() {
      return this.kind.equals(Token.Kind.CLOSE_BRACKET);
   }

   public boolean isFunctionArgumentSeparator() {
      return this.kind.equals(Token.Kind.FUNCTION_SEPARATOR);
   }

   public boolean isLiteral() {
      return this.kind.equals(Token.Kind.LITERAL);
   }

   public de.marcely.bedwars.util.eval.Operator.Associativity getAssociativity() {
      return this.getOperator().getAssociativity();
   }

   public int getPrecedence() {
      return this.getOperator().getPrecedence();
   }

   public String getLiteral() {
      if (!this.kind.equals(Token.Kind.LITERAL)) {
         throw new IllegalArgumentException();
      } else {
         return (String)this.content;
      }
   }

   @Override
   public String toString() {
      return "Token [kind=" + this.kind + ", content=" + this.content + "]";
   }

   public enum Kind {
      OPEN_BRACKET,
      CLOSE_BRACKET,
      FUNCTION_SEPARATOR,
      FUNCTION,
      OPERATOR,
      LITERAL;
   }
}
