package de.marcely.bedwars.api.impl.arena;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.picker.ArenaPickerAPI;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionVariable;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionVariableType;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionVariableValue;
import de.marcely.bedwars.api.remote.RemoteArena;
import java.lang.reflect.Field;
import java.util.function.Function;
import de.marcely.bedwars.MBedwars;

public final class ImplArenaConditionVariable<T extends ArenaConditionVariableValue<?>> extends ArenaConditionVariable<T> {
   private final ArenaConditionVariableType Fa;
   private final Function<Arena, T> Fb;
   private final Function<RemoteArena, T> Fc;

   public ImplArenaConditionVariable(ArenaConditionVariableType var1, Class<T> var2, Function<Arena, T> var3, Function<RemoteArena, T> var4) {
      super(MBedwars.instance, var1.name().toLowerCase(), var2);
      this.Fa = var1;
      this.Fb = var3;
      this.Fc = var4;
   }

   @Override
   public ArenaConditionVariableType getType() {
      return this.Fa;
   }

   @Override
   public T getValue(Arena var1) {
      return this.Fb.apply(var1);
   }

   @Override
   public T getValue(RemoteArena var1) {
      return this.Fc.apply(var1);
   }

   public static void initDefaults() {
      try {
         Field var0 = ArenaConditionVariableType.class.getDeclaredField("valueClass");
         Field var1 = ArenaConditionVariableType.class.getDeclaredField("localFetcher");
         Field var2 = ArenaConditionVariableType.class.getDeclaredField("remoteFetcher");
         Field var3 = ArenaConditionVariableType.class.getDeclaredField("instance");
         var0.setAccessible(true);
         var1.setAccessible(true);
         var2.setAccessible(true);
         var3.setAccessible(true);

         for (ArenaConditionVariableType var7 : ArenaConditionVariableType.values()) {
            Class var8 = (Class)var0.get(var7);
            Function var9 = (Function)var1.get(var7);
            Function var10 = (Function)var2.get(var7);
            if (var8 != null) {
               var3.set(var7, new ImplArenaConditionVariable(var7, var8, var9, var10));
               if (!ArenaPickerAPI.get().registerConditionVariable(var7.getInstance())) {
                  throw new SecurityException("Failed to register condition variable " + var7.name());
               }
            }
         }
      } catch (Exception var11) {
         var11.printStackTrace();
      }
   }
}
