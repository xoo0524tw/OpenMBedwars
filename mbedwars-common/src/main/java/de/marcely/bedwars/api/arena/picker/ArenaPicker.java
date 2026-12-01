package de.marcely.bedwars.api.arena.picker;

import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionComparative;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionComparisonOperator;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionVariableType;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionVariableValueNumber;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Generated;

public final class ArenaPicker {
   private final ArenaSelector selector;
   private final ArenaConditionGroup condition;

   public ArenaPicker(ArenaSelector var1, ArenaConditionGroup var2) {
      Validate.notNull(var1, "selector");
      Validate.notNull(var2, "condition");
      this.selector = var1;
      this.condition = var2;
   }

   public ArenaSelector getSelector() {
      return this.selector;
   }

   public ArenaConditionGroup getCondition() {
      return this.condition;
   }

   @Nullable
   public Arena processLocal(Collection<Arena> var1) {
      if (var1.isEmpty()) {
         return null;
      }

      ArrayList<Arena> var2 = new ArrayList<>(var1);
      this.condition.filterLocalArenas(var2);
      if (var2.isEmpty()) {
         return null;
      }

      List<RemoteArena> var3 = var2.stream().map(Arena::asRemote).collect(Collectors.toList());
      RemoteArena var4 = this.selector.run(var3, null);
      return var4 != null ? var4.getLocal() : null;
   }

   @Nullable
   public RemoteArena processRemote(Collection<? extends RemoteArena> var1) {
      if (var1.isEmpty()) {
         return null;
      }

      ArrayList var2 = new ArrayList(var1);
      this.condition.filterRemoteArenas(var2);
      return var2.isEmpty() ? null : this.selector.run(var2, null);
   }

   @Nullable
   public Arena processLocal() {
      return this.processLocal(GameAPI.get().getArenas());
   }

   @Nullable
   public RemoteArena processRemote() {
      if (RemoteAPI.get().isLocalOnly()) {
         Arena var1 = this.processLocal();
         return var1 != null ? var1.asRemote() : null;
      } else {
         return this.processRemote(RemoteAPI.get().getArenas());
      }
   }

   public ArenaPicker asSlotsComparator(int var1) {
      return var1 <= 0
         ? this
         : new ArenaPicker(
            this.selector,
            new ArenaConditionGroup(
               Arrays.asList(
                  new ArenaConditionComparative(
                     ArenaConditionVariableType.REMAINING_SLOTS.getInstance(),
                     ArenaConditionComparisonOperator.GREATER_THAN_OR_EQUAL,
                     new ArenaConditionVariableValueNumber(var1)
                  ),
                  this.condition
               )
            )
         );
   }

   public String serialize() {
      StringBuilder var1 = new StringBuilder();
      var1.append('%');
      var1.append(this.selector.getName());
      var1.append(this.condition.serialize(true));
      var1.append('%');
      return var1.toString();
   }

   @Override
   public String toString() {
      StringBuilder var1 = new StringBuilder();
      var1.append("(selector=");
      var1.append(this.selector.getName());
      var1.append(", condition=");
      var1.append(this.condition.toString());
      var1.append(")");
      return var1.toString();
   }

   @Generated
   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof ArenaPicker)) {
         return false;
      } else {
         ArenaPicker var2 = (ArenaPicker)var1;
         ArenaSelector var3 = this.getSelector();
         ArenaSelector var4 = var2.getSelector();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            ArenaConditionGroup var5 = this.getCondition();
            ArenaConditionGroup var6 = var2.getCondition();
            return var5 == null ? var6 == null : var5.equals(var6);
         } else {
            return false;
         }
      }
   }

   @Generated
   @Override
   public int hashCode() {
      byte var1 = 59;
      int var2 = 1;
      ArenaSelector var3 = this.getSelector();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      ArenaConditionGroup var4 = this.getCondition();
      return var2 * 59 + (var4 == null ? 43 : var4.hashCode());
   }
}
