package de.marcely.bedwars.util.eval;

import java.text.NumberFormat;
import java.text.ParsePosition;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DoubleEvaluator extends AbstractEvaluator<Double> {
   public static final Constant PI = new Constant("pi");
   public static final Constant E = new Constant("e");
   public static final Function CEIL = new Function("ceil", 1);
   public static final Function FLOOR = new Function("floor", 1);
   public static final Function ROUND = new Function("round", 1);
   public static final Function ABS = new Function("abs", 1);
   public static final Function SINE = new Function("sin", 1);
   public static final Function COSINE = new Function("cos", 1);
   public static final Function TANGENT = new Function("tan", 1);
   public static final Function ACOS = new Function("acos", 1);
   public static final Function ASIN = new Function("asin", 1);
   public static final Function ATAN = new Function("atan", 1);
   public static final Function SINH = new Function("sinh", 1);
   public static final Function COSH = new Function("cosh", 1);
   public static final Function TANH = new Function("tanh", 1);
   public static final Function MIN = new Function("min", 1, Integer.MAX_VALUE);
   public static final Function MAX = new Function("max", 1, Integer.MAX_VALUE);
   public static final Function SUM = new Function("sum", 1, Integer.MAX_VALUE);
   public static final Function AVERAGE = new Function("avg", 1, Integer.MAX_VALUE);
   public static final Function LN = new Function("ln", 1);
   public static final Function LOG = new Function("log", 1);
   public static final Function RANDOM = new Function("random", 0);
   public static final Operator NEGATE = new Operator("-", 1, de.marcely.bedwars.util.eval.Operator.Associativity.RIGHT, 3);
   public static final Operator NEGATE_HIGH = new Operator("-", 1, de.marcely.bedwars.util.eval.Operator.Associativity.RIGHT, 5);
   public static final Operator MINUS = new Operator("-", 2, de.marcely.bedwars.util.eval.Operator.Associativity.LEFT, 1);
   public static final Operator PLUS = new Operator("+", 2, de.marcely.bedwars.util.eval.Operator.Associativity.LEFT, 1);
   public static final Operator MULTIPLY = new Operator("*", 2, de.marcely.bedwars.util.eval.Operator.Associativity.LEFT, 2);
   public static final Operator DIVIDE = new Operator("/", 2, de.marcely.bedwars.util.eval.Operator.Associativity.LEFT, 2);
   public static final Operator EXPONENT = new Operator("^", 2, de.marcely.bedwars.util.eval.Operator.Associativity.RIGHT, 4);
   public static final Operator MODULO = new Operator("%", 2, de.marcely.bedwars.util.eval.Operator.Associativity.LEFT, 2);
   private static final Operator[] STANDARD_OPERATORS = new Operator[]{NEGATE, MINUS, PLUS, MULTIPLY, DIVIDE, EXPONENT, MODULO};
   private static final Operator[] EXCEL_OPERATORS = new Operator[]{NEGATE_HIGH, MINUS, PLUS, MULTIPLY, DIVIDE, EXPONENT, MODULO};
   private static final Function[] FUNCTIONS = new Function[]{SINE, COSINE, TANGENT, ASIN, ACOS, ATAN, SINH, COSH, TANH, MIN, MAX, SUM, AVERAGE, LN, LOG, ROUND, CEIL, FLOOR, ABS, RANDOM};
   private static final Constant[] CONSTANTS = new Constant[]{PI, E};
   private static Parameters defaultParameters;
   private static final Pattern SCIENTIFIC_NOTATION_PATTERN = Pattern.compile("([+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)[eE][+-]?\\d+)$");
   private static final ThreadLocal<NumberFormat> FORMATTER = ThreadLocal.withInitial(() -> NumberFormat.getNumberInstance(Locale.US));
   private boolean supportsScientificNotation;

   public static Parameters getDefaultParameters() {
      return getDefaultParameters(DoubleEvaluator.Style.STANDARD);
   }

   public static Parameters getDefaultParameters(DoubleEvaluator.Style var0) {
      Parameters var1 = new Parameters();
      var1.addOperators(var0 == DoubleEvaluator.Style.STANDARD ? Arrays.asList(STANDARD_OPERATORS) : Arrays.asList(EXCEL_OPERATORS));
      var1.addFunctions(Arrays.asList(FUNCTIONS));
      var1.addConstants(Arrays.asList(CONSTANTS));
      var1.addFunctionBracket(BracketPair.h);
      var1.addExpressionBracket(BracketPair.h);
      return var1;
   }

   private static Parameters getCachedDefaultParameters() {
      if (defaultParameters == null) {
         defaultParameters = getDefaultParameters();
      }

      return defaultParameters;
   }

   public DoubleEvaluator() {
      this(getCachedDefaultParameters());
   }

   public DoubleEvaluator(Parameters var1) {
      super(var1);
   }

   public DoubleEvaluator(Parameters var1, boolean var2) {
      super(var1);
      this.supportsScientificNotation = var2;
   }

   @Override
   protected Iterator<String> tokenize(String var1) {
      if (!this.supportsScientificNotation) {
         return super.tokenize(var1);
      }

      ArrayList var2 = new ArrayList();
      Iterator var3 = super.tokenize(var1);

      while (var3.hasNext()) {
         var2.add((String)var3.next());
      }

      for (int var4 = 1; var4 < var2.size() - 1; var4++) {
         this.mergeScientificNotation(var2, var4);
      }

      return var2.iterator();
   }

   private void mergeScientificNotation(List<String> var1, int var2) {
      String var3 = (String)var1.get(var2 - 1);
      String var4 = (String)var1.get(var2 + 1);
      String var5 = (String)var1.get(var2);
      String var6 = var3 + var5 + var4;
      if (isScientificNotation(var6)) {
         var1.set(var2 - 1, var6);
         var1.remove(var2);
         var1.remove(var2);
      }
   }

   public static boolean isScientificNotation(String var0) {
      Matcher var1 = SCIENTIFIC_NOTATION_PATTERN.matcher(var0);
      if (!var1.find()) {
         return false;
      }

      String var2 = var1.group();
      return var2.length() == var0.length();
   }

   protected Double parseDoubleValue(String var1, Object var2) {
      ParsePosition var3 = new ParsePosition(0);
      Number var4 = FORMATTER.get().parse(var1, var3);
      if (var3.getIndex() != 0 && var3.getIndex() == var1.length()) {
         return var4.doubleValue();
      } else if (this.supportsScientificNotation && isScientificNotation(var1)) {
         return Double.valueOf(var1);
      } else {
         throw new IllegalArgumentException(var1 + " is not a number");
      }
   }

   protected Double evaluateConstant(Constant var1, Object var2) {
      if (PI.equals(var1)) {
         return Math.PI;
      } else {
         return E.equals(var1) ? Math.E : (Double)super.evaluate(var1, var2);
      }
   }

   protected Double evaluateOperator(Operator var1, Iterator<Double> var2, Object var3) {
      if (NEGATE.equals(var1) || NEGATE_HIGH.equals(var1)) {
         return -(Double)var2.next();
      } else if (MINUS.equals(var1)) {
         return (Double)var2.next() - (Double)var2.next();
      } else if (PLUS.equals(var1)) {
         return (Double)var2.next() + (Double)var2.next();
      } else if (MULTIPLY.equals(var1)) {
         return (Double)var2.next() * (Double)var2.next();
      } else if (DIVIDE.equals(var1)) {
         return (Double)var2.next() / (Double)var2.next();
      } else if (EXPONENT.equals(var1)) {
         return Math.pow((Double)var2.next(), (Double)var2.next());
      } else {
         return MODULO.equals(var1) ? (Double)var2.next() % (Double)var2.next() : (Double)super.evaluate(var1, var2, var3);
      }
   }

   protected Double evaluateFunction(Function var1, Iterator<Double> var2, Object var3) {
      Double var4;
      if (ABS.equals(var1)) {
         var4 = Math.abs((Double)var2.next());
      } else if (CEIL.equals(var1)) {
         var4 = Math.ceil((Double)var2.next());
      } else if (FLOOR.equals(var1)) {
         var4 = Math.floor((Double)var2.next());
      } else if (ROUND.equals(var1)) {
         Double var5 = (Double)var2.next();
         if (var5 != Double.NEGATIVE_INFINITY && var5 != Double.POSITIVE_INFINITY) {
            var4 = (double)Math.round(var5);
         } else {
            var4 = var5;
         }
      } else if (SINH.equals(var1)) {
         var4 = Math.sinh((Double)var2.next());
      } else if (COSH.equals(var1)) {
         var4 = Math.cosh((Double)var2.next());
      } else if (TANH.equals(var1)) {
         var4 = Math.tanh((Double)var2.next());
      } else if (SINE.equals(var1)) {
         var4 = Math.sin((Double)var2.next());
      } else if (COSINE.equals(var1)) {
         var4 = Math.cos((Double)var2.next());
      } else if (TANGENT.equals(var1)) {
         var4 = Math.tan((Double)var2.next());
      } else if (ACOS.equals(var1)) {
         var4 = Math.acos((Double)var2.next());
      } else if (ASIN.equals(var1)) {
         var4 = Math.asin((Double)var2.next());
      } else if (ATAN.equals(var1)) {
         var4 = Math.atan((Double)var2.next());
      } else if (MIN.equals(var1)) {
         var4 = (Double)var2.next();

         while (var2.hasNext()) {
            var4 = Math.min(var4, (Double)var2.next());
         }
      } else if (MAX.equals(var1)) {
         var4 = (Double)var2.next();

         while (var2.hasNext()) {
            var4 = Math.max(var4, (Double)var2.next());
         }
      } else if (SUM.equals(var1)) {
         var4 = 0.0;

         while (var2.hasNext()) {
            var4 = var4 + (Double)var2.next();
         }
      } else if (AVERAGE.equals(var1)) {
         var4 = 0.0;

         int var7;
         for (var7 = 0; var2.hasNext(); var7++) {
            var4 = var4 + (Double)var2.next();
         }

         var4 = var4 / var7;
      } else if (LN.equals(var1)) {
         var4 = Math.log((Double)var2.next());
      } else if (LOG.equals(var1)) {
         var4 = Math.log10((Double)var2.next());
      } else if (RANDOM.equals(var1)) {
         var4 = Math.random();
      } else {
         var4 = (Double)super.evaluate(var1, var2, var3);
      }

      this.validateResult(var4, var1);
      return var4;
   }

   private void validateResult(Double var1, Function var2) {
      if (var1.equals(Double.NaN)) {
         throw new IllegalArgumentException("Invalid argument passed to " + var2.getName());
      }
   }

   @Override
   protected Double toValue(String var1, Object var2) {
      return this.parseDoubleValue(var1, var2);
   }

   @Override
   protected Double evaluate(Constant var1, Object var2) {
      return this.evaluateConstant(var1, var2);
   }

   @Override
   protected Double evaluate(Operator var1, Iterator<Double> var2, Object var3) {
      return this.evaluateOperator(var1, var2, var3);
   }

   @Override
   protected Double evaluate(Function var1, Iterator<Double> var2, Object var3) {
      return this.evaluateFunction(var1, var2, var3);
   }

   public enum Style {
      STANDARD,
      EXCEL;
   }
}
