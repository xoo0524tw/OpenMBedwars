package de.marcely.bedwars.hologram;

import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import org.bukkit.entity.Player;
import de.marcely.bedwars.hologram.packet.PacketHologramController;

public final class StatsHoloController extends PacketHologramController {
   @Override
   public HologramControllerType getType() {
      return HologramControllerType.STATS_HOLO;
   }

   @Override
   public void handleInteract(Player var1) {
   }

   @Override
   public void applyProperties() {
   }

   @Override
   public void serialize(JsonObject var1) {
   }

   @Override
   public void deserialize(JsonObject var1) {
   }
}
