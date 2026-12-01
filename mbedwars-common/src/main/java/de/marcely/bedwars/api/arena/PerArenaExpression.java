package de.marcely.bedwars.api.arena;

import de.marcely.bedwars.api.arena.picker.condition.ArenaCondition;
import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Either;
import de.marcely.bedwars.tools.Validate;
import java.util.Set;
import java.util.function.Consumer;
import org.bukkit.configuration.ConfigurationSection;

public interface PerArenaExpression<N extends Number> {
   N fetchValue(Arena var1);

   Set<ArenaCondition> getConditions();

   Either<String, N> getExpression(ArenaCondition var1);

   Object serializeConfig();

   static <N extends Number> PerArenaExpression<N> parseConfig(Object var0, Class<N> var1) throws IllegalArgumentException {
      Validate.notNull(var0, "element");
      Validate.notNull(var1, "numberType");
      return BedwarsAPILayer.INSTANCE.perArenaExpressionParse(var0, var1);
   }

   static <N extends Number> PerArenaExpression<N> parseConfig(ConfigurationSection var0, String var1, N var2, @Nullable Consumer<String> var3) {
      Validate.notNull(var0, "section");
      Validate.notNull(var1, "key");
      Validate.notNull(var2, "def");

      try {
         Object var4 = var0.get(var1);
         if (var4 != null) {
            return parseConfig(var4, (Class<N>)var2.getClass());
         }
      } catch (IllegalArgumentException var5) {
         if (var3 != null) {
            var3.accept("Failed to parse configuration entry for " + var1 + ": " + var5.getMessage());
         } else {
            var5.printStackTrace();
         }
      }

      return constNumber((N)var2);
   }

   static <N extends Number> PerArenaExpression<N> constNumber(N var0) {
      Validate.notNull(var0, "number");
      return BedwarsAPILayer.INSTANCE.perArenaExpressionConstNumber(var0);
   }
}
