package de.marcely.bedwars.arena.spectator;

import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import org.bukkit.entity.Player;
import de.marcely.bedwars.hologram.packet.PacketHologramController;

public final class DeadController extends PacketHologramController {
   @Override
   public HologramControllerType getType() {
      return HologramControllerType.DEAD;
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
