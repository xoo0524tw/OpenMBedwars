package de.marcely.bedwars.api.arena.picker;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionVariable;
import de.marcely.bedwars.api.exception.ArenaConditionParseException;
import de.marcely.bedwars.api.exception.ArenaPickerParseException;
import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.Set;

public interface ArenaPickerAPI {
   Collection<Arena> getArenasByCondition(String var1) throws ArenaConditionParseException;

   ArenaPicker parsePicker(String var1) throws ArenaConditionParseException, ArenaPickerParseException;

   ArenaConditionGroup parseCondition(String var1) throws ArenaConditionParseException;

   Set<String> getConditionVariableNames();

   Collection<ArenaConditionVariable<?>> getConditionVariables();

   @Nullable
   ArenaConditionVariable<?> getConditionVariableByName(String var1);

   boolean registerConditionVariable(ArenaConditionVariable<?> var1);

   boolean unregisterConditionVariable(ArenaConditionVariable<?> var1);

   boolean isConditionVariableRegistered(ArenaConditionVariable<?> var1);

   Set<String> getSelectorNames();

   Collection<ArenaSelector> getSelectors();

   @Nullable
   ArenaSelector getSelectorByName(String var1);

   boolean registerSelector(ArenaSelector var1);

   boolean unregisterSelector(ArenaSelector var1);

   boolean isSelectorRegistered(ArenaSelector var1);

   static ArenaPickerAPI get() {
      return BedwarsAPILayer.INSTANCE.getArenaPickerAPI();
   }
}
