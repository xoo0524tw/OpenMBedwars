package de.marcely.bedwars.api.hook;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

public interface CloudSystemHook extends Hook {
   default HookCategory getCategory() {
      return HookCategory.CLOUD_SYSTEM;
   }

   String getServerName();

   void applyInfo(CloudSystemHook.ServerInfoDto var1);

   class ServerInfoDto {
      private final Arena arena;
      private final ArenaStatus status;
      private final int activePlayers;
      private final int maxPlayers;
      @Nullable
      private final String extra;

      public ServerInfoDto(Arena var1, ArenaStatus var2, int var3, int var4, @Nullable String var5) {
         this.arena = var1;
         this.status = var2;
         this.activePlayers = var3;
         this.maxPlayers = var4;
         this.extra = var5;
      }

      public Arena getArena() {
         return this.arena;
      }

      public ArenaStatus getStatus() {
         return this.status;
      }

      public int getActivePlayers() {
         return this.activePlayers;
      }

      public int getMaxPlayers() {
         return this.maxPlayers;
      }

      @Nullable
      public String getExtra() {
         return this.extra;
      }
   }
}
