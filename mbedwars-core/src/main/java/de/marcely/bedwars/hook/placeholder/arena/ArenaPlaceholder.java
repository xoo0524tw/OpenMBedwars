package de.marcely.bedwars.hook.placeholder.arena;

import de.marcely.bedwars.api.remote.RemoteArena;
import lombok.Generated;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.placeholder.Placeholder;

public abstract class ArenaPlaceholder extends Placeholder {
   private final RemoteArena De;

   public ArenaPlaceholder(RemoteArena var1, String var2) {
      super((var1 != null ? "arena-" + var1.getName() : "playerarena") + "-" + var2);
      this.De = var1;
   }

   @Override
   public boolean requiresPlayer() {
      return this.De == null;
   }

   @Override
   public String resolve(Player var1) {
      if (this.De != null) {
         return this.resolve(var1, this.De);
      }

      Arena var2 = Service.arenasContainer.getArenaByPlayer(var1, true);
      return var2 != null ? this.resolve(var1, var2.getApiArena()) : ConfigValue.placeholderapi_not_inside_arena;
   }

   @Override
   public String resolveRelational(Player var1, Player var2) {
      if (this.De != null) {
         return this.resolveRelational(var1, var2, this.De);
      }

      Arena var3 = Service.arenasContainer.getArenaByPlayer(var2, true);
      return var3 != null ? this.resolveRelational(var1, var2, var3.getApiArena()) : ConfigValue.placeholderapi_not_inside_arena;
   }

   protected abstract String resolve(Player var1, RemoteArena var2);

   protected String resolveRelational(Player var1, Player var2, RemoteArena var3) {
      return this.resolve(var2, var3);
   }

   @Generated
   public RemoteArena getArena() {
      return this.De;
   }
}
