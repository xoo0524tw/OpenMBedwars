package de.marcely.bedwars.arena;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.picker.ArenaSelectorType;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionComparative;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionComparisonOperator;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionVariableType;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionVariableValueString;
import de.marcely.bedwars.api.remote.RemoteArena;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public final class ArenasGroup implements Cloneable {
   public final String key;
   public final List<RemoteArena> arenas;

   public ArenasGroup(String var1, List<RemoteArena> var2) {
      this.key = var1;
      this.arenas = var2;
   }

   public ArenasGroup(List<? extends RemoteArena> var1) {
      this(getGroupKey((RemoteArena)var1.get(0), true), new ArrayList<>(var1));
   }

   public ArenasGroup(RemoteArena var1) {
      this(getGroupKey(var1, false), new ArrayList<>(Arrays.asList(var1)));
   }

   public RemoteArena pickBestArena() {
      if (this.arenas.size() == 1) {
         return this.arenas.get(0);
      }

      List var1 = this.arenas.stream().filter(var0 -> var0.getStatus() == ArenaStatus.LOBBY).collect(Collectors.toCollection(ArrayList::new));
      if (var1.size() == 1) {
         return (RemoteArena)var1.get(0);
      }

      if (!var1.isEmpty()) {
         RemoteArena var2 = ArenaSelectorType.BEST.getInstance().run(var1, null);
         if (var2 != null) {
            return var2;
         }
      }

      RemoteArena var3 = ArenaSelectorType.BEST.getInstance().run(new ArrayList<>(this.arenas), null);
      return var3 != null ? var3 : this.arenas.get(0);
   }

   public ArenaConditionGroup toConditionGroup() {
      List var1 = this.arenas
         .stream()
         .map(
            var0 -> new ArenaConditionComparative(
               ArenaConditionVariableType.NAME.getInstance(), ArenaConditionComparisonOperator.EQUAL, new ArenaConditionVariableValueString(var0.getName())
            )
         )
         .collect(Collectors.toList());
      ArenaConditionGroup var2 = new ArenaConditionGroup(var1);
      var2.setOR();
      return var2;
   }

   public static String getGroupKey(RemoteArena var0, boolean var1) {
      return var1 ? var0.getDisplayName().toLowerCase() : var0.getName().toLowerCase();
   }

   public ArenasGroup copy() {
      return new ArenasGroup(this.key, new ArrayList<>(this.arenas));
   }
}
