package de.marcely.bedwars.network.packet;

import org.bukkit.entity.Player;

public interface PacketListener {
   void onEntityInteract(Player var1, int var2);

   void onEntityAttack(Player var1, int var2);

   void onPlayerMove(Player var1);

   void onChunkUnload(Player var1, int var2, int var3);
}
