package de.marcely.bedwars.api.world.hologram;

import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import org.bukkit.entity.Player;

public interface HologramController {
   HologramControllerType getType();

   HologramEntity getHologram();

   boolean isActive();

   void handleInteract(Player var1);

   void applyProperties();

   void serialize(JsonObject var1) throws Exception;

   void deserialize(JsonObject var1) throws Exception;
}
