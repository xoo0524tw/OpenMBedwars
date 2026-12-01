package de.marcely.bedwars.api.player;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;

public interface PlayerStats {
   UUID getPlayerUUID();

   boolean isGameStats();

   @Nullable
   PlayerStats getGameStats();

   void resetGameStats();

   Number get(String var1);

   default Number set(String var1, Number var2) {
      return this.set(var1, var2, AttributeChangeCause.GENERIC);
   }

   Number set(String var1, Number var2, AttributeChangeCause var3);

   default Number add(String var1, Number var2) {
      return this.add(var1, var2, AttributeChangeCause.GENERIC);
   }

   Number add(String var1, Number var2, AttributeChangeCause var3);

   Set<Entry<String, Number>> entrySet();

   boolean isReadOnly();

   void setReadOnly(boolean var1);

   default void save() {
      this.save(null);
   }

   void save(@Nullable Runnable var1);
}
