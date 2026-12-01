package de.marcely.bedwars.arena.picker;

import de.marcely.bedwars.api.arena.picker.condition.ArenaCondition;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionComparisonOperator;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionInput;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionVariable;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionVariableValueNumber;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionVariableValueString;
import de.marcely.bedwars.api.exception.ArenaConditionParseException;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.Stack;
import java.util.stream.Collectors;
import lombok.Generated;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.util.FastUtil;
import de.marcely.bedwars.util.StringUtil;

public final class ArenaConditionTokenHandlers {
   public static final class AndHandler extends ArenaConditionParser.OperatorTokenHandler {
      public AndHandler(de.marcely.bedwars.arena.picker.ArenaConditionParser.ParserState var1) {
         super(var1);
      }

      @Override
      public ArenaConditionToken getToken() {
         return ArenaConditionToken.AND;
      }

      @Override
      public byte handleChar(char var1) {
         if (!isWhitespace(var1) && var1 == '&') {
            ArenaConditionGroup var2 = this.state.peekGroup();
            if (var2.isAND()) {
               return 2;
            } else if (var2.getChildrens().size() <= 1) {
               var2.setAND();
               return 2;
            } else {
               ArenaConditionGroup var3 = new ArenaConditionGroup();
               ArenaCondition var4 = (ArenaCondition)var2.getChildrens().remove(var2.getChildrens().size() - 1);
               var3.getChildrens().add(var4);
               var3.setAND();
               var2.getChildrens().add(var3);
               this.state.groupStack.add(var3);
               return 2;
            }
         } else {
            return 1;
         }
      }
   }

   public static final class ComparatorHandler extends ArenaConditionParser.TokenHandler {
      private static final Set<Character> OPERATOR_CHARS = Arrays.stream(ArenaConditionComparisonOperator.VALUES)
         .flatMapToInt(var0 -> var0.getUsage().chars())
         .mapToObj(var0 -> (char)var0)
         .collect(Collectors.toCollection(FastUtil::newCharSet));
      private StringBuilder buffer = new StringBuilder();

      public ComparatorHandler(de.marcely.bedwars.arena.picker.ArenaConditionParser.ParserState var1) {
         super(var1);
      }

      @Override
      public ArenaConditionToken getToken() {
         return ArenaConditionToken.COMPARATOR;
      }

      @Override
      public ArenaConditionToken[] getNextTokens() {
         return ArenaConditionToken.VALUE_TOKENS;
      }

      @Override
      public byte handleChar(char var1) { try {
         if (!this.hasBufferedChars()) {
            if (!OPERATOR_CHARS.contains(var1)) {
               return 1;
            }
         } else if (!OPERATOR_CHARS.contains(var1)) {
            String var2 = this.buffer.toString();
            ArenaConditionComparisonOperator var3 = ArenaConditionComparisonOperator.getByUsage(var2);
            if (var3 == null) {
               throw new ArenaConditionParseException("Unknown comparator \"" + var2 + "\"");
            }

            this.state.pendingOperator = var3;
            this.buffer.setLength(0);
            return 3;
         }

         this.buffer.append(var1);
         return 0;
       } catch (Throwable _st) { throw ArenaConditionTokenHandlers._sneakyThrow(_st); } }

      private boolean hasBufferedChars() {
         return this.buffer.length() != 0;
      }
   }

   public static final class GroupHandler extends ArenaConditionParser.TokenHandler {
      private boolean expectingOperand;

      public GroupHandler(de.marcely.bedwars.arena.picker.ArenaConditionParser.ParserState var1) {
         super(var1);
      }

      @Override
      public ArenaConditionToken getToken() {
         return ArenaConditionToken.GROUP;
      }

      @Override
      public ArenaConditionToken[] getNextTokens() {
         return this.expectingOperand ? ArenaConditionToken.VALUE_TOKENS : concatTokens(ArenaConditionToken.LOGICAL_OPERATORS, ArenaConditionToken.GROUP, ArenaConditionToken.ROOT);
      }

      @Override
      public byte handleChar(char var1) { try {
         if (isWhitespace(var1)) {
            return 1;
         }

         if (var1 == '(') {
            ArenaConditionGroup var2 = new ArenaConditionGroup();
            this.state.peekGroup().getChildrens().add(var2);
            this.state.groupStack.push(var2);
            this.expectingOperand = true;
            return 2;
         }

         if (var1 == ')') {
            if (this.state.groupStack.size() == 1) {
               throw new ArenaConditionParseException(") can't be used without a (");
            }

            this.state.groupStack.pop();
            this.expectingOperand = false;
            return 2;
         } else {
            return 1;
         }
       } catch (Throwable _st) { throw ArenaConditionTokenHandlers._sneakyThrow(_st); } }
   }

   public static final class NumberHandler extends ArenaConditionParser.InputTokenHandler {
      private StringBuilder buffer = new StringBuilder();

      public NumberHandler(de.marcely.bedwars.arena.picker.ArenaConditionParser.ParserState var1) {
         super(var1);
      }

      @Override
      public ArenaConditionToken getToken() {
         return ArenaConditionToken.NUMBER;
      }

      @Override
      public byte handleChar(char var1) { try {
         if (!this.hasBufferedChars()) {
            if (!isDigit(var1)) {
               return 1;
            }
         } else if (!isDigit(var1) && var1 != '.') {
            Double var2 = StringUtil.parseDouble(this.buffer.toString());
            if (var2 == null) {
               throw new ArenaConditionParseException("Invalid number \"" + this.buffer.toString() + "\"");
            }

            this.pushInput(ArenaConditionInput.of(new ArenaConditionVariableValueNumber((float)var2.doubleValue())));
            this.buffer.setLength(0);
            return 3;
         }

         this.buffer.append(var1);
         return 0;
       } catch (Throwable _st) { throw ArenaConditionTokenHandlers._sneakyThrow(_st); } }

      private boolean hasBufferedChars() {
         return this.buffer.length() != 0;
      }
   }

   public static final class OrHandler extends ArenaConditionParser.OperatorTokenHandler {
      public OrHandler(de.marcely.bedwars.arena.picker.ArenaConditionParser.ParserState var1) {
         super(var1);
      }

      @Override
      public ArenaConditionToken getToken() {
         return ArenaConditionToken.OR;
      }

      @Override
      public byte handleChar(char var1) {
         if (!isWhitespace(var1) && var1 == '|') {
            ArenaConditionGroup var2 = this.state.peekGroup();
            if (var2.isOR()) {
               return 2;
            }

            if (var2.getChildrens().size() <= 1) {
               var2.setOR();
               return 2;
            }

            if (var2.isAND()) {
               ArenaConditionGroup var3 = new ArenaConditionGroup();
               var3.setAND();
               var3.getChildrens().addAll(var2.getChildrens());
               var2.setOR();
               var2.getChildrens().clear();
               var2.getChildrens().add(var3);
            }

            return 2;
         } else {
            return 1;
         }
      }
   }

   public static final class RootHandler extends ArenaConditionParser.TokenHandler {
      private final ArenaConditionToken[] nextTokens = concatTokens(ArenaConditionToken.VALUE_TOKENS, ArenaConditionToken.ROOT, ArenaConditionToken.GROUP);

      public RootHandler(de.marcely.bedwars.arena.picker.ArenaConditionParser.ParserState var1) {
         super(var1);
      }

      @Override
      public ArenaConditionToken getToken() {
         return ArenaConditionToken.ROOT;
      }

      @Override
      public byte handleChar(char var1) { try {
         if (isWhitespace(var1)) {
            return 1;
         }

         if (var1 == '[') {
            if (this.state.rootGroup != null) {
               throw new ArenaConditionParseException("[ can't be used twice");
            }

            this.state.rootGroup = new ArenaConditionGroup();
            this.state.groupStack = new Stack();
            this.state.groupStack.push(this.state.rootGroup);
            return 2;
         } else if (var1 == ']') {
            if (this.state.rootGroup == null) {
               throw new ArenaConditionParseException("] must follow after a [");
            } else {
               return 4;
            }
         } else {
            return 1;
         }
       } catch (Throwable _st) { throw ArenaConditionTokenHandlers._sneakyThrow(_st); } }

      @Generated
      @Override
      public ArenaConditionToken[] getNextTokens() {
         return this.nextTokens;
      }
   }

   public static final class StringHandler extends ArenaConditionParser.InputTokenHandler {
      private StringBuilder buffer = new StringBuilder();
      private boolean inQuotes = false;
      private boolean escaped = false;

      public StringHandler(de.marcely.bedwars.arena.picker.ArenaConditionParser.ParserState var1) {
         super(var1);
      }

      @Override
      public ArenaConditionToken getToken() {
         return ArenaConditionToken.STRING;
      }

      @Override
      public byte handleChar(char var1) {
         if (!this.inQuotes) {
            if (var1 != '"') {
               return 1;
            }

            this.inQuotes = true;
            return 0;
         } else if (this.escaped) {
            this.buffer.append(var1);
            this.escaped = false;
            return 0;
         } else if (var1 == '\\') {
            this.escaped = true;
            return 0;
         } else if (var1 == '"') {
            this.pushInput(ArenaConditionInput.of(new ArenaConditionVariableValueString(this.buffer.toString())));
            this.inQuotes = false;
            this.buffer.setLength(0);
            return 2;
         } else {
            this.buffer.append(var1);
            return 0;
         }
      }

      private boolean hasBufferedChars() {
         return this.buffer.length() != 0;
      }
   }

   public static final class VariableHandler extends ArenaConditionParser.InputTokenHandler {
      private StringBuilder buffer = new StringBuilder();

      public VariableHandler(de.marcely.bedwars.arena.picker.ArenaConditionParser.ParserState var1) {
         super(var1);
      }

      @Override
      public ArenaConditionToken getToken() {
         return ArenaConditionToken.VARIABLE;
      }

      @Override
      public byte handleChar(char var1) { try {
         if (!this.hasBufferedChars()) {
            if (isDigit(var1) || !this.isVariableChar(var1)) {
               return 1;
            }
         } else if (!this.isVariableChar(var1)) {
            String var2 = this.buffer.toString().toLowerCase();
            Optional var3 = Registry.ARENA_CONDITION_VARIABLE.get(var2);
            if (!var3.isPresent()) {
               throw new ArenaConditionParseException("Unknown variable \"" + var2 + "\"");
            }

            this.pushInput(ArenaConditionInput.of((ArenaConditionVariable)((de.marcely.bedwars.core.Registry.PluginEntry)var3.get()).get()));
            this.buffer.setLength(0);
            return 3;
         }

         this.buffer.append(var1);
         return 0;
       } catch (Throwable _st) { throw ArenaConditionTokenHandlers._sneakyThrow(_st); } }

      private boolean hasBufferedChars() {
         return this.buffer.length() != 0;
      }

      private boolean isVariableChar(char var1) {
         return var1 >= '0' && var1 <= ':' || var1 >= 'a' && var1 <= 'z' || var1 >= 'A' && var1 <= 'Z' || var1 == '_' || var1 == '@';
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
