package de.marcely.bedwars.arena.picker;

import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import de.marcely.bedwars.api.exception.ArenaConditionParseException;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.function.Consumer;

public final class CachedArenaCondition {
   public static final CachedArenaCondition EMPTY = new CachedArenaCondition(null, null);
   private final String rawCondition;
   private final Consumer<ArenaConditionParseException> errorHandler;
   private ArenaConditionGroup cachedGroup;
   private boolean parsed;

   public CachedArenaCondition(String var1, Consumer<ArenaConditionParseException> var2) {
      this.rawCondition = var1;
      this.errorHandler = var2;
      this.parsed = var1 == null;
   }

   public CachedArenaCondition(ArenaConditionGroup var1) {
      this(null, null);
      this.cachedGroup = var1;
   }

   @Nullable
   public synchronized ArenaConditionGroup getConditionGroup() {
      if (this.parsed) {
         return this.cachedGroup;
      }

      try { if (false) throw (ArenaConditionParseException)null;
         return this.cachedGroup = new ArenaConditionParser().parse(this.rawCondition);
      } catch (ArenaConditionParseException var6) {
         this.errorHandler.accept(var6);
         return null;
      } finally {
         this.parsed = true;
      }
   }
}
