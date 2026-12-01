package de.marcely.bedwars.arena.picker;

import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionComparative;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionComparisonOperator;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionInput;
import de.marcely.bedwars.api.exception.ArenaConditionParseException;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.EnumMap;
import java.util.Map;
import java.util.Stack;
import lombok.Generated;
import de.marcely.bedwars.util.Util;

public final class ArenaConditionParser {
   private final Map<ArenaConditionToken, ArenaConditionParser.TokenHandler> tokenHandlers = new EnumMap<>(ArenaConditionToken.class);
   private ArenaConditionParser.ParserState state;
   private ArenaConditionParser.TokenHandler currentHandler;
   private int position;

   public ArenaConditionGroup parse(String var1) {
      return this.parseRange(var1, 0, var1.length());
   }

   public ArenaConditionGroup parseFrom(String var1, int var2) {
      return this.parseRange(var1, var2, var1.length());
   }

   public ArenaConditionGroup parseRange(String var1, int var2, int var3) { try {
      if (this.state != null) {
         throw new IllegalStateException("Can't re-use instance");
      }

      this.state = new ArenaConditionParser.ParserState();
      this.currentHandler = this.getOrCreateHandler(ArenaConditionToken.ROOT);
      this.position = var2;

      while (true) {
         if (this.position < var3) {
            byte var4 = this.consumeChar(this.currentHandler, var1, this.position);
            if (var4 == 2) {
               this.position++;
            } else if (var4 != 3) {
               if (var4 == 4) {
                  return this.state.rootGroup;
               }

               this.position++;
               continue;
            }
         }

         if (this.position == var3) {
            throw new ArenaConditionParseException("Missing condition end bracket ]", this.position);
         }

         byte var11;
         do {
            var11 = 0;

            for (ArenaConditionToken var8 : this.currentHandler.getNextTokens()) {
               ArenaConditionParser.TokenHandler var9 = this.getOrCreateHandler(var8);
               byte var10 = this.consumeChar(var9, var1, this.position);
               if (var10 == 0) {
                  this.currentHandler = var9;
                  this.position++;
                  var11 = 1;
                  break;
               }

               if (var10 == 2 || var10 == 3) {
                  this.currentHandler = var9;
                  var11 = 2;
                  if (var10 == 2) {
                     this.position++;
                  }
                  break;
               }

               if (var10 == 4) {
                  return this.state.rootGroup;
               }
            }

            if (var11 == 0) {
               if (!ArenaConditionParser.TokenHandler.isWhitespace(var1.charAt(this.position))) {
                  throw new ArenaConditionParseException("Unexpected character at position " + this.position + ": " + var1.charAt(this.position), this.position);
               }

               this.position++;
               var11 = 2;
            }
         } while (var11 == 2);
      }
    } catch (Throwable _st) { throw ArenaConditionParser._sneakyThrow(_st); } }

   private byte consumeChar(ArenaConditionParser.TokenHandler var1, String var2, int var3) { try {
      try { if (false) throw (ArenaConditionParseException)null;
         return var1.handleChar(var2.charAt(var3));
      } catch (ArenaConditionParseException var5) {
         throw new ArenaConditionParseException("Error at position " + var3 + ", token " + this.currentHandler.getToken() + ": " + var5.getMessage(), var5.getPosition());
      }
    } catch (Throwable _st) { throw ArenaConditionParser._sneakyThrow(_st); } }

   private ArenaConditionParser.TokenHandler getOrCreateHandler(ArenaConditionToken var1) {
      return this.tokenHandlers.computeIfAbsent(var1, var1x -> var1x.create(this.state));
   }

   @Generated
   public int getPosition() {
      return this.position;
   }

   public static final class ParserState {
      public ArenaConditionGroup rootGroup;
      public Stack<ArenaConditionGroup> groupStack;
      public ArenaConditionComparisonOperator pendingOperator;
      public ArenaConditionInput pendingLeftInput;

      @Nullable
      public ArenaConditionGroup peekGroup() {
         return this.groupStack.peek();
      }
   }

   public abstract static class InputTokenHandler extends ArenaConditionParser.TokenHandler {
      public InputTokenHandler(ArenaConditionParser.ParserState var1) {
         super(var1);
      }

      @Override
      public ArenaConditionToken[] getNextTokens() {
         return this.state.pendingLeftInput != null
            ? new ArenaConditionToken[]{ArenaConditionToken.COMPARATOR}
            : concatTokens(ArenaConditionToken.LOGICAL_OPERATORS, ArenaConditionToken.GROUP, ArenaConditionToken.ROOT);
      }

      protected void pushInput(ArenaConditionInput var1) {
         if (this.state.pendingLeftInput == null) {
            this.state.pendingLeftInput = var1;
         } else {
            ArenaConditionComparative var2 = new ArenaConditionComparative(this.state.pendingLeftInput, this.state.pendingOperator, var1);
            this.state.peekGroup().getChildrens().add(var2);
            this.state.pendingLeftInput = null;
         }
      }
   }

   public abstract static class OperatorTokenHandler extends ArenaConditionParser.TokenHandler {
      private final ArenaConditionToken[] nextTokens = concatTokens(ArenaConditionToken.VALUE_TOKENS, ArenaConditionToken.GROUP);

      public OperatorTokenHandler(ArenaConditionParser.ParserState var1) {
         super(var1);
      }

      @Generated
      @Override
      public ArenaConditionToken[] getNextTokens() {
         return this.nextTokens;
      }
   }

   public abstract static class TokenHandler {
      public static final byte RESULT_CONSUME = 0;
      public static final byte RESULT_REJECT = 1;
      public static final byte RESULT_COMPLETE_CONSUME = 2;
      public static final byte RESULT_COMPLETE_REPROCESS = 3;
      public static final byte RESULT_FINISH = 4;
      protected ArenaConditionParser.ParserState state;

      public TokenHandler(ArenaConditionParser.ParserState var1) {
         this.state = var1;
      }

      public abstract ArenaConditionToken getToken();

      public abstract ArenaConditionToken[] getNextTokens();

      public abstract byte handleChar(char var1);

      public static boolean isWhitespace(char var0) {
         return var0 == ' ' || var0 == '\t';
      }

      public static boolean isDigit(char var0) {
         return var0 >= '0' && var0 <= '9';
      }

      public static ArenaConditionToken[] concatTokens(ArenaConditionToken[] var0, ArenaConditionToken... var1) {
         return (ArenaConditionToken[])Util.concatArrays(var0, var1);
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
