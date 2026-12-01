package de.marcely.bedwars.hook.placeholder;

import de.marcely.bedwars.event.ArenaUpdateListener.UpdateType;
import de.marcely.bedwars.api.remote.RemoteArena;
import java.util.ArrayList;
import java.util.Map.Entry;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.event.ArenaUpdateListener;
import de.marcely.bedwars.hook.placeholder.player.PlayersInModePlaceholder;
import de.marcely.bedwars.hook.placeholder.arena.ArenaPlaceholder;

public final class PlaceholderManager implements ArenaUpdateListener {
   public void register() {
      Service.arenasContainer.addListener(this);
   }

   public void registerGlobalPlaceholders() {
      for (PlaceholderType var4 : PlaceholderType.values()) {
         if (var4.isGlobal()) {
            for (Placeholder var8 : var4.createPlaceholders(null)) {
               this.registerPlaceholder(var8);
            }
         }
      }
   }

   public void registerPlaceholder(Placeholder var1) {
      for (PlaceholderHook var3 : Service.hookManager.getHooks(PlaceholderHook.class)) {
         var3.registerPlaceholder(var1);
      }
   }

   public void unregisterPlaceholder(Placeholder var1) {
      for (PlaceholderHook var3 : Service.hookManager.getHooks(PlaceholderHook.class)) {
         var3.unregisterPlaceholder(var1);
      }
   }

   private void registerArenaPlaceholders(RemoteArena var1) {
      for (PlaceholderType var5 : PlaceholderType.values()) {
         if (var5.isPerArena()) {
            for (Placeholder var9 : var5.createPlaceholders(var1)) {
               this.registerPlaceholder(var9);
            }
         }
      }
   }

   private void unregisterArenaPlaceholders(RemoteArena var1) {
      for (PlaceholderHook var3 : Service.hookManager.getHooks(PlaceholderHook.class)) {
         for (Placeholder var5 : new ArrayList<Placeholder>(var3.getPlaceholders())) {
            if (var5 instanceof ArenaPlaceholder && ((ArenaPlaceholder)var5).getArena() == var1) {
               var3.unregisterPlaceholder(var5);
            }
         }
      }
   }

   public void reloadPlayerPickerPlaceholders() {
      for (PlaceholderHook var2 : Service.hookManager.getHooks(PlaceholderHook.class)) {
         for (Placeholder var4 : new ArrayList<Placeholder>(var2.getPlaceholders())) {
            if (var4 instanceof PlayersInModePlaceholder) {
               var2.unregisterPlaceholder(var4);
            }
         }
      }

      for (Entry var6 : ConfigValue.player_picker_placeholder.entrySet()) {
         this.registerPlaceholder(new PlayersInModePlaceholder((String)var6.getKey(), (String)var6.getValue()));
      }
   }

   public void onUpdate(Arena var1, UpdateType var2) {
      this.onRemoteUpdate(var1.getApiArena(), var2);
   }

   public void onRemoteUpdate(RemoteArena var1, UpdateType var2) {
      switch (var2) {
         case ADD:
            this.registerArenaPlaceholders(var1);
            break;
         case REMOVE:
            this.unregisterArenaPlaceholders(var1);
      }
   }
}
