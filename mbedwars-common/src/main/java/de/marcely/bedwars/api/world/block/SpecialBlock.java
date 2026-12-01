package de.marcely.bedwars.api.world.block;

import de.marcely.bedwars.api.world.WorldStorage;
import de.marcely.bedwars.tools.PersistentStorage.Holder;
import java.util.function.Consumer;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.metadata.Metadatable;

public interface SpecialBlock extends Holder, Metadatable {
   BlockType getType();

   WorldStorage getWorld();

   Block asBukkit();

   void asBukkitAsync(Consumer<Block> var1);

   int getX();

   short getY();

   int getZ();

   void update();

   void onInteract(Player var1, PlayerInteractEvent var2);

   boolean exists();

   boolean remove();
}
