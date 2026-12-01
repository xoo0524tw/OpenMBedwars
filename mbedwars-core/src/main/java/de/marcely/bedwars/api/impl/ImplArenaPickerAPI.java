package de.marcely.bedwars.api.impl;

import de.marcely.bedwars.core.Registry.PluginEntry;
import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.picker.ArenaPicker;
import de.marcely.bedwars.api.arena.picker.ArenaPickerAPI;
import de.marcely.bedwars.api.arena.picker.ArenaSelector;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionVariable;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import de.marcely.bedwars.arena.picker.ArenaConditionParser;
import de.marcely.bedwars.arena.picker.ArenaPickerParser;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.util.Util;

public final class ImplArenaPickerAPI implements ArenaPickerAPI {
   public Collection<Arena> getArenasByCondition(String var1) {
      Validate.notNull(var1, "string");
      ArenaConditionGroup var2 = new ArenaConditionParser().parse(var1);
      ArrayList<Arena> var3 = new ArrayList<>();

      for (de.marcely.bedwars.arena.Arena var5 : Service.arenasContainer.getAll()) {
         if (var2.check((Arena)var5.getApiArena())) {
            var3.add(var5.getApiArena());
         }
      }

      return var3;
   }

   public ArenaPicker parsePicker(String var1) {
      Validate.notNull(var1, "string");
      return new ArenaPickerParser().parse(var1);
   }

   public ArenaConditionGroup parseCondition(String var1) {
      Validate.notNull(var1, "string");
      return new ArenaConditionParser().parse(var1);
   }

   public Set<String> getConditionVariableNames() {
      return Collections.unmodifiableSet(Registry.ARENA_CONDITION_VARIABLE.getKeys());
   }

   public Collection<ArenaConditionVariable<?>> getConditionVariables() {
      return Registry.ARENA_CONDITION_VARIABLE.getValues().stream().map(var0 -> (ArenaConditionVariable<?>)var0.get()).collect(Collectors.toList());
   }

   @Nullable
   public ArenaConditionVariable<?> getConditionVariableByName(String var1) {
      Validate.notNull(var1, "name");
      Optional var2 = Registry.ARENA_CONDITION_VARIABLE.get(var1);
      return !var2.isPresent() ? null : (ArenaConditionVariable)((PluginEntry)var2.get()).get();
   }

   public boolean registerConditionVariable(ArenaConditionVariable<?> var1) {
      Validate.notNull(var1, "variable");
      if (Registry.ARENA_CONDITION_VARIABLE.containsKey(var1.getName())) {
         return false;
      }

      if (!var1.getName().matches("^([a-z0-9\\@\\_\\:])*$")) {
         throw new IllegalStateException("Name contains illegal characters");
      }

      Runnable var2 = () -> this.unregisterConditionVariable(var1);
      Registry.ARENA_CONDITION_VARIABLE.put(var1.getName(), new PluginEntry(var1.getPlugin(), var1, var2));
      Util.registerDisableHook(var1.getPlugin(), var2);
      return true;
   }

   public boolean unregisterConditionVariable(ArenaConditionVariable<?> var1) {
      Validate.notNull(var1, "variable");
      Optional var2 = Registry.ARENA_CONDITION_VARIABLE.get(var1.getName());
      if (var2.isPresent() && ((ArenaConditionVariable)((PluginEntry)var2.get()).get()).equals(var1)) {
         Util.unregisterDisableHook(var1.getPlugin(), ((PluginEntry)var2.get()).getUnregisterTask());
         Registry.ARENA_CONDITION_VARIABLE.remove(var1.getName());
         return true;
      } else {
         return false;
      }
   }

   public boolean isConditionVariableRegistered(ArenaConditionVariable<?> var1) {
      Validate.notNull(var1, "variable");
      Optional var2 = Registry.ARENA_CONDITION_VARIABLE.get(var1.getName());
      return !var2.isPresent() ? false : ((PluginEntry)var2.get()).get() == var1;
   }

   public Set<String> getSelectorNames() {
      return Collections.unmodifiableSet(Registry.ARENA_SELECTOR.getKeys());
   }

   public Collection<ArenaSelector> getSelectors() {
      return Registry.ARENA_SELECTOR.getValues().stream().map(var0 -> (ArenaSelector)var0.get()).collect(Collectors.toList());
   }

   @Nullable
   public ArenaSelector getSelectorByName(String var1) {
      Validate.notNull(var1, "name");
      Optional var2 = Registry.ARENA_SELECTOR.get(var1);
      return !var2.isPresent() ? null : (ArenaSelector)((PluginEntry)var2.get()).get();
   }

   public boolean registerSelector(ArenaSelector var1) {
      Validate.notNull(var1, "selector");
      if (Registry.ARENA_CONDITION_VARIABLE.containsKey(var1.getName())) {
         return false;
      }

      if (!var1.getName().matches("^([a-z0-9\\@\\_\\:])*$")) {
         throw new IllegalStateException("Name contains illegal characters");
      }

      Runnable var2 = () -> this.unregisterSelector(var1);
      Registry.ARENA_SELECTOR.put(var1.getName(), new PluginEntry(var1.getPlugin(), var1, var2));
      Util.registerDisableHook(var1.getPlugin(), var2);
      return true;
   }

   public boolean unregisterSelector(ArenaSelector var1) {
      Validate.notNull(var1, "selector");
      Optional var2 = Registry.ARENA_SELECTOR.get(var1.getName());
      if (var2.isPresent() && ((ArenaSelector)((PluginEntry)var2.get()).get()).equals(var1)) {
         Util.unregisterDisableHook(var1.getPlugin(), ((PluginEntry)var2.get()).getUnregisterTask());
         Registry.ARENA_CONDITION_VARIABLE.remove(var1.getName());
         return true;
      } else {
         return false;
      }
   }

   public boolean isSelectorRegistered(ArenaSelector var1) {
      Validate.notNull(var1, "selector");
      Optional var2 = Registry.ARENA_SELECTOR.get(var1.getName());
      return !var2.isPresent() ? false : ((PluginEntry)var2.get()).get() == var1;
   }
}
