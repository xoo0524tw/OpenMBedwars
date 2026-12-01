package de.marcely.bedwars.api.arena.picker.condition.variable;

public final class ArenaConditionVariableValueString extends ArenaConditionVariableValue<String> {
   public ArenaConditionVariableValueString(String var1) {
      super(var1);
   }

   @Override
   public byte getType() {
      return 1;
   }

   public boolean equal(String var1) {
      return this.entry.equals(var1);
   }

   public boolean similar(String var1) {
      return this.entry.equalsIgnoreCase(var1);
   }

   public boolean notEqual(String var1) {
      return !this.entry.equals(var1);
   }

   public boolean greaterThan(String var1) {
      return this.entry.toLowerCase().startsWith(var1.toLowerCase());
   }

   public boolean lessThan(String var1) {
      return this.entry.toLowerCase().endsWith(var1.toLowerCase());
   }

   public boolean greaterThanOrEqual(String var1) {
      return this.entry.startsWith(var1);
   }

   public boolean lessThanOrEqual(String var1) {
      return this.entry.endsWith(var1);
   }

   @Override
   public String toString() {
      return "\"" + this.entry + "\"";
   }
}
