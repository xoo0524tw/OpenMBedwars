package de.marcely.bedwars.util.eval;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Parameters {
   private String functionArgumentSeparator;
   private final List<Operator> operators = new ArrayList<>();
   private final List<Function> functions = new ArrayList<>();
   private final List<Constant> constants = new ArrayList<>();
   private final Map<String, String> translations = new HashMap<>();
   private final List<BracketPair> expressionBrackets = new ArrayList<>();
   private final List<BracketPair> functionBrackets = new ArrayList<>();

   public Parameters() {
      this.setFunctionArgumentSeparator(',');
   }

   public Collection<Operator> getOperators() {
      return this.operators;
   }

   public Collection<Function> getFunctions() {
      return this.functions;
   }

   public Collection<Constant> getConstants() {
      return this.constants;
   }

   public Collection<BracketPair> getExpressionBrackets() {
      return this.expressionBrackets;
   }

   public Collection<BracketPair> getFunctionBrackets() {
      return this.functionBrackets;
   }

   public void addOperators(Collection<Operator> var1) {
      this.operators.addAll(var1);
   }

   public void addOperator(Operator var1) {
      this.operators.add(var1);
   }

   public void addFunctions(Collection<Function> var1) {
      this.functions.addAll(var1);
   }

   public void addFunction(Function var1) {
      this.functions.add(var1);
   }

   public void addConstants(Collection<Constant> var1) {
      this.constants.addAll(var1);
   }

   public void addConstant(Constant var1) {
      this.constants.add(var1);
   }

   public void addExpressionBracket(BracketPair var1) {
      this.expressionBrackets.add(var1);
   }

   public void addExpressionBrackets(Collection<BracketPair> var1) {
      this.expressionBrackets.addAll(var1);
   }

   public void addFunctionBracket(BracketPair var1) {
      this.functionBrackets.add(var1);
   }

   public void addFunctionBrackets(Collection<BracketPair> var1) {
      this.functionBrackets.addAll(var1);
   }

   public void setTranslation(Function var1, String var2) {
      this.setTranslation(var1.getName(), var2);
   }

   public void setTranslation(Constant var1, String var2) {
      this.setTranslation(var1.getName(), var2);
   }

   private void setTranslation(String var1, String var2) {
      this.translations.put(var1, var2);
   }

   public String getTranslation(String var1) {
      String var2 = this.translations.get(var1);
      return var2 == null ? var1 : var2;
   }

   public void setFunctionArgumentSeparator(char var1) {
      this.functionArgumentSeparator = new String(new char[]{var1});
   }

   public String getFunctionArgumentSeparator() {
      return this.functionArgumentSeparator;
   }
}
