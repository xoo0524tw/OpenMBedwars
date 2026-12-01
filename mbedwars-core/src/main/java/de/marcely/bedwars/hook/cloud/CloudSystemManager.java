package de.marcely.bedwars.hook.cloud;

import de.marcely.bedwars.event.ArenaUpdateListener.UpdateType;
import de.marcely.bedwars.api.hook.CloudSystemHook;
import de.marcely.bedwars.api.hook.CloudSystemHook.ServerInfoDto;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.event.ArenaUpdateListener;

public final class CloudSystemManager implements ArenaUpdateListener {
   private boolean Bh = false;

   public void register() {
      if (!this.Bh) {
         this.Bh = true;
         Service.arenasContainer.addListener(this);
         if (ConfigValue.cloudsystem_enabled) {
            Arena var1 = this.getTargetArena();
            if (var1 != null) {
               this.updateHooks(var1);
            }
         }
      }
   }

   public void onUpdate(Arena var1, UpdateType var2) {
      if (ConfigValue.cloudsystem_enabled) {
         Arena var3 = this.getTargetArena();
         if (var3 != null && var1 == var3) {
            this.updateHooks(var1);
         }
      }
   }

   private void updateHooks(Arena var1) {
      ServerInfoDto var2 = new ServerInfoDto(var1.getApiArena(), var1.getStatus(), var1.getPlayersHandler().size(), var1.getMaxPlayers(), ConfigValue.cloudsystem_extra.format(var1));

      for (CloudSystemHook var4 : Registry.CLOUD_SYSTEM_HOOK.getKeys()) {
         try {
            var4.applyInfo(var2);
         } catch (Throwable var6) {
            var6.printStackTrace();
         }
      }
   }

   @Nullable
   protected Arena getTargetArena() {
      return Service.arenasContainer.resolveLocalArena(ConfigValue.cloudsystem_arena);
   }
}
