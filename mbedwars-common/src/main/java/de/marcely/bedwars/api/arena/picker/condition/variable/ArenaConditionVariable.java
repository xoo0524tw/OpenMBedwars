package de.marcely.bedwars.api.arena.picker.condition.variable;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.picker.ArenaPickerAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.tools.Validate;
import org.bukkit.plugin.Plugin;

public abstract class ArenaConditionVariable<T extends ArenaConditionVariableValue<?>> {
   private final Plugin plugin;
   private final String name;
   private final Class<T> valueClass;

   public ArenaConditionVariable(Plugin var1, String var2, Class<T> var3) {
      Validate.notNull(var1, "plugin");
      Validate.notNull(var2, "name");
      Validate.notNull(var3, "valueClass");
      this.plugin = var1;
      this.name = var2.toLowerCase();
      this.valueClass = var3;
   }

   public ArenaConditionVariableType getType() {
      return ArenaConditionVariableType.PLUGIN;
   }

   public final Plugin getPlugin() {
      return this.plugin;
   }

   public final String getName() {
      return this.name;
   }

   public final Class<T> getValueClass() {
      return this.valueClass;
   }

   public final boolean isRegistered() {
      return ArenaPickerAPI.get().isConditionVariableRegistered(this);
   }

   public abstract T getValue(Arena var1);

   public abstract T getValue(RemoteArena var1);
}
