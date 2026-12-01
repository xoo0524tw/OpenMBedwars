package de.marcely.bedwars.api.impl.arena;

import de.marcely.bedwars.api.arena.picker.ArenaPickerAPI;
import de.marcely.bedwars.api.arena.picker.ArenaSelector;
import de.marcely.bedwars.api.arena.picker.ArenaSelectorType;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.lang.reflect.Field;
import java.util.List;
import java.util.function.BiFunction;
import lombok.Generated;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;

public final class ImplArenaSelector implements ArenaSelector {
   private final ArenaSelectorType Fg;
   private final String Fh;
   private final BiFunction<List<? extends RemoteArena>, RemoteArena, RemoteArena> Fi;

   public ArenaSelectorType getType() {
      return this.Fg;
   }

   public Plugin getPlugin() {
      return MBedwars.instance;
   }

   public String getName() {
      return this.Fh;
   }

   @Nullable
   public RemoteArena run(List<? extends RemoteArena> var1, RemoteArena var2) {
      return this.Fi.apply(var1, var2);
   }

   public static void initDefaults() {
      try {
         Field var0 = ArenaSelectorType.class.getDeclaredField("executor");
         Field var1 = ArenaSelectorType.class.getDeclaredField("instance");
         var0.setAccessible(true);
         var1.setAccessible(true);

         for (ArenaSelectorType var5 : ArenaSelectorType.values()) {
            BiFunction var6 = (BiFunction)var0.get(var5);
            if (var6 != null) {
               var1.set(var5, new ImplArenaSelector(var5, var5.name().toLowerCase(), var6));
               if (!ArenaPickerAPI.get().registerSelector(var5.getInstance())) {
                  throw new SecurityException("Failed to register selector " + var5.name());
               }
            }
         }
      } catch (Exception var7) {
         var7.printStackTrace();
      }
   }

   @Generated
   public ImplArenaSelector(ArenaSelectorType var1, String var2, BiFunction<List<? extends RemoteArena>, RemoteArena, RemoteArena> var3) {
      this.Fg = var1;
      this.Fh = var2;
      this.Fi = var3;
   }
}
