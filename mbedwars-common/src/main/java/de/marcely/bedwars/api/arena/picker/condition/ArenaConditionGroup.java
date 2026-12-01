package de.marcely.bedwars.api.arena.picker.condition;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionInput;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionVariableType;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionVariableValueNumber;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.tools.Validate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Generated;

public final class ArenaConditionGroup extends ArenaCondition {
   private static final byte OPERATION_AND = 0;
   private static final byte OPERATION_OR = 1;
   private final List<ArenaCondition> childrens;
   private byte operation = 0;

   public ArenaConditionGroup() {
      this(new ArrayList<>());
   }

   public ArenaConditionGroup(List<ArenaCondition> var1) {
      Validate.notNull(var1, "childs");
      this.childrens = var1;
   }

   public List<ArenaCondition> getChildrens() {
      return this.childrens;
   }

   public boolean isAND() {
      return this.operation == 0;
   }

   public boolean isOR() {
      return this.operation == 1;
   }

   public void setAND() {
      this.operation = 0;
   }

   public void setOR() {
      this.operation = 1;
   }

   public boolean isRequiringStatus(ArenaStatus var1) {
      ArenaConditionComparative var2 = new ArenaConditionComparative(
         ArenaConditionInput.of(ArenaConditionVariableType.STATUS.getInstance()),
         ArenaConditionComparisonOperator.EQUAL,
         ArenaConditionInput.of(new ArenaConditionVariableValueNumber(var1.ordinal() + 1))
      );
      if (this.isAND()) {
         for (ArenaCondition var7 : this.childrens) {
            if (var7 instanceof ArenaConditionGroup) {
               if (((ArenaConditionGroup)var7).isRequiringStatus(var1)) {
                  return true;
               }
            } else {
               if (!(var7 instanceof ArenaConditionComparative)) {
                  throw new IllegalStateException("Unknown child type: " + var7.getClass());
               }

               ArenaConditionComparative var8 = (ArenaConditionComparative)var7;
               if (var8.isSimilar(var2)) {
                  return true;
               }
            }
         }

         return false;
      } else if (this.isOR()) {
         for (ArenaCondition var4 : this.childrens) {
            if (var4 instanceof ArenaConditionGroup) {
               if (!((ArenaConditionGroup)var4).isRequiringStatus(var1)) {
                  return false;
               }
            } else {
               if (!(var4 instanceof ArenaConditionComparative)) {
                  throw new IllegalStateException("Unknown child type: " + var4.getClass());
               }

               ArenaConditionComparative var5 = (ArenaConditionComparative)var4;
               if (!var5.isSimilar(var2)) {
                  return false;
               }
            }
         }

         return !this.childrens.isEmpty();
      } else {
         throw new IllegalStateException("Neither AND or OR ?!");
      }
   }

   public String serialize(boolean var1) {
      StringBuilder var2 = new StringBuilder();
      var2.append((char)(var1 ? '[' : '('));

      for (int var3 = 0; var3 < this.childrens.size(); var3++) {
         ArenaCondition var4 = this.childrens.get(var3);
         if (var4 instanceof ArenaConditionGroup) {
            var2.append(((ArenaConditionGroup)var4).serialize(false));
         } else {
            ArenaConditionComparative var5 = (ArenaConditionComparative)var4;
            var2.append(var5.getLeftInput().toString());
            var2.append(var5.getComparisonOperator().getUsage());
            var2.append(var5.getRightInput().toString());
         }

         if (var3 != this.childrens.size() - 1) {
            var2.append(" ");
            var2.append((char)(this.isOR() ? '|' : '&'));
            var2.append(" ");
         }
      }

      var2.append((char)(var1 ? ']' : ')'));
      return var2.toString();
   }

   @Override
   public boolean check(Arena var1) {
      Validate.notNull(var1, "arena");
      if (this.childrens.isEmpty()) {
         return true;
      }

      for (ArenaCondition var3 : this.childrens) {
         if (var3.check(var1)) {
            if (this.operation == 1) {
               return true;
            }
         } else if (this.operation == 0) {
            return false;
         }
      }

      return this.operation == 0;
   }

   @Override
   public boolean check(RemoteArena var1) {
      Validate.notNull(var1, "arena");
      if (this.childrens.isEmpty()) {
         return true;
      }

      for (ArenaCondition var3 : this.childrens) {
         if (var3.check(var1)) {
            if (this.operation == 1) {
               return true;
            }
         } else if (this.operation == 0) {
            return false;
         }
      }

      return this.operation == 0;
   }

   @Override
   public String toString() {
      StringBuilder var1 = new StringBuilder();
      var1.append("(operation=");
      var1.append(this.isOR() ? "OR" : "AND");
      var1.append(", childrens=[");
      var1.append(String.join(",", this.childrens.stream().map(Object::toString).collect(Collectors.toList())));
      var1.append("])");
      return var1.toString();
   }

   public static ArenaConditionGroup or(ArenaCondition... var0) {
      ArenaConditionGroup var1 = new ArenaConditionGroup(Arrays.asList(var0));
      var1.setOR();
      return var1;
   }

   public static ArenaConditionGroup and(ArenaCondition... var0) {
      return new ArenaConditionGroup(Arrays.asList(var0));
   }

   @Generated
   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      }

      if (!(var1 instanceof ArenaConditionGroup)) {
         return false;
      }

      ArenaConditionGroup var2 = (ArenaConditionGroup)var1;
      if (!var2.canEqual(this)) {
         return false;
      }

      if (this.operation != var2.operation) {
         return false;
      }

      List var3 = this.getChildrens();
      List var4 = var2.getChildrens();
      return var3 == null ? var4 == null : var3.equals(var4);
   }

   @Generated
   protected boolean canEqual(Object var1) {
      return var1 instanceof ArenaConditionGroup;
   }

   @Generated
   @Override
   public int hashCode() {
      byte var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + this.operation;
      List var3 = this.getChildrens();
      return var2 * 59 + (var3 == null ? 43 : var3.hashCode());
   }
}
