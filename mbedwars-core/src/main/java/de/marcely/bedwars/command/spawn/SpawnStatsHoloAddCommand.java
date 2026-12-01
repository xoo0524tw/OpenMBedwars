package de.marcely.bedwars.command.spawn;

import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.hologram.packet.PacketHologramFactory;
import de.marcely.bedwars.hologram.packet.PacketHologramType;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class SpawnStatsHoloAddCommand extends BaseCommandHandler {
   private final HologramControllerType controllerType;

   public SpawnStatsHoloAddCommand(HologramControllerType var1) {
      this.controllerType = var1;
   }

   public void onFire(CommandSender var1, String var2, String[] var3) {
      Player var4 = (Player)var1;
      Location var5 = var4.getLocation();
      PacketHologramFactory.spawn(PacketHologramType.HOLOGRAM_STATS, var5, this.controllerType).setPersistent(true);
      Message.of(Messages.Holo_Add)
         .withPlaceholder("coord", "W:" + var4.getWorld().getName() + " X:" + var5.getBlockX() + " Y:" + var5.getBlockY() + " Z:" + var5.getBlockZ())
         .send(var4);
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return Collections.emptyList();
   }
}
