package de.marcely.bedwars.arena.picker;

import de.marcely.bedwars.arena.picker.ArenaConditionTokenHandlers.ComparatorHandler;
import de.marcely.bedwars.arena.picker.ArenaConditionTokenHandlers.GroupHandler;
import de.marcely.bedwars.arena.picker.ArenaConditionTokenHandlers.NumberHandler;
import de.marcely.bedwars.arena.picker.ArenaConditionTokenHandlers.OrHandler;
import de.marcely.bedwars.arena.picker.ArenaConditionTokenHandlers.RootHandler;
import de.marcely.bedwars.arena.picker.ArenaConditionTokenHandlers.StringHandler;
import de.marcely.bedwars.arena.picker.ArenaConditionTokenHandlers.VariableHandler;
import lombok.Generated;

public enum ArenaConditionToken {
   ROOT(RootHandler::new),
   GROUP(GroupHandler::new),
   VARIABLE(VariableHandler::new),
   NUMBER(NumberHandler::new),
   STRING(StringHandler::new),
   COMPARATOR(ComparatorHandler::new),
   AND(de.marcely.bedwars.arena.picker.ArenaConditionTokenHandlers.AndHandler::new),
   OR(OrHandler::new);

   public static final ArenaConditionToken[] LOGICAL_OPERATORS = new ArenaConditionToken[]{AND, OR};
   public static final ArenaConditionToken[] VALUE_TOKENS = new ArenaConditionToken[]{VARIABLE, NUMBER, STRING};
   private final ArenaConditionToken.TokenHandlerFactory factory;

   public de.marcely.bedwars.arena.picker.ArenaConditionParser.TokenHandler create(de.marcely.bedwars.arena.picker.ArenaConditionParser.ParserState var1) {
      return this.factory.create(var1);
   }

   @Generated
   ArenaConditionToken(ArenaConditionToken.TokenHandlerFactory var3) {
      this.factory = var3;
   }

   public interface TokenHandlerFactory {
      de.marcely.bedwars.arena.picker.ArenaConditionParser.TokenHandler create(de.marcely.bedwars.arena.picker.ArenaConditionParser.ParserState var1);
   }
}
