package de.marcely.bedwars.api.game.spawner;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public abstract class CustomDropTypeHandler {
   private final String id;
   private final Plugin plugin;

   public CustomDropTypeHandler(String var1, Plugin var2) {
      this.id = var1;
      this.plugin = var2;
   }

   public abstract void handleDrop(Spawner var1, Location var2, int var3);

   public abstract int getHoldingAmount(Player var1);

   public abstract void take(Player var1, int var2);

   public abstract void give(Player var1, int var2);

   public final String getId() {
      return this.id;
   }

   public final Plugin getPlugin() {
      return this.plugin;
   }
}
