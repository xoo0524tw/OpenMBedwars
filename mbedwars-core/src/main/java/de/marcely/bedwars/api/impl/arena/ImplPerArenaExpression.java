package de.marcely.bedwars.api.impl.arena;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.PerArenaExpression;
import de.marcely.bedwars.api.arena.picker.condition.ArenaCondition;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Either;
import de.marcely.bedwars.tools.Validate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.DoubleFunction;
import lombok.Generated;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;
import de.marcely.bedwars.arena.picker.ArenaConditionParser;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.util.StringUtil;

public final class ImplPerArenaExpression {
   public static <N extends Number> PerArenaExpression<N> constant(N var0) {
      return new ImplPerArenaExpression.SingleValueExpression<>(new ImplPerArenaExpression.ConstantNode<>((N)var0));
   }

   public static <N extends Number> PerArenaExpression<N> parse(Object var0, Class<N> var1) {
      DoubleFunction var2 = getConverter(var1);
      ImplPerArenaExpression.ValueNode var3 = parseValue(var0, var2);
      if (var3 != null) {
         return new ImplPerArenaExpression.SingleValueExpression<>(var3);
      }

      if (var0 instanceof ConfigurationSection) {
         ConfigurationSection var13 = (ConfigurationSection)var0;
         LinkedHashMap var4 = new LinkedHashMap();
         ArenaConditionParser var5 = new ArenaConditionParser();

         for (String var7 : var13.getKeys(false)) {
            Object var8 = var13.get(var7);
            ImplPerArenaExpression.ValueNode var9 = parseValue(var8, var2);
            if (var9 != null) {
               try {
                  ArenaConditionGroup var10 = var5.parse(var7);
                  var4.put(var10, var9);
               } catch (IllegalArgumentException var11) {
                  throw var11;
               } catch (Exception var12) {
                  throw new IllegalArgumentException("Failed to parse arena condition: " + var7, var12);
               }
            }
         }

         if (var4.isEmpty()) {
            throw new IllegalArgumentException("Section does not have any entries");
         } else {
            return new ImplPerArenaExpression.ConditionalExpression<>(var4, var2);
         }
      } else {
         throw new IllegalArgumentException("Failed to parse per-arena-expression: " + var0 + ". It's neither of: number, string, section");
      }
   }

   @Nullable
   private static <N extends Number> ImplPerArenaExpression.ValueNode<N> parseValue(Object var0, DoubleFunction<N> var1) {
      if (var0 instanceof Number) {
         Number var2 = (Number)var1.apply(((Number)var0).doubleValue());
         return new ImplPerArenaExpression.ConstantNode<>((N)var2);
      } else {
         return var0 instanceof String ? new ImplPerArenaExpression.FormulaNode<>((String)var0, var1) : null;
      }
   }

   private static <N extends Number> DoubleFunction<N> getConverter(Class<N> var0) {
      if (var0 == Double.class) {
         return var0x -> (N)Double.valueOf(var0x);
      } else if (var0 == Integer.class) {
         return var0x -> (N)Integer.valueOf((int)var0x);
      } else {
         throw new IllegalArgumentException("Unsupported type: " + var0);
      }
   }

   @Generated
   private ImplPerArenaExpression() {
   }

   public static final class ConditionalExpression<N extends Number> implements PerArenaExpression<N> {
      private final Map<ArenaCondition, ImplPerArenaExpression.ValueNode<N>> conditionValues;
      private final DoubleFunction<N> converter;

      public N fetchValue(Arena var1) {
         for (Entry var3 : this.conditionValues.entrySet()) {
            if (((ArenaCondition)var3.getKey()).check(var1)) {
               return (N)((ImplPerArenaExpression.ValueNode)var3.getValue()).fetchValue(var1);
            }
         }

         return this.converter.apply(0.0);
      }

      public Set<ArenaCondition> getConditions() {
         return Collections.unmodifiableSet(this.conditionValues.keySet());
      }

      public Either<String, N> getExpression(ArenaCondition var1) {
         Validate.notNull(var1, "condition");
         ImplPerArenaExpression.ValueNode var2 = this.conditionValues.get(var1);
         if (var2 == null) {
            throw new NoSuchElementException("condition does not exist");
         } else {
            return var2.getExpression();
         }
      }

      public Object serializeConfig() {
         MemoryConfiguration var1 = new MemoryConfiguration();

         for (Entry var3 : this.conditionValues.entrySet()) {
            var1.set(((ArenaCondition)var3.getKey()).toString(), ((ImplPerArenaExpression.ValueNode)var3.getValue()).serializeConfig());
         }

         return var1;
      }

      @Generated
      public ConditionalExpression(Map<ArenaCondition, ImplPerArenaExpression.ValueNode<N>> var1, DoubleFunction<N> var2) {
         this.conditionValues = var1;
         this.converter = var2;
      }
   }

   public static final class SingleValueExpression<N extends Number> implements PerArenaExpression<N> {
      private final ImplPerArenaExpression.ValueNode<N> valueNode;

      public N fetchValue(Arena var1) {
         return this.valueNode.fetchValue(var1);
      }

      public Set<ArenaCondition> getConditions() {
         return Collections.singleton(ArenaCondition.ALWAYS_TRUE);
      }

      public Either<String, N> getExpression(ArenaCondition var1) {
         Validate.notNull(var1, "condition");
         if (!var1.equals(ArenaCondition.ALWAYS_TRUE)) {
            throw new NoSuchElementException("condition does not equals ArenaCondition#ALWAYS_TRUE");
         } else {
            return this.valueNode.getExpression();
         }
      }

      public Object serializeConfig() {
         return this.valueNode.serializeConfig();
      }

      @Generated
      public SingleValueExpression(ImplPerArenaExpression.ValueNode<N> var1) {
         this.valueNode = var1;
      }
   }

   public static final class ConstantNode<N extends Number> implements ImplPerArenaExpression.ValueNode<N> {
      private final N constantValue;

      @Override
      public N fetchValue(Arena var1) {
         return this.constantValue;
      }

      @Override
      public Either<String, N> getExpression() {
         return Either.right(this.constantValue);
      }

      @Override
      public Object serializeConfig() {
         return this.constantValue;
      }

      @Generated
      public ConstantNode(N var1) {
         this.constantValue = (N)var1;
      }
   }

   public static final class FormulaNode<N extends Number> implements ImplPerArenaExpression.ValueNode<N> {
      private final String expression;
      private final DoubleFunction<N> converter;

      @Override
      public N fetchValue(Arena var1) {
         de.marcely.bedwars.arena.Arena var2 = (de.marcely.bedwars.arena.Arena)var1.getNative();
         String var3 = PlaceholderReplacer.of(this.expression)
            .set("teams", () -> "" + var2.getTeamsHandler().getEnabledTeams().size())
            .set("teamplayers", () -> "" + var2.getPlayersPerTeam())
            .done();
         Double var4 = StringUtil.evalDouble(var3);
         return this.converter.apply(var4 != null ? var4 : 0.0);
      }

      @Override
      public Either<String, N> getExpression() {
         return Either.left(this.expression);
      }

      @Override
      public Object serializeConfig() {
         return this.expression;
      }

      @Generated
      public FormulaNode(String var1, DoubleFunction<N> var2) {
         this.expression = var1;
         this.converter = var2;
      }
   }

   public interface ValueNode<N extends Number> {
      N fetchValue(Arena var1);

      Either<String, N> getExpression();

      Object serializeConfig();
   }
}
