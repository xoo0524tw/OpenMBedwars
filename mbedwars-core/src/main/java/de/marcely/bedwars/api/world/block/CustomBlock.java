package de.marcely.bedwars.api.world.block;

import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.plugin.Plugin;

public interface CustomBlock extends SpecialBlock {
   String getId();

   void setId(String var1);

   @Nullable
   CustomBlock.Handler getHandler();

   void setHandler(@Nullable CustomBlock.Handler var1);

   default boolean hasHandler() {
      return this.getHandler() != null;
   }

   interface Handler {
      Plugin getPlugin();

      void update(CustomBlock var1);

      void onInteract(CustomBlock var1, Player var2, PlayerInteractEvent var3);

      void load(CustomBlock var1, JsonObject var2);

      void save(CustomBlock var1, JsonObject var2);
   }
}
