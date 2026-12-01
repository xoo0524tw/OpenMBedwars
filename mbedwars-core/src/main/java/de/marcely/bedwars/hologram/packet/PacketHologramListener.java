package de.marcely.bedwars.hologram.packet;

import java.util.List;
import org.bukkit.entity.Player;

public interface PacketHologramListener {
   default List<Player> getSeeingPlayers() {
      return null;
   }

   default void runOnThread(Runnable var1) {
   }

   default void onWorldUnload() {
   }

   default void onInteract(Player var1) {
   }

   default void onAttack(Player var1, float var2) {
   }
}
