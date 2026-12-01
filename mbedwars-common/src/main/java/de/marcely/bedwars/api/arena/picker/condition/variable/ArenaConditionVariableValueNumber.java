package de.marcely.bedwars.api.arena.picker.condition.variable;

public final class ArenaConditionVariableValueNumber extends ArenaConditionVariableValue<Float> {
   public ArenaConditionVariableValueNumber(float var1) {
      super(var1);
   }

   @Override
   public byte getType() {
      return 0;
   }

   public boolean equal(Float var1) {
      return this.entry == var1;
   }

   public boolean similar(Float var1) {
      return (int)var1.floatValue() == (int)this.entry.floatValue();
   }

   public boolean notEqual(Float var1) {
      return this.entry != var1;
   }

   public boolean greaterThan(Float var1) {
      return this.entry > var1;
   }

   public boolean lessThan(Float var1) {
      return this.entry < var1;
   }

   public boolean greaterThanOrEqual(Float var1) {
      return this.entry >= var1;
   }

   public boolean lessThanOrEqual(Float var1) {
      return this.entry <= var1;
   }

   @Override
   public String toString() {
      return this.entry % 1.0F == 0.0 ? Integer.toString((int)this.entry.floatValue()) : Float.toString(this.entry);
   }
}
