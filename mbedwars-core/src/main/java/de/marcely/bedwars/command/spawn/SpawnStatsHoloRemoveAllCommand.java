package de.marcely.bedwars.command.spawn;

import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.api.world.hologram.HologramEntity;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class SpawnStatsHoloRemoveAllCommand extends BaseCommandHandler {
   private final HologramControllerType controllerType;

   public SpawnStatsHoloRemoveAllCommand(HologramControllerType var1) {
      this.controllerType = var1;
   }

   public void onFire(CommandSender var1, String var2, String[] var3) {
      ImplWorldStorage var4 = (ImplWorldStorage)Registry.WORLD_STORAGE.get(((Player)var1).getWorld().getName()).get();
      int var5 = 0;

      for (HologramEntity var7 : var4.getHolograms()) {
         if (var7.getControllerType() == this.controllerType) {
            var7.remove();
            var5++;
         }
      }

      Message.of(Messages.Holo_RemoveAll).withPlaceholder("amount", var5).withPlaceholder("world", var4.asBukkit().getName()).send(var1);
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return Collections.emptyList();
   }
}
