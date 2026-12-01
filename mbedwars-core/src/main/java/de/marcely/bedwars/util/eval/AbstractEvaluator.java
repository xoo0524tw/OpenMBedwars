package de.marcely.bedwars.util.eval;

import de.marcely.bedwars.util.eval.Operator.Associativity;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public abstract class AbstractEvaluator<T> {
   private final Tokenizer tokenizer;
   private final Map<String, Function> functions;
   private final Map<String, List<Operator>> operators;
   private final Map<String, Constant> constants;
   private final String functionArgumentSeparator;
   private final Map<String, BracketPair> functionBrackets;
   private final Map<String, BracketPair> expressionBrackets;

   protected AbstractEvaluator(Parameters var1) {
      ArrayList var2 = new ArrayList();
      this.functions = new HashMap<>();
      this.operators = new HashMap<>();
      this.constants = new HashMap<>();
      this.functionBrackets = new HashMap<>();

      for (BracketPair var4 : var1.getFunctionBrackets()) {
         this.functionBrackets.put(var4.getOpen(), var4);
         this.functionBrackets.put(var4.getClose(), var4);
         var2.add(var4.getOpen());
         var2.add(var4.getClose());
      }

      this.expressionBrackets = new HashMap<>();

      for (BracketPair var9 : var1.getExpressionBrackets()) {
         this.expressionBrackets.put(var9.getOpen(), var9);
         this.expressionBrackets.put(var9.getClose(), var9);
         var2.add(var9.getOpen());
         var2.add(var9.getClose());
      }

      if (this.operators != null) {
         for (Operator var10 : var1.getOperators()) {
            var2.add(var10.getSymbol());
            List var5 = this.operators.get(var10.getSymbol());
            if (var5 == null) {
               var5 = new ArrayList();
               this.operators.put(var10.getSymbol(), var5);
            }

            var5.add(var10);
            if (var5.size() > 1) {
               this.validateHomonymOperators(var5);
            }
         }
      }

      boolean var8 = false;
      if (var1.getFunctions() != null) {
         for (Function var13 : var1.getFunctions()) {
            this.functions.put(var1.getTranslation(var13.getName()), var13);
            if (var13.getMaximumArgumentCount() > 1) {
               var8 = true;
            }
         }
      }

      if (var1.getConstants() != null) {
         for (Constant var14 : var1.getConstants()) {
            this.constants.put(var1.getTranslation(var14.getName()), var14);
         }
      }

      this.functionArgumentSeparator = var1.getFunctionArgumentSeparator();
      if (var8) {
         var2.add(this.functionArgumentSeparator);
      }

      this.tokenizer = new Tokenizer(var2);
   }

   protected void validateHomonymOperators(List<Operator> var1) {
      if (var1.size() > 2) {
         throw new IllegalArgumentException();
      }
   }

   protected Operator guessOperator(Token var1, List<Operator> var2) {
      int var3 = var1 == null || !var1.isCloseBracket() && !var1.isLiteral() ? 1 : 2;

      for (Operator var5 : var2) {
         if (var5.getOperandCount() == var3) {
            return var5;
         }
      }

      return null;
   }

   private void output(Deque<T> var1, Token var2, Object var3) {
      if (var2.isLiteral()) {
         String var4 = var2.getLiteral();
         Constant var5 = this.constants.get(var4);
         T var6 = var5 == null ? null : this.evaluate(var5, var3);
         if (var6 == null && var3 != null && var3 instanceof AbstractVariableSet) {
            var6 = (T)((AbstractVariableSet)var3).get(var4);
         }

         var1.push(var6 != null ? var6 : this.toValue(var4, var3));
      } else {
         if (!var2.isOperator()) {
            throw new IllegalArgumentException();
         }

         Operator var7 = var2.getOperator();
         var1.push(this.evaluate(var7, this.getArguments(var1, var7.getOperandCount()), var3));
      }
   }

   protected T evaluate(Constant var1, Object var2) {
      throw new UnsupportedOperationException("evaluate(Constant) is not implemented for " + var1.getName());
   }

   protected T evaluate(Operator var1, Iterator<T> var2, Object var3) {
      throw new UnsupportedOperationException("evaluate(Operator, Iterator) is not implemented for " + var1.getSymbol());
   }

   protected T evaluate(Function var1, Iterator<T> var2, Object var3) {
      throw new UnsupportedOperationException("evaluate(Function, Iterator) is not implemented for " + var1.getName());
   }

   private void doFunction(Deque<T> var1, Function var2, int var3, Object var4) {
      if (var2.getMinimumArgumentCount() <= var3 && var2.getMaximumArgumentCount() >= var3) {
         var1.push(this.evaluate(var2, this.getArguments(var1, var3), var4));
      } else {
         throw new IllegalArgumentException("Invalid argument count for " + var2.getName());
      }
   }

   private Iterator<T> getArguments(Deque<T> var1, int var2) {
      if (var1.size() < var2) {
         throw new IllegalArgumentException();
      }

      LinkedList var3 = new LinkedList();

      for (int var4 = 0; var4 < var2; var4++) {
         var3.addFirst(var1.pop());
      }

      return var3.iterator();
   }

   protected abstract T toValue(String var1, Object var2);

   public T evaluate(String var1) {
      return this.evaluate(var1, null);
   }

   public T evaluate(String var1, Object var2) {
      ArrayDeque var3 = new ArrayDeque();
      ArrayDeque var4 = new ArrayDeque();
      ArrayDeque var5 = this.functions.isEmpty() ? null : new ArrayDeque();
      Iterator var6 = this.tokenize(var1);
      Token var7 = null;

      while (var6.hasNext()) {
         String var8 = (String)var6.next();
         Token var9 = this.toToken(var7, var8);
         if (var9.isOpenBracket()) {
            var4.push(var9);
            if (var7 != null && var7.isFunction()) {
               if (!this.functionBrackets.containsKey(var9.getBrackets().getOpen())) {
                  throw new IllegalArgumentException("Invalid bracket after function: " + var8);
               }
            } else if (!this.expressionBrackets.containsKey(var9.getBrackets().getOpen())) {
               throw new IllegalArgumentException("Invalid bracket in expression: " + var8);
            }
         } else if (var9.isCloseBracket()) {
            if (var7 == null) {
               throw new IllegalArgumentException("expression can't start with a close bracket");
            }

            if (var7.isFunctionArgumentSeparator()) {
               throw new IllegalArgumentException("argument is missing");
            }

            BracketPair var10 = var9.getBrackets();
            boolean var11 = false;

            while (!var4.isEmpty()) {
               Token var12 = (Token)var4.pop();
               if (var12.isOpenBracket()) {
                  if (!var12.getBrackets().equals(var10)) {
                     throw new IllegalArgumentException("Invalid parenthesis match " + var12.getBrackets().getOpen() + var10.getClose());
                  }

                  var11 = true;
                  break;
               }

               this.output(var3, var12, var2);
            }

            if (!var11) {
               throw new IllegalArgumentException("Parentheses mismatched");
            }

            if (!var4.isEmpty() && ((Token)var4.peek()).isFunction()) {
               int var17 = var3.size() - (Integer)var5.pop();
               this.doFunction(var3, ((Token)var4.pop()).getFunction(), var17, var2);
            }
         } else if (var9.isFunctionArgumentSeparator()) {
            if (var7 == null) {
               throw new IllegalArgumentException("expression can't start with a function argument separator");
            }

            if (var7.isOpenBracket() || var7.isFunctionArgumentSeparator()) {
               throw new IllegalArgumentException("argument is missing");
            }

            boolean var14 = false;

            while (!var4.isEmpty()) {
               if (((Token)var4.peek()).isOpenBracket()) {
                  var14 = true;
                  break;
               }

               this.output(var3, (Token)var4.pop(), var2);
            }

            if (!var14) {
               throw new IllegalArgumentException("Separator or parentheses mismatched");
            }

            Token var16 = (Token)var4.pop();
            Token var18 = (Token)var4.peek();
            var4.push(var16);
            if (!var18.isFunction()) {
               throw new IllegalArgumentException("Argument separator used outside of function scope");
            }
         } else if (var9.isFunction()) {
            var4.push(var9);
            var5.push(var3.size());
         } else if (!var9.isOperator()) {
            if (var7 != null && var7.isLiteral()) {
               throw new IllegalArgumentException("A literal can't follow another literal");
            }

            this.output(var3, var9, var2);
         } else {
            while (!var4.isEmpty()) {
               Token var15 = (Token)var4.peek();
               if (!var15.isOperator() || (!var9.getAssociativity().equals(de.marcely.bedwars.util.eval.Operator.Associativity.LEFT) || var9.getPrecedence() > var15.getPrecedence()) && var9.getPrecedence() >= var15.getPrecedence()) {
                  break;
               }

               this.output(var3, (Token)var4.pop(), var2);
            }

            var4.push(var9);
         }

         var7 = var9;
      }

      while (!var4.isEmpty()) {
         Token var13 = (Token)var4.pop();
         if (var13.isOpenBracket() || var13.isCloseBracket()) {
            throw new IllegalArgumentException("Parentheses mismatched");
         }

         this.output(var3, var13, var2);
      }

      if (var3.size() != 1) {
         throw new IllegalArgumentException();
      } else {
         return (T)var3.pop();
      }
   }

   private Token toToken(Token var1, String var2) {
      if (var2.equals(this.functionArgumentSeparator)) {
         return Token.FUNCTION_ARG_SEPARATOR_TOKEN;
      } else if (this.functions.containsKey(var2)) {
         return Token.fromFunction(this.functions.get(var2));
      } else if (this.operators.containsKey(var2)) {
         List var4 = this.operators.get(var2);
         return var4.size() == 1 ? Token.fromOperator((Operator)var4.get(0)) : Token.fromOperator(this.guessOperator(var1, var4));
      } else {
         BracketPair var3 = this.getBracketPair(var2);
         if (var3 != null) {
            return var3.getOpen().equals(var2) ? Token.fromOpenBracket(var3) : Token.fromCloseBracket(var3);
         } else {
            return Token.fromLiteral(var2);
         }
      }
   }

   private BracketPair getBracketPair(String var1) {
      BracketPair var2 = this.expressionBrackets.get(var1);
      return var2 == null ? this.functionBrackets.get(var1) : var2;
   }

   public Collection<Operator> getOperators() {
      ArrayList var1 = new ArrayList();

      for (List var4 : this.operators.values()) {
         var1.addAll(var4);
      }

      return var1;
   }

   public Collection<Function> getFunctions() {
      return this.functions.values();
   }

   public Collection<Constant> getConstants() {
      return this.constants.values();
   }

   protected Iterator<String> tokenize(String var1) {
      return this.tokenizer.tokenize(var1);
   }
}
